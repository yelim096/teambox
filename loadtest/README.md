# 동시 요청 측정

`docs/동시요청_개선기록.md`의 수치를 잴 때 쓴 프로그램을, 다른 환경에서도 실행할 수 있게 접속 정보를 밖으로 빼서 정리한 것입니다. 실행 중인 teamBox에 HTTP로 동시에 요청하고, 응답과 DB를 한 건씩 대조합니다.

## 준비

- Python 3.8 이상과 `mariadb` 명령
- `db/teambox.sql`로 만든 DB와, 그 DB에 연결된 teamBox 서버

**운영 DB나 남겨야 할 데이터가 있는 DB에는 쓰지 마세요.** 배송번호 1000000번 이상을 지우고 새로 만듭니다.

## 실행

```bash
export TEAMBOX_ADDR=localhost:8080
export TEAMBOX_DB_ARGS="-h localhost -u root -p비밀번호"

python3 loadtest/measure.py different --workers 10 --total 200
python3 loadtest/measure.py add
python3 loadtest/measure.py delete
python3 loadtest/measure.py delete-add
python3 loadtest/measure.py update
python3 loadtest/measure.py mixed
```

| 이름 | 상황 |
|---|---|
| `different` | 서로 다른 배송 건에 이력을 1건씩 추가 |
| `add` | 같은 배송에 이력 10건을 동시에 추가 |
| `delete` | 마지막 이력과 그 앞 이력을 동시에 삭제 |
| `delete-add` | 마지막 이력 삭제와 새 이력 추가 |
| `update` | 마지막 이력과 그 앞 이력을 동시에 수정 |
| `mixed` | 추가 4건, 수정 3건, 삭제 3건을 동시에. 삭제된 이력을 수정하려는 요청은 `error`가 정상 |

예전 코드를 잴 때는 측정마다 서버를 다시 켜세요. 닫히지 않은 연결이 남아 다음 측정을 막을 수 있습니다.
예전 코드는 비밀번호를 평문으로 비교하므로, 그 커밋의 `db/teambox.sql`로 DB를 만들어야 로그인됩니다.
