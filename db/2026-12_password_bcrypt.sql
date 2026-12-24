-- 평문 비밀번호를 쓰던 기존 DB를 BCrypt로 옮길 때 실행한다.
-- teambox.sql로 새로 만든 DB에는 필요 없다.
USE `teambox`;

-- BCrypt 해시는 60자라 기존 varchar(30)에는 들어가지 않는다.
ALTER TABLE `admin_list` MODIFY `password` varchar(60) NOT NULL COMMENT '비밀번호(BCrypt)';
ALTER TABLE `driver_list` MODIFY `password` varchar(60) NOT NULL COMMENT '비밀번호(BCrypt)';

-- 관리자 비밀번호를 admin-example로 다시 정한다. 관리자 비밀번호를 바꾸는 화면이 없어 SQL로 바꾼다.
-- 배송기사는 관리자로 로그인해 기사 수정 화면에서 비밀번호를 다시 저장하면 된다.
UPDATE `admin_list`
SET `password` = '$2a$10$06gUPa5TAMTOdsmoAP.XHONu6ihfuOvrU6qO6xMP7dORpY3muR9.q'
WHERE `login_id` = 'admin';
