# teamBox

배송, 배송기사, 지점, 공지사항을 관리하는 웹 애플리케이션입니다.
**2026년 8~9월에 5명이 함께 만든 팀 프로젝트**이며, 이 저장소는 팀 코드를 옮겨 온 것입니다.

## 기술

Java 17, JSP/Servlet(Jakarta EE), JDBC, MariaDB, Tomcat 10.1, jQuery

## 실행

1. `db/teambox.sql`을 MariaDB에 실행합니다. 예시 관리자 계정은 `admin` / `admin-example`입니다.
2. `src/main/webapp/META-INF/context.xml`의 `DB_USER`, `DB_PASSWORD`를 본인 환경에 맞게 바꿉니다.
3. Tomcat 10.1에 루트 경로(`/`)로 배포합니다.
4. Linux에서는 MariaDB에 `lower_case_table_names=1`이 필요합니다. SQL에서 테이블 이름의 대소문자를 섞어 씁니다.

## 팀 코드에서 바꾼 것

저장소에 올리면서 DB 접속 정보와 팀원 이름을 지우고, 데이터는 예시로 바꿨습니다. 기능 코드는 바꾸지 않았습니다.
