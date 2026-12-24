-- teamBox 테이블 구조와 실행 확인용 예시 데이터
-- 프로젝트 때 쓰던 데이터는 넣지 않았고, 아래 값은 모두 새로 만든 예시입니다.

CREATE DATABASE IF NOT EXISTS `teambox` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `teambox`;

CREATE TABLE IF NOT EXISTS `admin_list` (
  `admin_no` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT '관리자 관리번호',
  `login_id` varchar(50) NOT NULL COMMENT '아이디',
  `password` varchar(60) NOT NULL COMMENT '비밀번호',
  `admin_nm` varchar(5) NOT NULL COMMENT '관리자명',
  `admin_tel` varchar(20) NOT NULL COMMENT '연락처',
  `admin_status` enum('재직','휴직','퇴사') NOT NULL DEFAULT '재직' COMMENT '관리자상태',
  `registered_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '등록일',
  `retired_at` datetime DEFAULT NULL COMMENT '퇴사일',
  `SPOT_CODE` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`admin_no`) USING BTREE,
  UNIQUE KEY `uk_delivery_admin_login_id` (`login_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `delivery` (
  `did` int(11) NOT NULL AUTO_INCREMENT COMMENT '번호',
  `statuses` varchar(10) NOT NULL COMMENT '배송상태',
  `tr_num` bigint(20) NOT NULL COMMENT '송장번호',
  `snd_nm` varchar(10) NOT NULL COMMENT '보내는 사람',
  `snd_tel` varchar(11) NOT NULL COMMENT '주문자 연락처',
  `rcv_nm` varchar(10) NOT NULL COMMENT '수취인명',
  `rcv_tel` varchar(11) NOT NULL COMMENT '수취인 연락처',
  `address` text NOT NULL COMMENT '수취인주소',
  `mgr` varchar(10) NOT NULL COMMENT '담당자',
  PRIMARY KEY (`did`),
  UNIQUE KEY `tr_num` (`tr_num`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `delivery_history` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '이력번호',
  `did` int(11) NOT NULL COMMENT '배송번호',
  `statuses` varchar(10) NOT NULL COMMENT '배송상태',
  `dt` datetime NOT NULL COMMENT '일시',
  `login_id` varchar(50) DEFAULT NULL COMMENT '배송기사아이디',
  `branch` varchar(10) DEFAULT NULL COMMENT '지점',
  `spot_code` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `driver_list` (
  `driver_no` int(10) unsigned NOT NULL AUTO_INCREMENT COMMENT '배송기사 관리번호',
  `login_id` varchar(50) NOT NULL COMMENT '아이디',
  `password` varchar(60) NOT NULL COMMENT '비밀번호',
  `driver_nm` varchar(5) NOT NULL COMMENT '기사명',
  `driver_tel` varchar(20) NOT NULL COMMENT '연락처',
  `driver_status` enum('재직','휴직','퇴사') NOT NULL DEFAULT '재직' COMMENT '기사상태',
  `registered_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '등록일',
  `retired_at` datetime DEFAULT NULL COMMENT '퇴사일',
  `SPOT_CODE` varchar(20) DEFAULT NULL COMMENT '지점번호',
  PRIMARY KEY (`driver_no`),
  UNIQUE KEY `uk_delivery_driver_login_id` (`login_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `imgfile` (
  `file_id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '파일 관리번호',
  `driver_no` int(11) DEFAULT NULL,
  `original_img` varchar(255) NOT NULL COMMENT '업로드한 원본 파일명',
  `saved_name` varchar(255) NOT NULL COMMENT 'UUID로 생성된 서버 저장 파일명',
  `file_path` varchar(500) NOT NULL COMMENT '파일이 저장된 서버 경로',
  `created_at` datetime NOT NULL DEFAULT current_timestamp() COMMENT '파일 등록일',
  PRIMARY KEY (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `notice` (
  `nid` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `content` text NOT NULL,
  `admin` varchar(50) NOT NULL,
  `createday` datetime NOT NULL DEFAULT current_timestamp(),
  `important` char(1) NOT NULL DEFAULT 'N',
  PRIMARY KEY (`nid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `spot` (
  `sid` int(11) NOT NULL AUTO_INCREMENT,
  `spot_code` varchar(20) NOT NULL,
  `spot_name` varchar(100) NOT NULL,
  `manager` varchar(50) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `address` varchar(255) NOT NULL,
  `reg_date` date NOT NULL,
  `status` char(1) NOT NULL DEFAULT 'Y',
  `memo` text DEFAULT NULL,
  PRIMARY KEY (`sid`),
  UNIQUE KEY `spot_code` (`spot_code`),
  UNIQUE KEY `spot_name` (`spot_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 비밀번호는 BCrypt 해시다. 로그인할 때는 admin / admin-example, driver01 / driver-example을 쓴다.
INSERT INTO `admin_list` (`login_id`, `password`, `admin_nm`, `admin_tel`) VALUES
	('admin', '$2a$10$06gUPa5TAMTOdsmoAP.XHONu6ihfuOvrU6qO6xMP7dORpY3muR9.q', '관리자', '010-0000-0000');

INSERT INTO `spot` (`spot_code`, `spot_name`, `manager`, `phone`, `address`, `reg_date`, `status`) VALUES
	('S001', '예시지점A', '담당자A', '010-0000-0001', '예시 주소 A', '2026-01-01', 'Y'),
	('S002', '예시지점B', '담당자B', '010-0000-0002', '예시 주소 B', '2026-01-01', 'Y');

INSERT INTO `driver_list` (`login_id`, `password`, `driver_nm`, `driver_tel`, `SPOT_CODE`) VALUES
	('driver01', '$2a$10$mEawgrRbG/ZyjKIYpIAY5eTunqldeowkRXHG0z4g0.bdHL0S9XDhi', '기사A', '010-0000-0003', 'S001');

INSERT INTO `delivery` (`did`, `statuses`, `tr_num`, `snd_nm`, `snd_tel`, `rcv_nm`, `rcv_tel`, `address`, `mgr`) VALUES
	(1, '배송준비중', 100001, '보내는분A', '01000000004', '받는분A', '01000000005', '예시 배송 주소', 'admin');

INSERT INTO `delivery_history` (`did`, `statuses`, `dt`, `login_id`, `branch`, `spot_code`) VALUES
	(1, '상품준비중', '2026-01-01 09:00:00', 'driver01', '예시지점A', 'S001'),
	(1, '배송준비중', '2026-01-01 10:00:00', 'driver01', '예시지점A', 'S001');

INSERT INTO `notice` (`title`, `content`, `admin`, `important`) VALUES
	('예시 공지', '예시 공지 내용입니다.', '관리자', 'Y');
