# teamBox

배송, 배송기사, 지점, 공지사항을 관리하는 웹 애플리케이션입니다.
**2026년 8~9월에 5명이 함께 만든 팀 프로젝트**이며, 이 저장소는 팀 코드를 옮겨 온 것입니다.

## 맡은 기능

이 저장소의 주인이 팀에서 맡은 부분입니다. 2026년 9월에 팀이 작성한 프로젝트 명세서를 기준으로 적었습니다.

- 관리자와 배송기사 로그인·로그아웃, 관리자 접근 필터(`AdminFilter`, 지금의 `AccessFilter`)
- 배송 상세 조회·수정·삭제
- 배송 이력 조회·등록·수정·삭제와, 등록·삭제할 때 배송의 현재 상태를 함께 바꾸는 처리
- 관리자 첫 화면의 최근 배송 이력

## 프로젝트가 끝난 뒤 고친 것

2026년 12월에 동시 요청에서 배송 이력과 현재 상태가 어긋나는 문제를 재현하고 고쳤습니다. 팀 작업이 아니라 Claude의 도움을 받은 개인 보완입니다.

- 요청마다 DB 연결을 따로 쓰고, 이력을 추가·삭제하기 전에 배송 행을 잠급니다.
- 서로 다른 배송 건에 동시 10명이 이력 600건을 추가했을 때 잘못된 요청이 74건에서 0건이 됐습니다.
- 마지막 이력을 수정할 때도 배송의 현재 상태를 함께 바꿉니다.
- 로그인 비밀번호를 평문 비교에서 BCrypt 해시 비교로 바꿨습니다. 팀 프로젝트 때는 평문으로 저장했고, 대소문자도 구분하지 못했습니다.
- 관리자 필터가 `*.delivery` 주소만 막아 기사·지점·공지 관리 화면이 로그인 없이 열리던 것을 막았습니다. 이제 정해 둔 주소를 빼면 모두 관리자만 쓸 수 있습니다.
- 원인, 측정 조건, 남은 한계: [동시 요청 개선 기록](docs/동시요청_개선기록.md)
- 바뀐 코드: [PR 1](https://github.com/yelim096/teambox/pull/1)

## 기술

Java 17, JSP/Servlet(Jakarta EE), JDBC, MariaDB, Tomcat 10.1, jQuery

## 실행

1. `db/teambox.sql`을 MariaDB에 실행합니다. 예시 관리자 계정은 `admin` / `admin-example`입니다.
2. `src/main/webapp/META-INF/context.xml`의 `DB_USER`, `DB_PASSWORD`를 본인 환경에 맞게 바꿉니다.
3. Tomcat 10.1에 루트 경로(`/`)로 배포합니다.
4. Linux에서는 MariaDB에 `lower_case_table_names=1`이 필요합니다. SQL에서 테이블 이름의 대소문자를 섞어 씁니다.

평문 비밀번호가 있던 DB를 계속 쓰려면 `db/2026-12_password_bcrypt.sql`을 먼저 실행합니다.

## 테스트

실제 MariaDB에서 실행합니다. 테이블을 지우고 다시 만들기 때문에 이름이 `_test`로 끝나는 DB만 쓸 수 있습니다. JDK 17 이상이 필요합니다.

```bash
mariadb -u root -p -e "CREATE DATABASE teambox_test DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci"
export TEAMBOX_TEST_DB_URL=jdbc:mariadb://localhost:3306/teambox_test
export TEAMBOX_TEST_DB_USER=root
export TEAMBOX_TEST_DB_PASSWORD=비밀번호
./gradlew test
```

- 같은 배송에 이력 10건을 동시에 추가해도 배송 상태가 마지막 이력과 같은지
- 이력을 수정·삭제할 때 배송 상태가 맞는지
- 로그인, 기사 등록, 비밀번호 변경이 BCrypt로 동작하는지
- 등록된 모든 주소가 로그인과 권한에 맞게 막히는지

HTTP로 동시 요청을 보내는 측정 프로그램은 [`loadtest`](loadtest/README.md)에 있습니다.

## 팀 코드를 옮기면서 바꾼 것

처음 옮길 때는 기능 코드를 바꾸지 않았습니다. DB 접속 정보와 팀원 이름을 지우고, 데이터를 예시로 바꿨습니다. 그때의 코드는 [첫 코드 커밋](https://github.com/yelim096/teambox/tree/96e9aa6)에서 볼 수 있습니다. 지금 `main`에는 위의 12월 수정이 들어 있습니다.
