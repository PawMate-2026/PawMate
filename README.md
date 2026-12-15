# 🐾 PawMate

반려동물 산책 대행 매칭 서비스

개인 사정으로 반려견 산책을 못 해줄 때, 산책 도우미를 구해서 맡길 수 있는 앱입니다.
한 계정으로 견주도, 산책 도우미도 될 수 있습니다.

## 주요 기능

- **게시글** : 견주 글 / 산책 도우미 글
- **채팅** : 게시글과 연결된 1:1 채팅 (WebSocket)
- **지도** : 게시글 위치와 산책 진행 상태 표시
- **마이페이지** : 프로필, 반려견 관리, 산책·거래내역, 설정
- **결제** : 가상머니(모의결제). 확정할 때 견주 잔액에서 보관했다가, 산책이 끝나면 도우미에게 지급
- **요금** : 서버가 소요 시간·반려견 체중·야간 여부로 자동 계산 ([요금 기준](docs/API.md#요금-기준))
- **리뷰** : 산책 후 별점과 후기
- **알림** : 앱 안 알림과 휴대폰 푸시(FCM)
- **신고·관리자** : 게시글 신고, 관리자의 신고 처리와 게시글 숨김

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 디자인 | Figma |
| 프론트엔드 | Vue 3, Vite, Vue Router, Axios |
| 백엔드 | Java 21, Spring Boot 4.1.3, Spring Data JPA(Hibernate), Spring Security, WebSocket |
| 빌드 도구 | Gradle 9.9.2 (프로젝트에 포함된 Gradle Wrapper 사용) |
| 데이터베이스 | MySQL 8.4 (JPA로 연결, MyBatis 사용 안 함) |

## 프로젝트 구조

```
PawMate
├── backend/    Spring Boot 백엔드 (Gradle 프로젝트)
├── frontend/   Vue 프론트엔드 (Vite 프로젝트)
└── docs/       ERD, API 명세, DB 스키마(schema.sql)
```

백엔드 패키지는 도메인별로 나눕니다. 루트 패키지는 `com.pawmate`이고, 그 아래에 `member`, `pet`, `post`, `chat`, `reservation`, `walk`, `wallet`, `location`, `review`, `notification`, `report` 패키지가 있습니다. 각 도메인 안에 `entity`, `repository`, `service`, `controller`, `dto`를 둡니다.

## DB 접근 방식

이 프로젝트는 **MyBatis가 아니라 JPA(Spring Data JPA + Hibernate)**로 DB에 연결합니다.

- 테이블과 매핑되는 **엔티티**가 `com.pawmate.<도메인>.entity`에 있습니다. (14개)
- SQL을 직접 쓰지 않고 `JpaRepository`를 상속한 **Repository 인터페이스**로 저장·조회합니다.
  ```java
  public interface MemberRepository extends JpaRepository<Member, Long> {
      Optional<Member> findByEmail(String email);
  }
  ```
- **테이블은 `docs/schema.sql`이 기준**입니다. `ddl-auto: validate` 설정이라 JPA가 테이블을 자동으로 만들거나 바꾸지 않고, 엔티티와 DB가 맞는지만 확인합니다.
- 엔티티를 수정하면 `schema.sql`과 맞는지 확인하고, 다르면 팀에 공유합니다. 맞지 않으면 서버가 실행되지 않습니다.
- MyBatis 설정(Mapper XML, `@Mapper`)은 사용하지 않으므로 추가하지 않습니다.
- 엔티티 규칙: `@Getter` + `@NoArgsConstructor(access = PROTECTED)` + `@Builder`, 연관관계는 `LAZY`로 합니다. API 응답은 엔티티가 아니라 **DTO**로 반환합니다. (비밀번호 해시 노출과 직렬화 오류를 막기 위해서입니다.)

## 문서

- [ERD 설계](docs/ERD.md)
- [API 명세](docs/API.md) ([요금 기준](docs/API.md#요금-기준))
- [DB 스키마 (schema.sql)](docs/schema.sql)

## 백엔드 실행 방법

> 처음 한 번은 설정이 필요합니다. 서버를 바로 실행하면 DB 접속 오류가 나는 것이 정상입니다.
> DB는 **각자 자기 컴퓨터에** 설치해서 사용합니다. (팀원끼리 공유하지 않습니다.)

### 개발 환경

| 항목 | 버전 |
|---|---|
| JDK | 21 (**Eclipse Temurin 21로 통일**) |
| Spring Boot | 4.1.3 |
| Gradle | 9.9.2 (Wrapper) |
| MySQL | 8.4 (8.0.16 이상 필수, CHECK 제약 조건 때문) |
| IDE | IntelliJ IDEA |

### 1. 프로젝트 열기

1. 레포를 **ZIP이 아니라 `git clone`으로** 받고, `develop` 브랜치에서 본인 브랜치를 만듭니다. ([브랜치 규칙](#브랜치-규칙) 참고)
2. IntelliJ에서 **저장소 최상위(`PawMate`)가 아니라 `backend` 폴더**를 엽니다. (`열기`에서 `PawMate/backend` 선택)
   최상위를 열면 Gradle 프로젝트로 인식되지 않아 Gradle 창, 클래스 아이콘, 실행(▶) 버튼이 나타나지 않습니다.
3. 오른쪽 아래에 뜨는 Gradle **Load**를 누릅니다. (처음에는 라이브러리를 받느라 몇 분 걸립니다.)
4. `Settings > Build, Execution, Deployment > Build Tools > Gradle`에서 **Gradle JVM이 21**인지 확인합니다.
   JDK는 **Eclipse Temurin 21로 통일**합니다. (공급업체가 달라도 21이면 동작하지만, 환경 차이를 줄이기 위해 맞춥니다.)
   - 설치(PowerShell): `winget install EclipseAdoptium.Temurin.21.JDK`
   - 확인: `java -version` 결과에 `Temurin`과 `21`이 보이면 됩니다. (설치 후 PowerShell을 새로 열어서 확인합니다.)
   - IntelliJ에서 받을 때는 `Project Structure(Ctrl + Alt + Shift + S) > SDK > + > JDK 다운로드`에서 버전 **21**, 공급업체 **Eclipse Temurin**을 고릅니다. 다운로드가 멈추면 위의 `winget`으로 설치한 뒤 `+ > JDK 추가`로 설치 폴더(`C:\Program Files\Eclipse Adoptium\jdk-21...`)를 지정합니다.

### 2. MySQL 설치

1. MySQL 8.4를 설치합니다. (MySQL Installer / MySQL Configurator 사용)
2. 설정 중 **포트는 3306**(기본값)을 그대로 두고, **root 비밀번호를 정해서 기억해 둡니다.**
3. Windows 서비스로 등록해서 PC를 켤 때 자동으로 실행되게 두면 편합니다.
   서버가 꺼져 있으면 `Win + R` > `services.msc`에서 MySQL 서비스를 시작합니다.
4. HeidiSQL, MySQL Workbench 같은 DB 클라이언트를 설치합니다. (IntelliJ Database 도구도 가능)
5. 이전에 설치한 MySQL(예: 8.0)이 남아 있으면 포트 3306이 겹칠 수 있으니 먼저 제거합니다.
6. PC 이름이나 사용자 이름이 한글이면 설치 중 오류가 날 수 있습니다. 아래 [자주 나는 문제](#자주-나는-문제)를 참고합니다.

### 3. DB 만들고 스키마 적용

DB 클라이언트로 `127.0.0.1:3306`, 사용자 `root`, 본인 비밀번호로 접속한 뒤 진행합니다.

1. DB를 만듭니다.
   ```sql
   CREATE DATABASE IF NOT EXISTS pawmate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. 왼쪽 목록에서 `pawmate` DB를 **선택한 상태에서** `docs/schema.sql`을 실행합니다.
   (HeidiSQL: `파일 > SQL 파일 실행...`)
   `schema.sql` 안의 `USE pawmate`는 주석 처리돼 있어서, DB를 선택하지 않으면 엉뚱한 DB에 만들어집니다.
3. `pawmate` DB를 새로고침해서 **테이블 14개**가 보이면 성공입니다.

### 4. 로컬 접속 설정 파일 만들기

`backend/src/main/resources/application.yaml`에는 공통 설정만 있고 DB 아이디/비밀번호는 없습니다.
각자 아래 파일을 **직접 만들어서** 본인 MySQL 정보를 넣습니다.

- 파일 위치: `backend/src/main/resources/application-local.yaml`
- `application-local.yaml.example`이 있으면 복사해서 이름을 바꾸고, 없으면 아래 내용으로 직접 만듭니다.

```yaml
spring:
  datasource:
    username: root
    password: "본인이_MySQL_설치할_때_정한_비밀번호"

pawmate:
  jwt:
    secret: "32자_이상의_아무_문자열_예_pawmate-local-secret-key-1234567"
```

- `jwt.secret`은 로그인 토큰을 만드는 비밀키입니다. 비워 두면 서버를 켤 때마다 임시 키가 만들어져서, **서버를 재시작하면 전에 받은 토큰이 모두 무효**가 됩니다. 각자 32자 이상으로 아무 값이나 넣으면 됩니다.

- 비밀번호에 `#`, `:` 같은 특수문자가 있거나 숫자로만 되어 있으면 따옴표로 감쌉니다.
- 이 파일은 `.gitignore`에 들어 있어서 커밋되지 않습니다. **비밀번호가 담긴 파일은 절대 커밋하지 않습니다.**

### 5. 실행

IntelliJ에서 `PawmateBackendApplication`을 실행합니다. 터미널에서 실행하려면 `backend` 폴더에서 아래 명령을 사용합니다.

```bash
# Windows
gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

콘솔에 `Started PawmateBackendApplication`이 나오면 성공입니다.
`gradlew bootRun`은 서버가 켜져 있는 동안 `80% EXECUTING`에서 멈춘 것처럼 보이는데, 정상입니다. 끄려면 `Ctrl + C`를 누릅니다.

### 로그인 없이 API 테스트하기 (개발 중)

지금은 `application.yaml`의 `pawmate.security.permit-all`이 `true`(테스트 모드)라서, 토큰 없이도 모든 API를 부를 수 있습니다.
Postman에서 아래 헤더를 넣으면 그 회원으로 로그인한 것처럼 동작합니다.

| 헤더 | 값 | 뜻 |
|---|---|---|
| `X-Test-Member-Id` | `1` | 1번 회원으로 요청 |
| `X-Test-Authority` | `ADMIN` | 관리자 권한으로 요청 (없으면 `USER`) |

- 관리자 API는 DB에서도 그 회원의 `authority`가 `ADMIN`이어야 합니다. 관리자 계정은 가입 API로 만들 수 없어서, 가입한 뒤 DB에서 직접 바꿉니다.
  ```sql
  UPDATE member SET authority = 'ADMIN' WHERE email = 'admin@test.com';
  ```
- 프론트 로그인이 연결되면 `permit-all`을 `false`로 바꾸고, 그때부터는 `Authorization: Bearer {accessToken}`으로 테스트합니다. **배포할 때는 반드시 `false`**입니다.

### DB 스키마가 바뀌었을 때

DB가 각자 컴퓨터에 따로 있기 때문에, `docs/schema.sql`이 수정되면 **모두 다시 적용**해야 합니다.
서버가 `ddl-auto: validate`로 엔티티와 DB를 비교하므로, 맞지 않으면 서버가 실행되지 않습니다.
개발 초기라 데이터는 지워도 괜찮습니다.

```sql
DROP DATABASE pawmate;
CREATE DATABASE pawmate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 그다음 pawmate DB를 선택하고 최신 docs/schema.sql 다시 실행
```

### 자주 나는 문제

| 증상 | 원인과 해결 |
|---|---|
| API를 부르면 401이 나옴 | 토큰이나 `X-Test-Member-Id` 헤더 없이 불렀습니다. 위의 [로그인 없이 API 테스트하기](#로그인-없이-api-테스트하기-개발-중)를 참고합니다. |
| 서버를 재시작하면 전에 받은 토큰이 401 | `application-local.yaml`에 `pawmate.jwt.secret`이 없어서 임시 키를 쓰고 있습니다. 4번을 참고해 32자 이상으로 넣습니다. |
| `Schema-validation: ...` 에러 | `schema.sql`을 `pawmate` DB에 적용하지 않았거나, 엔티티와 스키마가 다릅니다. 에러 메시지에 어느 테이블/컬럼인지 나옵니다. |
| `Access denied for user` | `application-local.yaml`의 아이디/비밀번호를 확인합니다. |
| `Unknown database 'pawmate'` | 3번의 DB 생성을 하지 않았습니다. |
| `Communications link failure`, `Connection refused` | MySQL 서버가 꺼져 있습니다. `services.msc`에서 MySQL 서비스를 시작합니다. |
| `Public Key Retrieval is not allowed` | `application-local.yaml`에 `spring.datasource.url: jdbc:mysql://localhost:3306/pawmate?allowPublicKeyRetrieval=true`를 추가합니다. |
| `No matching toolchains found ... languageVersion=21` | PC에 JDK 21이 없습니다. 1번의 JDK 21 설치를 합니다. |
| `gradlew build`가 테스트에서 실패 | 테스트가 DB에 접속하므로 위 설정이 끝나야 통과합니다. 임시로 `gradlew.bat build -x test`로 테스트를 제외할 수 있습니다. |
| `gradlew bootRun`이 80%에서 멈춘 것처럼 보임 | 서버가 실행 중이라 정상입니다. 로그에 `Started PawmateBackendApplication`이 있으면 성공입니다. |
| IntelliJ에서 클래스 아이콘, ▶ 버튼, Gradle 창이 안 보임 | 저장소 최상위(`PawMate`)가 아니라 `backend` 폴더를 프로젝트로 열어야 합니다. |
| MySQL 설치 중 `Initializing database` 실패, 로그에 `?뚯쭊??bin.index not found` 같은 깨진 글자 | PC 이름이 한글이면 MySQL이 로그 파일 이름을 한글로 만들다 실패합니다. `C:\ProgramData\MySQL\MySQL Server 8.4\my.ini`의 `log-bin`, `log-error`, `general_log_file`, `slow_query_log_file` 값을 영문으로 바꾼 뒤 `Data` 폴더를 지우고 다시 초기화하거나, PC 이름을 영문으로 바꾸고 재부팅합니다. |

## 프론트엔드 실행 방법

1. [Node.js](https://nodejs.org) LTS 버전을 설치합니다. (`node -v`로 확인)
2. `frontend` 폴더에서 라이브러리를 설치하고 개발 서버를 켭니다.
   ```bash
   cd frontend
   npm install    # 처음 한 번, 또는 package.json이 바뀌었을 때
   npm run dev
   ```
3. 터미널에 나오는 주소(기본 `http://localhost:5173`)를 브라우저로 엽니다.
4. API를 부르는 화면은 **백엔드 서버(`localhost:8080`)를 먼저 켜 둬야** 동작합니다.

- IntelliJ에서 백엔드를 열어 둔 채로, 프론트는 VS Code나 터미널에서 따로 실행하면 편합니다.
- `node_modules` 폴더는 커밋하지 않습니다. (`.gitignore`에 들어 있습니다.)

## 브랜치 규칙

| 브랜치 | 용도 |
|---|---|
| `main` | 배포용. 팀장이 관리합니다. |
| `develop` | 개발 통합 브랜치. 여기에서 각자 브랜치를 만듭니다. |
| `feature/이름` | 개인 작업 브랜치 (예: `feature/sojin`) |

작업 순서

1. `git checkout develop` > `git pull origin develop`으로 최신 상태를 받습니다.
2. 본인 브랜치(`feature/이름`)로 이동해서 작업합니다. 오래된 브랜치는 `develop`을 먼저 받은 뒤 작업합니다.
3. 작업한 내용을 push하고, GitHub에서 **base `develop` ← compare `feature/이름`** Pull Request를 만듭니다.
4. 팀장이 확인한 뒤 병합합니다.

커밋 메시지는 `종류: 내용` 형식을 사용합니다. (예: `feat: 회원가입 API 추가`, `fix: 채팅 읽음 처리 오류 수정`, `docs: API 명세 수정`, `chore: 빌드 설정 변경`)
테스트용 커밋이나 `.idea` 폴더, 비밀번호가 든 파일은 올리지 않습니다.

## 팀원

| 이름 | 역할 |
|---|---|
| 권소진 | 팀장, 백엔드(채팅, 신고·관리자, 알림), 프론트(지도·실시간 GPS 화면) |
| 김혜진 | Figma 디자인, 프론트(게시글·산책·결제 화면) |
| 최원희 | 프론트(회원, 마이페이지, 채팅 화면) |
| 서윤진 | 백엔드(회원·인증, 반려견, 게시글) |
| 김신유 | 백엔드(예약·산책, 가상머니, 요금 계산, 위치, 리뷰), API 명세 |
