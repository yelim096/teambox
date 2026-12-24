package com.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.support.TestDatabase;

class DeliveryHistoryTest {
	private static final int FIRST_DID = 1000;

	@BeforeEach
	void setUp() throws Exception {
		TestDatabase.reset();
	}

	@Test
	@DisplayName("같은 배송에 이력 10건을 동시에 추가해도 배송 상태는 마지막 이력과 같다")
	void concurrentInsertsKeepStatusInSync() throws Exception {
		int threads = 10;
		int rounds = 50; // 겹치는 순간에만 나타나는 문제라 여러 번 반복한다
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		try {
			for (int round = 0; round < rounds; round++) {
				int did = FIRST_DID + round;
				createDelivery(did);

				CyclicBarrier start = new CyclicBarrier(threads);
				List<Callable<Integer>> tasks = new ArrayList<>();
				for (int i = 0; i < threads; i++) {
					String status = "상태" + i;
					tasks.add(() -> {
						start.await();
						return insert(did, status);
					});
				}
				for (Future<Integer> result : pool.invokeAll(tasks)) {
					assertEquals(1, result.get(), "모든 추가 요청이 성공해야 한다");
				}

				assertEquals("10", TestDatabase.queryString("SELECT COUNT(*) FROM delivery_history WHERE did=?", did));
				assertEquals(lastHistoryStatus(did), deliveryStatus(did), round + 1 + "번째 반복에서 상태가 어긋났다");
			}
		} finally {
			pool.shutdownNow();
		}
	}

	@Test
	@DisplayName("마지막 이력을 수정하면 배송 상태도 함께 바뀐다")
	void updatingLastHistoryChangesStatus() throws Exception {
		createDelivery(FIRST_DID);
		insert(FIRST_DID, "상품준비중");
		insert(FIRST_DID, "배송준비중");

		assertEquals(1, update(lastHistoryId(FIRST_DID), FIRST_DID, "배송중"));

		assertEquals("배송중", deliveryStatus(FIRST_DID));
	}

	@Test
	@DisplayName("마지막이 아닌 이력을 수정하면 배송 상태는 그대로다")
	void updatingEarlierHistoryKeepsStatus() throws Exception {
		createDelivery(FIRST_DID);
		insert(FIRST_DID, "상품준비중");
		int firstId = lastHistoryId(FIRST_DID);
		insert(FIRST_DID, "배송중");

		assertEquals(1, update(firstId, FIRST_DID, "배송준비중"));

		assertEquals("배송중", deliveryStatus(FIRST_DID));
	}

	@Test
	@DisplayName("마지막 이력을 다른 배송으로 옮기면 두 배송의 상태가 각각 마지막 이력과 같다")
	void movingLastHistoryUpdatesBothDeliveries() throws Exception {
		int from = FIRST_DID;
		int to = FIRST_DID + 1;
		createDelivery(from);
		createDelivery(to);
		insert(to, "상품준비중");
		insert(from, "배송준비중");
		insert(from, "배송중");

		assertEquals(1, update(lastHistoryId(from), to, "배송완료"));

		assertEquals("배송준비중", deliveryStatus(from));
		assertEquals("배송완료", deliveryStatus(to));
	}

	@Test
	@DisplayName("이력을 모두 지우면 배송 상태는 상품준비중이 된다")
	void deletingOnlyHistoryResetsStatus() throws Exception {
		createDelivery(FIRST_DID);
		insert(FIRST_DID, "배송중");

		DeliveryHistoryDTO vo = new DeliveryHistoryDTO();
		vo.setId(lastHistoryId(FIRST_DID));
		assertEquals(1, service().historyDelete(vo, FIRST_DID));

		assertEquals("상품준비중", deliveryStatus(FIRST_DID));
	}

	// 컨트롤러처럼 요청마다 서비스를 새로 만든다
	private static DeliverySVC service() {
		return new DeliverySVC(TestDatabase.servletContext());
	}

	private static int insert(int did, String status) {
		DeliveryHistoryDTO vo = history(did, status);
		vo.setBranch("S001"); // 추가할 때는 지점 코드를 받는다
		return service().historyInsert(vo);
	}

	private static int update(int id, int did, String status) {
		DeliveryHistoryDTO vo = history(did, status);
		vo.setId(id);
		vo.setBranch("예시지점A"); // 수정할 때는 지점 이름을 받는다
		return service().historyUpdate(vo);
	}

	private static DeliveryHistoryDTO history(int did, String status) {
		DeliveryHistoryDTO vo = new DeliveryHistoryDTO();
		vo.setDid(did);
		vo.setStatuses(status);
		vo.setDt("2026-01-01 12:00:00");
		vo.setLogin_id("driver01");
		return vo;
	}

	private static void createDelivery(int did) throws Exception {
		TestDatabase.execute("INSERT INTO delivery (did, statuses, tr_num, snd_nm, snd_tel, rcv_nm, rcv_tel, address, mgr) "
				+ "VALUES (?, '상품준비중', ?, '보내는분', '0', '받는분', '0', '주소', 'admin')", did, 900000 + did);
	}

	private static String deliveryStatus(int did) throws Exception {
		return TestDatabase.queryString("SELECT statuses FROM delivery WHERE did=?", did);
	}

	private static String lastHistoryStatus(int did) throws Exception {
		return TestDatabase.queryString("SELECT statuses FROM delivery_history WHERE did=? ORDER BY id DESC LIMIT 1", did);
	}

	private static int lastHistoryId(int did) throws Exception {
		return Integer.parseInt(TestDatabase.queryString("SELECT MAX(id) FROM delivery_history WHERE did=?", did));
	}
}
