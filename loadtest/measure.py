"""teamBox 동시 요청 측정.

실행 중인 teamBox에 HTTP로 동시에 요청한 뒤, 응답과 DB를 한 건씩 대조한다.
사용법은 loadtest/README.md에 있다. Python 표준 라이브러리와 mariadb 명령만 쓴다.
"""
import argparse
import collections
import http.client
import os
import subprocess
import threading
import time
import urllib.parse

FIRST_DID = 1000000  # 이 번호부터 측정용 배송으로 쓰고, 측정할 때마다 지우고 새로 만든다
HOST, PORT = os.environ.get("TEAMBOX_ADDR", "localhost:8080").split(":")
ADMIN_ID = os.environ.get("TEAMBOX_ADMIN_ID", "admin")
ADMIN_PW = os.environ.get("TEAMBOX_ADMIN_PW", "admin-example")
SPOT_CODE = os.environ.get("TEAMBOX_SPOT_CODE", "S001")
DRIVER_ID = os.environ.get("TEAMBOX_DRIVER_ID", "driver01")
DB_ARGS = os.environ.get("TEAMBOX_DB_ARGS", "-h localhost -u root").split()
DB_NAME = os.environ.get("TEAMBOX_DB_NAME", "teambox")


def sql(query):
    cmd = ["mariadb", *DB_ARGS, "--default-character-set=utf8mb4", "-N", "-B", DB_NAME, "-e", query]
    result = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8")
    if result.returncode != 0:
        raise SystemExit("DB 오류: " + result.stderr.strip())
    return [line.split("\t") for line in result.stdout.splitlines()]


def connect():
    return http.client.HTTPConnection(HOST, int(PORT), timeout=10)


def post(conn, path, params, cookie=None):
    headers = {"Content-Type": "application/x-www-form-urlencoded"}
    if cookie:
        headers["Cookie"] = cookie
    conn.request("POST", path, urllib.parse.urlencode(params), headers)
    response = conn.getresponse()
    return response, response.read().decode("utf-8", "replace").strip()


def login():
    response, _ = post(connect(), "/AdminLogin.delivery", {"login_id": ADMIN_ID, "password": ADMIN_PW})
    cookie = response.getheader("Set-Cookie")
    if not cookie:
        raise SystemExit("관리자로 로그인하지 못했습니다.")
    return cookie.split(";")[0]


def insert(conn, cookie, did, status):
    return post(conn, "/history_insert.delivery", {
        "did": did, "statuses": status, "dt": "2026-01-01 12:00:00", "login_id": DRIVER_ID, "branch": SPOT_CODE}, cookie)[1]


def update(conn, cookie, did, history_id, status):
    return post(conn, "/history_update.delivery", {
        "id": history_id, "did": did, "statuses": status, "dt": "2026-01-01 12:00:00", "login_id": DRIVER_ID, "branch": "측정"}, cookie)[1]


def delete(conn, cookie, did, history_id, last_yn, last_status):
    # lastYN과 lastStatus는 화면이 보내던 값이다. 고친 서버는 쓰지 않지만 예전 서버도 잴 수 있게 함께 보낸다.
    return post(conn, "/history_delete.delivery", {
        "id": history_id, "did": did, "lastYN": last_yn, "lastStatus": last_status}, cookie)[1]


def seed(deliveries, histories):
    """측정용 배송을 새로 만든다. 배송마다 상태가 s0, s1, ...인 이력을 넣고, 배송별 이력 번호를 돌려준다."""
    sql(f"SET innodb_lock_wait_timeout=5; DELETE FROM delivery WHERE did>={FIRST_DID}; "
        f"DELETE FROM delivery_history WHERE did>={FIRST_DID}")
    status = f"s{histories - 1}" if histories else "상품준비중"
    dids = range(FIRST_DID, FIRST_DID + deliveries)
    sql("INSERT INTO delivery (did, statuses, tr_num, snd_nm, snd_tel, rcv_nm, rcv_tel, address, mgr) VALUES "
        + ",".join(f"({d},'{status}',{d},'측정','0','측정','0','측정','admin')" for d in dids))
    if histories:
        sql("INSERT INTO delivery_history (did, statuses, dt) VALUES "
            + ",".join(f"({d},'s{h}','2026-01-01 12:00:00')" for d in dids for h in range(histories)))
    ids = collections.defaultdict(list)
    for did, history_id in sql(f"SELECT did, id FROM delivery_history WHERE did>={FIRST_DID} ORDER BY id"):
        ids[int(did)].append(int(history_id))
    return ids


def run_together(count, task):
    """스레드 count개가 동시에 출발해 task(번호)를 실행한다."""
    barrier = threading.Barrier(count)

    def run(worker):
        barrier.wait()
        task(worker)

    threads = [threading.Thread(target=run, args=(w,)) for w in range(count)]
    for t in threads:
        t.start()
    for t in threads:
        t.join()


def answer(conns, worker, request):
    try:
        return request(conns[worker])
    except (OSError, http.client.HTTPException) as e:
        conns[worker].close()
        conns[worker] = connect()
        return type(e).__name__


def measure_different(workers, total):
    """서로 다른 배송 total건에 이력을 1건씩 추가한다."""
    seed(total, 0)
    cookie = login()
    conns = [connect() for _ in range(workers)]
    answers = {}

    def task(worker):
        for i in range(worker, total, workers):
            answers[FIRST_DID + i] = answer(conns, worker, lambda c: insert(c, cookie, FIRST_DID + i, "배송중"))

    run_together(workers, task)
    time.sleep(1)
    rows = sql(f"SELECT d.did, d.statuses, COUNT(h.id) FROM delivery d LEFT JOIN delivery_history h ON h.did=d.did "
               f"WHERE d.did>={FIRST_DID} GROUP BY d.did, d.statuses")
    wrong = mismatch = 0
    for did, status, count in rows:
        changed = status == "배송중"
        wrong += not (answers[int(did)] == "success" and changed and count == "1")
        mismatch += changed != (count != "0")
    print(f"서로 다른 배송, 동시 {workers}, {total}건: 잘못된 요청 {wrong}, 그중 이력과 상태가 어긋난 건 {mismatch}")


def measure_same(name, workers, histories, request, bursts=100):
    """같은 배송에 workers건을 동시에 요청하기를 배송 bursts건에 한 번씩 한다."""
    ids = seed(bursts, histories)
    cookie = login()
    conns = [connect() for _ in range(workers)]
    answers = collections.Counter()
    times = []

    def deadlocks():
        return int(sql("SHOW GLOBAL STATUS LIKE 'Innodb_deadlocks'")[0][1])

    before = deadlocks()
    for did in range(FIRST_DID, FIRST_DID + bursts):
        def task(worker):
            started = time.perf_counter()
            answers[answer(conns, worker, lambda c: request(c, cookie, worker, did, ids[did]))] += 1
            times.append((time.perf_counter() - started) * 1000)

        run_together(workers, task)
    mismatch = sql(f"SELECT COUNT(*) FROM delivery d WHERE d.did>={FIRST_DID} AND d.statuses <> COALESCE("
                   "(SELECT h.statuses FROM delivery_history h WHERE h.did=d.did ORDER BY h.id DESC LIMIT 1), '상품준비중')")[0][0]
    times.sort()
    print(f"같은 배송, {name}: {bursts}번 중 어긋남 {mismatch}, 응답 {dict(answers)}, 데드락 {deadlocks() - before}, "
          f"응답 시간 중앙값 {times[len(times) // 2]:.1f}ms, 99% {times[int(len(times) * 0.99)]:.1f}ms")


def mixed(conn, cookie, worker, did, ids):
    if worker < 4:
        return insert(conn, cookie, did, f"n{worker}")
    if worker < 7:
        return update(conn, cookie, did, ids[-1 - (worker - 4)], f"u{worker}")
    last = worker == 7
    return delete(conn, cookie, did, ids[-1 - (worker - 7)], "ok" if last else "no", "s3")


SAME_SCENARIOS = {
    "add": ("이력 10건 동시 추가", 10, 0, lambda c, k, w, did, ids: insert(c, k, did, f"s{w}")),
    "delete": ("마지막 이력과 그 앞 이력 동시 삭제", 2, 5,
               lambda c, k, w, did, ids: delete(c, k, did, ids[-1 - w], "no" if w else "ok", f"s{3 - w}")),
    "delete-add": ("마지막 이력 삭제와 새 이력 추가", 2, 5,
                   lambda c, k, w, did, ids: insert(c, k, did, "new") if w else delete(c, k, did, ids[-1], "ok", "s3")),
    "update": ("마지막 이력과 그 앞 이력 동시 수정", 2, 5,
               lambda c, k, w, did, ids: update(c, k, did, ids[-1 - w], f"u{w}")),
    "mixed": ("추가 4, 수정 3, 삭제 3을 동시에", 10, 5, mixed),
}


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("scenario", choices=["different", *SAME_SCENARIOS])
    parser.add_argument("--workers", type=int, default=10, help="different에서 동시에 요청하는 수")
    parser.add_argument("--total", type=int, default=200, help="different에서 보내는 전체 요청 수")
    args = parser.parse_args()
    if args.scenario == "different":
        measure_different(args.workers, args.total)
    else:
        measure_same(*SAME_SCENARIOS[args.scenario])
