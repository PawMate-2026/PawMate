# PawMate API 명세서 (v3.2, 2026-11-14)

기존 명세, 변경 사항, 신규 API를 한 파일로 합쳤고 **이름을 DB와 통일**했어요. 이 파일이 최신이에요.

**v3.1·v3.2 변경**: 글 등록·수정·상세에서 `introduction` 삭제. 도우미 자기소개는 프로필(`member.introduction`)로 통일하고, 다른 회원의 프로필 조회 `GET /api/members/{memberId}`를 추가함. 반려견 사진은 클라우드 없이 **DB에 직접 저장**함. 사진 업로드 `PUT /api/members/me/pets/{petId}/image`와 사진 조회 `GET /api/pets/{petId}/image`를 추가하고, 반려견 응답에는 사진 주소 `imageUrl`이 들어감.

## 공통 규칙

| 항목 | 규칙 |
| --- | --- |
| Base URL | `http://localhost:8080/api` |
| Content-Type | `application/json` |
| 인증 | JWT. 로그인 응답의 `accessToken`을 요청 헤더 `Authorization: Bearer {accessToken}`에 담아 보냄 (회원가입, 로그인, 토큰 재발급, 반려견 사진 조회 제외 전부 필요). accessToken 30분, refreshToken 14일 |
| 날짜/시간 | ISO 8601, 예: `2026-11-10T14:00:00` |
| 금액 | 원 단위 정수(int) |
| 목록 조회 | `?page=0&size=10` (0부터 시작) |
| 관리자 API | `/api/admin/**`은 `authority`가 `ADMIN`인 계정만 가능. 서버가 직접 검사하고 일반 회원은 403 |

**이름 규칙 (API ↔ DB)**

- API 필드는 `camelCase`, DB 컬럼은 `snake_case`이고 **단어는 똑같이** 씀. 예: `walkAt` ↔ `walk_at`, `activeRegion` ↔ `active_region`, `petId` ↔ `pet_id`.
- 회원은 `member`, 반려견은 `pet`으로 통일 (URL, 필드, 테이블 모두).
- DB 컬럼과 1:1로 대응하지 않는 필드는 아래 4종류뿐임.
  1. 계산 값: `unreadCount`, `lastMessage`, `lastMessageAt`, `confirmed`, `reviewWritten`, `imageUrl`, `averageRating`, `reviewCount`, `hasMore`, `totalElements`
  2. 보안상 다르게 저장: `password`(요청에만 있고 DB에는 `password_hash`), `refreshToken`(DB에는 `token_hash`)
  3. 다른 테이블을 합친 값: `author`, `partner`, `owner`, `helper`, `reporter`, `pet` 같은 객체 안의 `memberId`, `nickname`
  4. 요청 동작 값: `hidePost`, `role`(산책 입장 구분 `OWNER`/`HELPER`, 컬럼이 아님)
- Java에서 boolean 컬럼(`isRead`)은 `boolean`이 아니라 **`Boolean isRead`** (래퍼 타입)로 선언해야 JSON 이름이 `isRead`로 나감. (`boolean isRead`는 Lombok 때문에 `read`로 바뀜)
- DB에는 있지만 API에서 아직 쓰지 않는 컬럼: `member.gender`, `member.profile_image`

**고정값(enum)**

| 이름 | 값 | 의미 |
| --- | --- | --- |
| role | `OWNER` / `HELPER` | 견주 / 도우미. 계정에 저장하지 않고 글·산책마다 정해지는 역할 (요청 파라미터로만 사용) |
| authority | `USER` / `ADMIN` | 일반 회원 / 관리자 (`member.authority`, JWT에 포함) |
| postType | `OWNER_POST` / `HELPER_POST` | 견주 글 / 도우미 글 |
| postStatus | `OPEN` / `MATCHED` / `CLOSED` | 모집중 / 매칭완료 / 마감 (`post.status`) |
| visibility | `VISIBLE` / `HIDDEN` / `DELETED` | 노출 / 관리자가 숨김 / 작성자가 삭제 (`post.visibility`). 관리자 API로는 `VISIBLE`과 `HIDDEN`만 설정 가능 |
| walkStatus | `MATCHED` / `WALKING` / `WAITING_CONFIRM` / `DONE` / `CANCELED` | 매칭완료 / 산책중 / 도우미 완료, 견주 확인 대기 / 확인 완료 / 취소 (`walk.walk_status`) |
| paymentStatus | `HELD` / `PAID` / `REFUNDED` | 견주 돈 보관 중 / 도우미에게 지급됨 / 견주에게 환불됨 (`walk.payment_status`) |
| transactionType | `CHARGE` / `HOLD` / `PAY` / `REFUND` | 충전 / 보관(확정 때 차감) / 지급(도우미 입금) / 환불 (`wallet_transaction.type`) |
| notificationType | `CHAT` / `WALK_STATUS` | 채팅 알림 / 산책 상태 알림 (`notification.type`) |
| refType | `ROOM` / `WALK` | 알림을 누르면 이동할 대상 종류 (`notification.ref_type`) |
| reasonType | `AD` / `IRRELEVANT` / `INAPPROPRIATE` / `OTHER` | 홍보 / 산책과 무관 / 부적절한 내용 / 직접 입력 (`report.reason_type`) |
| reportStatus | `PENDING` / `REVIEWING` / `RESOLVED` / `REJECTED` | 접수 / 검토 중 / 처리 완료 / 반려 (`report.status`) |
| platform | `WEB` / `ANDROID` / `IOS` | 푸시 기기 종류 (`device_token.platform`) |

**공통 에러 응답**

```json
{
  "status": 400,
  "message": "제목은 필수입니다."
}
```

| 상태 코드 | 의미 |
| --- | --- |
| 200 | 조회/수정 성공 |
| 201 | 생성 성공 |
| 204 | 성공 (본문 없음) |
| 400 | 요청 값이 잘못됨 |
| 401 | 토큰이 없거나 만료되었거나 유효하지 않음 (프론트는 401을 받으면 `/api/auth/refresh`로 재발급 후 다시 요청) |
| 403 | 권한 없음 |
| 404 | 대상을 찾을 수 없음 |
| 409 | 이미 있는 값과 충돌 |
| 500 | 서버 오류 |

**WebSocket 공통**

| 항목 | 값 |
| --- | --- |
| 접속 주소 | `ws://localhost:8080/ws` (배포 시 `wss://`) |
| 프로토콜 | STOMP |
| 인증 | STOMP `CONNECT` 헤더에 `Authorization: Bearer {accessToken}` |
| 구독 권한 | 서버가 구독 시점에 확인 (채팅방은 참여자만, 산책은 견주와 도우미만). 아니면 구독 거부 |
| 에러 수신 | `/user/queue/errors` 구독 → `{ "status": 403, "message": "..." }` |
| 토큰 만료 | 연결 중 토큰이 만료되면 재발급 후 재연결 |

## API 전체 목록

| 화면 | 기능 | Method | URL | 인증 |
| --- | --- | --- | --- | --- |
| 회원 | 회원가입 | POST | `/api/auth/signup` | X |
| 회원 | 로그인 | POST | `/api/auth/login` | X |
| 회원 | 토큰 재발급 | POST | `/api/auth/refresh` | X |
| 회원 | 로그아웃 | POST | `/api/auth/logout` | O |
| 게시글 | 글 목록 조회 | GET | `/api/posts` | O |
| 게시글 | 글 상세 조회 | GET | `/api/posts/{postId}` | O |
| 게시글 | 글 작성 | POST | `/api/posts` | O |
| 게시글 | 글 수정 | PUT | `/api/posts/{postId}` | O |
| 게시글 | 글 삭제 | DELETE | `/api/posts/{postId}` | O |
| 게시글 | 게시글 신고 | POST | `/api/posts/{postId}/reports` | O |
| 채팅 | 문의하기 (채팅방 생성) | POST | `/api/posts/{postId}/chat-rooms` | O |
| 채팅 | 내 채팅방 목록 | GET | `/api/chat-rooms` | O |
| 채팅 | 대화 기록 조회 | GET | `/api/chat-rooms/{roomId}/messages` | O |
| 채팅 | 실시간 메시지 (WebSocket) | SEND, SUBSCRIBE | `/app/chat/rooms/{roomId}`, `/topic/chat/rooms/{roomId}` | O |
| 채팅 | 읽음 처리 | PATCH | `/api/chat-rooms/{roomId}/read` | O |
| 채팅 | 이 사람으로 확정 (돈 보관) | POST | `/api/chat-rooms/{roomId}/confirm` | O |
| 지도/산책 | 지도용 게시글 위치 조회 | GET | `/api/posts/map` | O |
| 지도/산책 | 산책 상태 조회 | GET | `/api/walks/{walkId}` | O |
| 지도/산책 | 산책 시작, 완료 요청 (도우미) | PATCH | `/api/walks/{walkId}/status` | O |
| 지도/산책 | 산책 완료 확인, 정산 (견주) | POST | `/api/walks/{walkId}/complete` | O |
| 지도/산책 | 산책 취소, 환불 | POST | `/api/walks/{walkId}/cancel` | O |
| 지도/산책 | 위치 전송 (도우미) | POST | `/api/walks/{walkId}/locations` | O |
| 지도/산책 | 이동 경로 조회 | GET | `/api/walks/{walkId}/locations` | O |
| 지도/산책 | 실시간 위치·상태 (WebSocket) | SUBSCRIBE | `/topic/walks/{walkId}/location`, `/topic/walks/{walkId}/status` | O |
| 마이페이지 | 내 프로필 조회 | GET | `/api/members/me` | O |
| 마이페이지 | 프로필/활동지역 수정 | PATCH | `/api/members/me` | O |
| 마이페이지 | 다른 회원 프로필 조회 | GET | `/api/members/{memberId}` | O |
| 마이페이지 | 반려견 목록 | GET | `/api/members/me/pets` | O |
| 마이페이지 | 반려견 추가 | POST | `/api/members/me/pets` | O |
| 마이페이지 | 반려견 수정 | PUT | `/api/members/me/pets/{petId}` | O |
| 마이페이지 | 반려견 삭제 | DELETE | `/api/members/me/pets/{petId}` | O |
| 마이페이지 | 반려견 사진 등록·변경 | PUT | `/api/members/me/pets/{petId}/image` | O |
| 마이페이지 | 반려견 사진 조회 | GET | `/api/pets/{petId}/image` | X |
| 마이페이지 | 산책 및 거래내역 | GET | `/api/members/me/walks` | O |
| 마이페이지 | 알림 설정 조회/수정 | GET, PATCH | `/api/members/me/settings` | O |
| 마이페이지 | 계정 정보 수정 | PATCH | `/api/members/me/account` | O |
| 마이페이지 | 푸시 기기 등록 | POST | `/api/members/me/devices` | O |
| 마이페이지 | 푸시 기기 삭제 | DELETE | `/api/members/me/devices/{deviceTokenId}` | O |
| 리뷰 | 리뷰 작성 | POST | `/api/walks/{walkId}/reviews` | O |
| 리뷰 | 받은 리뷰 조회 | GET | `/api/members/{memberId}/reviews` | O |
| 가상머니 | 내 잔액, 사용 내역 | GET | `/api/members/me/wallet` | O |
| 가상머니 | 가상머니 충전 | POST | `/api/members/me/wallet/charge` | O |
| 알림 | 내 알림 목록 | GET | `/api/notifications` | O |
| 알림 | 알림 읽음 처리 | PATCH | `/api/notifications/{notificationId}/read` | O |
| 관리자 | 신고 목록 | GET | `/api/admin/reports` | O (ADMIN) |
| 관리자 | 신고 상세 | GET | `/api/admin/reports/{reportId}` | O (ADMIN) |
| 관리자 | 신고 처리 | PATCH | `/api/admin/reports/{reportId}` | O (ADMIN) |
| 관리자 | 게시글 숨김/해제 | PATCH | `/api/admin/posts/{postId}/visibility` | O (ADMIN) |

---

## 인증/회원

가입할 때 역할을 고르지 않음. 한 계정이 견주도 도우미도 될 수 있음. 관리자 계정은 가입 API로 만들 수 없고 DB에서 직접 지정함.

### POST /api/auth/signup (회원가입)

인증: 불필요

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| email | string | O | 로그인 아이디, 중복 불가 |
| password | string | O | 8자 이상 |
| nickname | string | O | 2~10자 |

**Response `201 Created`**

```json
{
  "memberId": 1,
  "email": "dog@example.com",
  "nickname": "산책왕"
}
```

에러: 400 필수 값 누락/형식 오류, 409 이미 가입된 이메일

### POST /api/auth/login (로그인)

인증: 불필요. 성공하면 JWT `accessToken`과 `refreshToken`을 줌. 프론트는 두 토큰을 저장하고 이후 모든 요청 헤더에 `Authorization: Bearer {accessToken}`을 붙임.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| email | string | O | 이메일 |
| password | string | O | 비밀번호 |

**Response `200 OK`**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "d8f1c2...",
  "member": {
    "memberId": 1,
    "nickname": "산책왕",
    "authority": "USER"
  }
}
```

에러: 400 필수 값 누락, 401 이메일 또는 비밀번호가 틀림

### POST /api/auth/refresh (토큰 재발급)

인증: 불필요. 리프레시 토큰은 한 번 쓰면 폐기되고 새 토큰이 발급됨. 이미 쓴 토큰을 다시 보내면 401.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| refreshToken | string | O | 로그인 때 받은 리프레시 토큰 |

**Response `200 OK`**

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "a91b7e..."
}
```

에러: 400 필드 누락, 401 만료되었거나 유효하지 않거나 이미 사용된 토큰

### POST /api/auth/logout (로그아웃)

인증: 필요. 서버에 저장된 리프레시 토큰을 폐기함. 프론트는 이 호출 후 저장된 토큰을 지움. (푸시 기기 삭제는 `DELETE /api/members/me/devices/{deviceTokenId}`를 먼저 호출)

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| refreshToken | string | O | 폐기할 리프레시 토큰 |

**Response `204 No Content`**

에러: 400 필드 누락, 401

## ① 게시글

견주 글과 도우미 글은 같은 `/api/posts`를 쓰고 `postType`으로 구분함. 로그인한 사람은 누구나 둘 다 쓸 수 있음. `HIDDEN`(관리자가 숨김), `DELETED`(작성자 삭제) 글은 목록, 지도, 상세에서 제외됨 (관리자는 상세에서 `HIDDEN` 글도 조회 가능).

| 구분 | 항목 |
| --- | --- |
| 공통 | title, content, address, latitude, longitude, walkAt, price |
| 견주 글 (`OWNER_POST`) | petId (내 반려견), price = 제시 금액 |
| 도우미 글 (`HELPER_POST`) | activeRegion, availableTime, price = 희망 금액 |

### GET /api/posts (글 목록, 홈 화면)

인증: 필요

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| type | string | X | `OWNER_POST` / `HELPER_POST`. 없으면 전체 |
| region | string | X | 지역 검색어 |
| status | string | X | `postStatus` 값. 없으면 전체 |
| page, size | int | X | 기본 0, 10 |

**Response `200 OK`**

```json
{
  "content": [
    {
      "postId": 12,
      "postType": "OWNER_POST",
      "status": "OPEN",
      "title": "우리 콩이 산책 맡아주세요",
      "address": "대구 수성구 범어동",
      "walkAt": "2026-11-10T18:00:00",
      "price": 15000,
      "authorNickname": "산책왕",
      "createdAt": "2026-11-08T16:00:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1
}
```

에러: 400 type/status 값 오류, 401

### GET /api/posts/{postId} (글 상세)

인증: 필요. 견주 글은 `pet`, 도우미 글은 `activeRegion`, `availableTime`이 들어감. 도우미 자기소개는 글이 아니라 작성자 프로필(`GET /api/members/{memberId}`)에서 확인함.

**Response `200 OK` (견주 글)**

```json
{
  "postId": 12,
  "postType": "OWNER_POST",
  "status": "OPEN",
  "title": "우리 콩이 산책 맡아주세요",
  "content": "활발한 아이라 30분 정도 걸어주세요",
  "address": "대구 수성구 범어동",
  "latitude": 35.8581,
  "longitude": 128.6306,
  "walkAt": "2026-11-10T18:00:00",
  "price": 15000,
  "author": { "memberId": 1, "nickname": "산책왕" },
  "pet": {
    "petId": 3,
    "name": "콩이",
    "breed": "말티즈",
    "age": 3,
    "weight": 4.5,
    "walkTendency": "활발함",
    "caution": "다른 강아지를 보면 짖음",
    "imageUrl": "/api/pets/3/image"
  },
  "createdAt": "2026-11-08T16:00:00"
}
```

**도우미 글**: `pet` 대신 아래 2개가 들어감.

```json
{
  "activeRegion": "수성구",
  "availableTime": "평일 18:00~21:00"
}
```

에러: 401, 404 없거나 삭제·숨김된 글

### POST /api/posts (글 작성)

인증: 필요

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| postType | string | O | `OWNER_POST` / `HELPER_POST` |
| title | string | O | 최대 100자 |
| content | string | O | 본문 |
| address | string | O | 장소(주소 문자열) |
| latitude | number | O | 지도 핀용 위도 |
| longitude | number | O | 지도 핀용 경도 |
| walkAt | string | O | 산책 희망 날짜·시간 |
| price | int | O | 금액(원), 1 이상 |
| petId | long | 견주 글만 O | 맡길 반려견 |
| activeRegion | string | 도우미 글만 O | 활동 지역 |
| availableTime | string | 도우미 글만 O | 가능 시간 |

**Response `201 Created`**

```json
{ "postId": 12 }
```

에러: 400 필수 값 누락/금액 0 이하, 401, 403 내 반려견이 아닌 petId

### PUT /api/posts/{postId} (글 수정)

인증: 필요, 작성자 본인만. Request Body는 글 작성과 같고 `postType`만 뺌.

**Response `200 OK`**: `{ "postId": 12 }`

에러: 400 값 오류/이미 매칭된 글, 401, 403 남의 글, 404

### DELETE /api/posts/{postId} (글 삭제)

인증: 필요, 작성자 본인만. 글은 실제로 지우지 않고 **삭제 표시(소프트 삭제, `visibility = DELETED`)** 만 함. 채팅방, 산책, 신고가 글을 참조하고 있어서 실제로 지우면 서버 오류가 나기 때문임. 삭제된 글은 목록, 지도, 상세에서 보이지 않고, 이미 만들어진 채팅방과 거래내역에서는 제목이 그대로 보임.

**Response `204 No Content`**

에러: 400 `MATCHED` 상태이고 진행 중인 산책이 있는 글, 401, 403 남의 글, 404

### POST /api/posts/{postId}/reports (게시글 신고)

인증: 필요. 반려동물 산책과 관련 없는 홍보글이나 부적절한 글을 신고함. 내 글은 신고할 수 없고, 같은 글을 같은 사람이 두 번 신고할 수 없음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| reasonType | string | O | `AD` / `IRRELEVANT` / `INAPPROPRIATE` / `OTHER` |
| reasonDetail | string | `OTHER`일 때 O | 신고 내용, 최대 500자 |

**Response `201 Created`**

```json
{
  "reportId": 8,
  "status": "PENDING"
}
```

에러: 400 사유 값 오류/`OTHER`인데 내용 없음/내 글을 신고함, 401, 404 없거나 삭제된 글, 409 이미 신고한 글

## ② 채팅

글 하나에 문의한 사람마다 1:1 채팅방이 따로 생김. 메시지는 WebSocket(STOMP)으로 주고받고, 보내는 즉시 DB에 저장됨. 방에 다시 들어오면 대화 기록 조회 API로 이전 대화를 불러옴.

### POST /api/posts/{postId}/chat-rooms (문의하기, 채팅방 생성)

인증: 필요. 같은 글에 같은 사람이 다시 문의하면 기존 방을 돌려줌. 바디 없음.

**Response `201 Created`** (기존 방이 있으면 `200 OK`)

```json
{
  "roomId": 5,
  "postId": 12,
  "partner": { "memberId": 1, "nickname": "산책왕" }
}
```

에러: 400 내 글에 문의함/이미 매칭된 글, 401, 404 없는 글

### GET /api/chat-rooms (내 채팅방 목록)

인증: 필요. 내가 참여한 방을 마지막 메시지 시간 기준 최신순으로 줌.

**Response `200 OK`**

```json
{
  "rooms": [
    {
      "roomId": 5,
      "postId": 12,
      "postTitle": "우리 콩이 산책 맡아주세요",
      "partner": { "memberId": 2, "nickname": "댕댕도우미" },
      "lastMessage": "내일 6시 괜찮으세요?",
      "lastMessageAt": "2026-11-09T20:10:00",
      "unreadCount": 1,
      "confirmed": false
    }
  ]
}
```

에러: 401

### GET /api/chat-rooms/{roomId}/messages (대화 기록 조회)

인증: 필요, 방에 참여한 두 사람만. 방에 들어오면 최근 메시지를 받고, 위로 스크롤하면 `beforeId`로 더 이전 메시지를 받음.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| beforeId | long | X | 이 ID보다 이전 메시지. 없으면 가장 최근부터 |
| size | int | X | 기본 30, 최대 100 |

**Response `200 OK`** (메시지는 오래된 순으로 정렬)

```json
{
  "messages": [
    {
      "messageId": 101,
      "senderId": 2,
      "content": "내일 6시 괜찮으세요?",
      "isRead": true,
      "sentAt": "2026-11-09T20:10:00"
    }
  ],
  "hasMore": true
}
```

에러: 401, 403 내가 참여한 방이 아님, 404 없는 방

### 실시간 메시지 (WebSocket)

| 동작 | 대상 | 설명 |
| --- | --- | --- |
| 메시지 보내기 | SEND `/app/chat/rooms/{roomId}` | 내가 참여한 방에만 가능 |
| 메시지 받기 | SUBSCRIBE `/topic/chat/rooms/{roomId}` | 방에 들어가면 구독, 나가면 구독 해제 |

**보내는 메시지**

```json
{ "content": "네 좋아요!" }
```

**받는 메시지** (보낸 사람 본인에게도 같은 내용이 옴. 이걸로 화면에 표시하면 DB 저장이 확인된 메시지만 보임)

```json
{
  "messageId": 102,
  "roomId": 5,
  "senderId": 1,
  "content": "네 좋아요!",
  "isRead": false,
  "sentAt": "2026-11-09T20:11:00"
}
```

에러(`/user/queue/errors`로 수신): 400 내용이 비었거나 500자 초과, 403 내가 참여한 방이 아님, 404 없는 방

### PATCH /api/chat-rooms/{roomId}/read (읽음 처리)

인증: 필요, 방에 참여한 두 사람만. 방에 들어와 있는 동안 상대가 보낸 메시지를 읽음으로 바꿈. 바디 없음.

**Response `204 No Content`**

에러: 401, 403 내가 참여한 방이 아님, 404 없는 방

### POST /api/chat-rooms/{roomId}/confirm (이 사람으로 확정)

인증: 필요, 이 채팅방에서 견주 역할인 사람만(견주 글이면 글 작성자, 도우미 글이면 문의한 사람). 서버가 **예약(reservation)과 산책(walk)을 한 번에 만들고**, 글 상태를 `MATCHED`로 바꾸고, 글의 `price`만큼 견주의 가상머니를 차감해 보관함. 이 처리는 하나의 트랜잭션이라 중간에 실패하면 전부 취소됨. 같은 글의 다른 채팅방은 더 이상 확정할 수 없음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| petId | long | 도우미 글일 때만 O | 맡길 내 반려견. 견주 글이면 글에 연결된 반려견을 쓰므로 생략 |

**Response `201 Created`**

```json
{
  "reservationId": 3,
  "walkId": 7,
  "postId": 12,
  "roomId": 5,
  "walkStatus": "MATCHED",
  "paymentStatus": "HELD",
  "price": 15000,
  "balance": 35000
}
```

에러: 400 이미 확정된 글/잔액 부족/`petId` 누락(도우미 글)/삭제된 반려견, 401, 403 견주 역할이 아님/내 방이 아님/내 반려견이 아님, 404 없는 방

## ③ 지도 및 산책

산책 상태는 아래 순서로 바뀜. 결제는 실제 결제 없이 앱 안 가상머니로 처리함.

1. `MATCHED` (매칭완료): 견주가 채팅에서 확정하면 시작. 견주의 가상머니가 글 금액만큼 보관됨 (`paymentStatus: HELD`)
2. `WALKING` (산책중): 도우미가 산책 시작을 누름. 이때부터 도우미의 GPS 위치 전송이 시작됨
3. `WAITING_CONFIRM` (확인 대기): 도우미가 산책 완료를 누름. GPS 수집이 끝나고 강아지를 돌려받은 견주의 확인을 기다림
4. `DONE` (완료): 견주가 확인 버튼을 누르면 보관된 돈이 도우미에게 들어감 (`PAID`). 견주가 24시간 안에 확인하지 않으면 서버가 자동으로 `DONE` 처리하고 정산함. 이후 리뷰 작성 가능
5. `CANCELED` (취소): `DONE` 전까지 언제든 가능. 보관된 돈이 견주에게 전액 돌아감 (`REFUNDED`)

### GET /api/posts/map (지도용 게시글 위치 조회)

인증: 필요. 지도 중심 좌표 기준 반경 안의 글을 핀으로 그림.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| latitude | number | O | 지도 중심 위도 |
| longitude | number | O | 지도 중심 경도 |
| radius | int | X | 반경(m), 기본 3000 |
| type | string | X | `OWNER_POST` / `HELPER_POST`. 없으면 전체 |

**Response `200 OK`**

```json
{
  "pins": [
    {
      "postId": 12,
      "postType": "OWNER_POST",
      "status": "OPEN",
      "title": "우리 콩이 산책 맡아주세요",
      "latitude": 35.8581,
      "longitude": 128.6306,
      "price": 15000
    }
  ]
}
```

에러: 400 latitude, longitude 누락/범위 오류, 401

### GET /api/walks/{walkId} (산책 상태 조회)

인증: 필요, 이 산책의 견주와 도우미만. 글 위치 좌표도 같이 줘서 지도에 핀을 한 번 찍을 수 있음.

**Response `200 OK`**

```json
{
  "walkId": 7,
  "postId": 12,
  "walkStatus": "WALKING",
  "paymentStatus": "HELD",
  "owner": { "memberId": 1, "nickname": "산책왕" },
  "helper": { "memberId": 2, "nickname": "댕댕도우미" },
  "address": "대구 수성구 범어동",
  "latitude": 35.8581,
  "longitude": 128.6306,
  "price": 15000,
  "matchedAt": "2026-11-09T20:15:00",
  "startedAt": "2026-11-10T18:02:00",
  "completeRequestedAt": null,
  "completedAt": null,
  "canceledAt": null,
  "canceledBy": null,
  "cancelReason": null
}
```

에러: 401, 403 내 산책이 아님, 404 없는 산책

### PATCH /api/walks/{walkId}/status (산책 상태 변경)

인증: 필요, 이 산책에서 도우미 역할인 사람만. 앞 단계로만 바뀌고 건너뛸 수 없음. `WALKING`은 산책 시작, `WAITING_CONFIRM`은 산책 완료 요청(견주 확인 대기, GPS 수집 종료).

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| walkStatus | string | O | `WALKING` 또는 `WAITING_CONFIRM` |

**Response `200 OK`**

```json
{
  "walkId": 7,
  "walkStatus": "WALKING",
  "updatedAt": "2026-11-10T18:02:00"
}
```

에러: 400 순서에 안 맞는 변경(`MATCHED` → `WAITING_CONFIRM` 등), 401, 403 이 산책의 도우미가 아님, 404 없는 산책

### POST /api/walks/{walkId}/complete (산책 완료 확인, 정산)

인증: 필요, 이 산책에서 견주 역할인 사람만. `WAITING_CONFIRM`일 때만 가능. 견주가 강아지를 돌려받고 확인 버튼을 누르면 보관된 돈이 도우미의 가상머니로 바로 들어가고 산책이 `DONE`이 됨. 바디 없음.

**Response `200 OK`**

```json
{
  "walkId": 7,
  "walkStatus": "DONE",
  "paymentStatus": "PAID",
  "completedAt": "2026-11-10T19:05:00"
}
```

에러: 400 `WAITING_CONFIRM` 상태가 아님, 401, 403 이 산책의 견주가 아님, 404 없는 산책

### POST /api/walks/{walkId}/cancel (산책 취소, 환불)

인증: 필요, 이 산책의 견주와 도우미 둘 다 가능. 취소 가능 상태는 `MATCHED`, `WALKING`, `WAITING_CONFIRM`이고 `DONE` 이후는 불가. 보관 중인 금액은 **취소 시점과 상관없이 전액 견주에게 환불**되고 글은 `CLOSED`가 됨(다시 모집하려면 새 글 작성). 산책 중이었다면 GPS 수집도 끝남. (모의결제라 부분 환불 정책은 두지 않음)

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| cancelReason | string | X | 취소 사유, 최대 255자 |

**Response `200 OK`**

```json
{
  "walkId": 7,
  "walkStatus": "CANCELED",
  "paymentStatus": "REFUNDED",
  "canceledAt": "2026-11-10T17:30:00"
}
```

에러: 400 이미 `DONE`/`CANCELED`인 산책, 401, 403 이 산책의 견주도 도우미도 아님, 404 없는 산책

### POST /api/walks/{walkId}/locations (위치 전송)

인증: 필요, 이 산책의 도우미만. `WALKING` 상태일 때만 저장됨. 전송 주기는 10초 정도를 권장(배터리 소모 고려). 화면이 꺼지거나 앱이 백그라운드일 때는 브라우저 제약으로 전송이 끊길 수 있음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| latitude | number | O | 위도 (-90 ~ 90) |
| longitude | number | O | 경도 (-180 ~ 180) |
| recordedAt | string | X | 단말에서 위치를 얻은 시각. 없으면 서버 시각 |

**Response `201 Created`**

```json
{ "locationId": 1203 }
```

에러: 400 좌표 범위 오류/`WALKING`이 아닌 산책, 401, 403 이 산책의 도우미가 아님, 404 없는 산책

### GET /api/walks/{walkId}/locations (이동 경로 조회)

인증: 필요, 이 산책의 견주와 도우미만. 지도 화면에 처음 들어올 때 지금까지의 경로를 한 번에 받고, 이후에는 WebSocket으로 새 위치를 받음. 연결이 끊겼다 다시 이어졌을 때는 마지막으로 받은 `locationId`를 `afterId`로 넣어 빠진 구간만 받음.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| afterId | long | X | 이 ID보다 새 위치만 반환 |

**Response `200 OK`**

```json
{
  "walkStatus": "WALKING",
  "points": [
    { "locationId": 1202, "latitude": 35.8581, "longitude": 128.6306, "recordedAt": "2026-11-10T18:05:00" },
    { "locationId": 1203, "latitude": 35.8584, "longitude": 128.6311, "recordedAt": "2026-11-10T18:05:10" }
  ]
}
```

에러: 401, 403 이 산책의 견주도 도우미도 아님, 404 없는 산책

### 실시간 위치·상태 (WebSocket)

| 구독 주소 | 내용 |
| --- | --- |
| `/topic/walks/{walkId}/location` | 새 위치 `{ "locationId", "latitude", "longitude", "recordedAt" }` |
| `/topic/walks/{walkId}/status` | 산책 상태가 바뀔 때 `{ "walkStatus": "WAITING_CONFIRM" }` (위치 표시를 끝낼 시점을 알려줌) |

위치 기록은 산책이 끝난(`DONE`/`CANCELED`) 뒤 30일이 지나면 서버가 매일 한 번 삭제함. (기획서의 "위치 정보 저장 및 보관 기간 검토" 항목을 30일로 정한 값이며 팀에서 바꿀 수 있음)

## ④ 마이페이지

견주용/도우미용 화면은 프론트가 탭으로 나누고 API는 하나. `/api/members/me`는 로그인한 본인이라 memberId를 보내지 않음.

### GET /api/members/me (내 프로필 조회)

인증: 필요

**Response `200 OK`**

```json
{
  "memberId": 1,
  "email": "dog@example.com",
  "nickname": "산책왕",
  "introduction": "콩이 아빠입니다",
  "activeRegion": "수성구",
  "authority": "USER"
}
```

에러: 401

### PATCH /api/members/me (프로필, 활동지역 수정)

인증: 필요. 바꿀 필드만 보냄. 활동지역은 1개.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| nickname | string | X | 2~10자 |
| introduction | string | X | 자기소개 |
| activeRegion | string | X | 활동지역 1개 |

**Response `200 OK`**: 프로필 조회와 같은 형식

에러: 400 값 형식 오류, 401

### GET /api/members/me/pets (반려견 목록)

인증: 필요. 내가 등록한 반려견만 나오고 삭제한 반려견은 빠짐.

**Response `200 OK`**

```json
{
  "pets": [
    {
      "petId": 3,
      "name": "콩이",
      "age": 3,
      "breed": "말티즈",
      "weight": 4.5,
      "walkTendency": "활발함",
      "caution": "다른 강아지를 보면 짖음",
      "imageUrl": "/api/pets/3/image"
    }
  ]
}
```

에러: 401

### POST /api/members/me/pets (반려견 추가)

인증: 필요

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| name | string | O | 이름 |
| age | int | O | 나이(살) |
| breed | string | O | 견종 |
| weight | number | O | 체중(kg), 소수 가능 |
| walkTendency | string | X | 산책 경향 |
| caution | string | X | 주의사항 |

**Response `201 Created`**: `{ "petId": 3 }`

에러: 400 필수 값 누락/나이·체중 0 이하, 401

### PUT /api/members/me/pets/{petId} (반려견 수정)

인증: 필요, 내 반려견만. Request Body는 반려견 추가와 같음.

**Response `200 OK`**: `{ "petId": 3 }`

에러: 400 값 오류, 401, 403 남의 반려견, 404 없는 반려견

### DELETE /api/members/me/pets/{petId} (반려견 삭제)

인증: 필요, 내 반려견만. **삭제 표시(소프트 삭제, `deleted_at` 기록)** 만 함. 완료된 산책 기록이 반려견을 참조하고 있어서 실제로 지우면 서버 오류가 나기 때문임. 삭제된 반려견은 내 목록에서 사라지지만 지난 산책 기록에는 남음.

**Response `204 No Content`**

에러: 400 모집중(`OPEN`)인 글이나 진행 중인 산책(`MATCHED`, `WALKING`, `WAITING_CONFIRM`)에 쓰이는 반려견, 401, 403 남의 반려견, 404 없는 반려견

### PUT /api/members/me/pets/{petId}/image (반려견 사진 등록·변경)

인증: 필요, 내 반려견만. 반려견을 먼저 추가한 뒤 사진을 올림. 이미 사진이 있으면 덮어씀.

**Request**: `multipart/form-data`, 파일 필드 이름은 `file`. 형식은 jpg, jpeg, png, 크기는 2MB 이하 (팀에서 바꿀 수 있음).

**Response `200 OK`**

```json
{ "imageUrl": "/api/pets/3/image" }
```

에러: 400 파일 없음/형식·크기 오류, 401, 403 남의 반려견, 404 없는 반려견

### GET /api/pets/{petId}/image (반려견 사진 조회)

인증: **불필요**. 브라우저의 `<img src>`는 `Authorization` 헤더를 보낼 수 없어서 로그인 없이 열리게 함. 사진 외의 정보는 포함하지 않음.

**Response `200 OK`**: 이미지 파일 자체(`Content-Type: image/jpeg` 또는 `image/png`). JSON이 아님.

- 프론트는 `imageUrl` 앞에 서버 주소를 붙여 `<img src>`로 사용함. 사진이 없으면 `imageUrl`이 `null`이라 기본 이미지를 보여줌.

에러: 404 사진 없음/없는 반려견

### GET /api/members/me/walks (산책 및 거래내역)

인증: 필요. `role`로 내가 의뢰한 산책(견주 입장)과 내가 맡은 산책(도우미 입장) 중 하나를 골라서 봄.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| role | string | O | `OWNER` = 내가 의뢰한 산책, `HELPER` = 내가 맡은 산책 |
| walkStatus | string | X | 산책 상태 값. 없으면 전체 |
| page, size | int | X | 기본 0, 10 |

**Response `200 OK`**

```json
{
  "content": [
    {
      "walkId": 7,
      "postId": 12,
      "title": "우리 콩이 산책 맡아주세요",
      "partner": { "memberId": 2, "nickname": "댕댕도우미" },
      "walkAt": "2026-11-10T18:00:00",
      "price": 15000,
      "walkStatus": "DONE",
      "paymentStatus": "PAID",
      "reviewWritten": false
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1
}
```

에러: 400 role 누락/role, walkStatus 값 오류, 401

### GET, PATCH /api/members/me/settings (알림 설정)

인증: 필요. GET은 현재 설정 조회, PATCH는 바꿀 항목만 보냄. PATCH Request Body와 GET Response가 같은 형식.

```json
{
  "chatNotification": true,
  "walkStatusNotification": false
}
```

| 필드 | 타입 | 필수(PATCH) | 설명 |
| --- | --- | --- | --- |
| chatNotification | boolean | X | 채팅 알림 |
| walkStatusNotification | boolean | X | 산책 상태 알림 |

에러: 400 boolean이 아닌 값, 401

### PATCH /api/members/me/account (계정 정보 수정)

인증: 필요. 이메일이나 비밀번호를 바꿀 때 현재 비밀번호가 필요함.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| currentPassword | string | O | 현재 비밀번호 |
| email | string | X | 새 이메일 |
| newPassword | string | X | 새 비밀번호, 8자 이상 |

**Response `204 No Content`**

에러: 400 현재 비밀번호가 틀림/형식 오류, 401, 409 이미 쓰는 이메일

### POST /api/members/me/devices (푸시 기기 등록)

인증: 필요. 로그인 직후 브라우저/기기에서 받은 FCM 토큰을 서버에 등록함. 같은 토큰이 이미 있으면(다른 계정으로 쓰던 기기 등) 현재 계정으로 옮기고 `200`을 줌.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| token | string | O | FCM 기기 토큰 |
| platform | string | O | `WEB` / `ANDROID` / `IOS` |

**Response `201 Created`**

```json
{ "deviceTokenId": 4 }
```

에러: 400 필드 누락/platform 값 오류, 401

### DELETE /api/members/me/devices/{deviceTokenId} (푸시 기기 삭제)

인증: 필요, 내 기기만. 로그아웃하기 전에 호출해서 그 기기로 푸시가 가지 않게 함.

**Response `204 No Content`**

에러: 401, 403 남의 기기, 404 없는 기기

### GET /api/members/{memberId} (다른 회원 프로필 조회)

인증: 필요. 글의 `author`나 산책의 `partner`를 눌렀을 때 열리는 프로필 화면용. `{memberId}`가 `me`이면 본인 프로필 조회(`/api/members/me`)가 우선 적용됨.

**Response `200 OK`**

```json
{
  "memberId": 2,
  "nickname": "댕댕도우미",
  "introduction": "강아지 3마리 키워봤어요",
  "activeRegion": "수성구"
}
```

- 이메일, 잔액, 알림 설정, 권한 같은 개인 정보는 응답에 넣지 않음.
- 반려견은 프로필에 공개하지 않음. 견주가 쓴 글의 `pet`(그 글에서 산책 대상이 되는 반려견)만 글 상세에서 보임.
- 받은 리뷰는 `GET /api/members/{memberId}/reviews`로 따로 조회함.

에러: 401, 404 없는 회원

## ⑤ 리뷰

산책이 `DONE`이 된 뒤에 견주와 도우미가 서로에게 별점(1~5)과 후기를 남김. 한 산책에 쓰는 사람마다 1개씩, 최대 2개.

### POST /api/walks/{walkId}/reviews (리뷰 작성)

인증: 필요, 이 산책의 견주와 도우미만. 쓴 리뷰는 상대방이 받음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| rating | int | O | 1~5 |
| content | string | O | 후기, 최대 500자 |

**Response `201 Created`**

```json
{
  "reviewId": 4,
  "walkId": 7,
  "rating": 5,
  "content": "콩이가 산책 내내 신나했어요",
  "createdAt": "2026-11-10T19:30:00"
}
```

에러: 400 별점이 1~5가 아님/내용이 비었거나 500자 초과/아직 `DONE`이 아닌 산책, 401, 403 이 산책의 견주도 도우미도 아님, 404 없는 산책, 409 내가 이미 리뷰를 쓴 산책

### GET /api/members/{memberId}/reviews (받은 리뷰 조회)

인증: 필요. 견주든 도우미든 프로필이나 글 상세에서 그 사람이 받은 리뷰를 최신순으로 보여줌.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| page, size | int | X | 기본 0, 10 |

**Response `200 OK`**

```json
{
  "averageRating": 4.8,
  "reviewCount": 12,
  "content": [
    {
      "reviewId": 4,
      "rating": 5,
      "content": "콩이가 산책 내내 신나했어요",
      "writerNickname": "산책왕",
      "createdAt": "2026-11-10T19:30:00"
    }
  ],
  "page": 0,
  "size": 10
}
```

에러: 401, 404 없는 회원

## ⑥ 가상머니

실제 결제 없이 앱 안 숫자로만 관리함. 흐름: 충전 → 확정할 때 견주 잔액에서 차감해 보관 → 견주가 완료 확인하면 도우미에게 지급 (취소하면 견주에게 환불). 수수료는 없음.

구현 시 주의
- 충전, 보관, 지급, 환불은 **회원 행을 잠그고(비관적 락) 한 트랜잭션 안에서** 처리함. 그래야 동시에 요청이 와도 잔액이 어긋나지 않음.
- 확정 API는 같은 요청이 두 번 와도(더블 클릭) 두 번째는 "이미 확정된 글"로 400이 나가야 함.
- DB에도 잔액이 음수가 되지 않는 제약(`balance >= 0`)이 걸려 있음.

### GET /api/members/me/wallet (내 잔액, 사용 내역)

인증: 필요. 최신순. `amount`는 들어오면 +, 나가면 -.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| page, size | int | X | 기본 0, 10 |

**Response `200 OK`**

```json
{
  "balance": 35000,
  "content": [
    {
      "transactionId": 9,
      "type": "HOLD",
      "amount": -15000,
      "balanceAfter": 35000,
      "walkId": 7,
      "createdAt": "2026-11-09T20:15:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1
}
```

에러: 401

### POST /api/members/me/wallet/charge (가상머니 충전)

인증: 필요. 실제 결제 없이 요청한 금액만큼 잔액을 올림.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| amount | int | O | 1 이상, 1,000,000 이하 |

**Response `200 OK`**

```json
{ "balance": 50000 }
```

에러: 400 amount가 범위를 벗어남, 401

## ⑦ 알림

앱 안 알림 목록(종 아이콘)과 휴대폰 푸시 알림(FCM)으로 알려줌. 앱 안 알림이 기본이고, 푸시는 등록된 기기 토큰이 있을 때만 같이 나감. 마이페이지 알림 설정이 꺼져 있으면 그 종류의 알림(앱 안 알림과 푸시 모두)은 만들지 않음.

| type | 만드는 때 | 받는 사람 | refType |
| --- | --- | --- | --- |
| `CHAT` | 상대가 메시지를 보냄 (받는 사람이 그 채팅방을 보고 있지 않을 때만) | 메시지를 받는 사람 | `ROOM` |
| `WALK_STATUS` | 확정, 산책 시작, 완료 요청, 완료 확인(자동 확정 포함), 취소 | 상태를 바꾼 사람의 상대방 | `WALK` |

### GET /api/notifications (내 알림 목록)

인증: 필요. 최신순. 알림 화면에 들어올 때, 앱이 포그라운드로 돌아올 때, 푸시를 받았을 때 다시 불러오면 됨. `refType`과 `refId`는 누르면 이동할 곳으로, `refType`이 `ROOM`이면 roomId, `WALK`이면 walkId.

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| page, size | int | X | 기본 0, 10 |

**Response `200 OK`**

```json
{
  "unreadCount": 2,
  "content": [
    {
      "notificationId": 21,
      "type": "WALK_STATUS",
      "message": "산책이 끝났어요. 확인 버튼을 눌러주세요.",
      "refType": "WALK",
      "refId": 7,
      "isRead": false,
      "createdAt": "2026-11-10T19:00:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1
}
```

에러: 401

### PATCH /api/notifications/{notificationId}/read (알림 읽음 처리)

인증: 필요, 내 알림만. 바디 없음.

**Response `204 No Content`**

에러: 401, 403 남의 알림, 404 없는 알림

## ⑧ 관리자

모든 관리자 API는 `authority`가 `ADMIN`인 계정만 쓸 수 있고, 서버가 직접 권한을 검사함(프론트가 메뉴를 숨기는 것만으로는 막지 않음). 일반 회원이 호출하면 403.

### GET /api/admin/reports (신고 목록)

| 이름 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| status | string | X | `PENDING` / `REVIEWING` / `RESOLVED` / `REJECTED`. 없으면 전체 |
| page, size | int | X | 기본 0, 10. 최신순 |

**Response `200 OK`**

```json
{
  "content": [
    {
      "reportId": 8,
      "status": "PENDING",
      "reasonType": "AD",
      "post": { "postId": 12, "title": "최저가 사료 팝니다", "visibility": "VISIBLE" },
      "reporter": { "memberId": 3, "nickname": "댕댕이맘" },
      "createdAt": "2026-11-10T20:00:00"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1
}
```

에러: 400 status 값 오류, 401, 403 관리자가 아님

### GET /api/admin/reports/{reportId} (신고 상세)

신고 사유, 신고한 회원, 대상 게시글 내용, 접수 날짜, 처리 상태를 한 번에 확인함.

**Response `200 OK`**

```json
{
  "reportId": 8,
  "status": "PENDING",
  "reasonType": "OTHER",
  "reasonDetail": "산책과 상관없는 판매 글이에요",
  "reporter": { "memberId": 3, "nickname": "댕댕이맘" },
  "post": {
    "postId": 12,
    "postType": "OWNER_POST",
    "title": "최저가 사료 팝니다",
    "content": "...",
    "visibility": "VISIBLE",
    "author": { "memberId": 5, "nickname": "사료왕" }
  },
  "createdAt": "2026-11-10T20:00:00",
  "handledBy": null,
  "adminMemo": null,
  "handledAt": null
}
```

에러: 401, 403 관리자가 아님, 404 없는 신고

### PATCH /api/admin/reports/{reportId} (신고 처리)

신고 상태를 바꾸고, 필요하면 같은 요청에서 게시글을 숨김. 처리 완료(`RESOLVED`)나 반려(`REJECTED`)된 신고는 다시 바꿀 수 없음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| status | string | O | `REVIEWING` / `RESOLVED` / `REJECTED` |
| adminMemo | string | X | 처리 메모, 최대 500자 |
| hidePost | boolean | X | `true`면 게시글을 숨김(`visibility`가 `HIDDEN`이 됨). `RESOLVED`일 때만 사용 가능 |

**Response `200 OK`**

```json
{
  "reportId": 8,
  "status": "RESOLVED",
  "postVisibility": "HIDDEN",
  "handledBy": 9,
  "handledAt": "2026-11-11T10:00:00"
}
```

에러: 400 값 오류/이미 처리된 신고/`RESOLVED`가 아닌데 `hidePost` 사용, 401, 403 관리자가 아님, 404 없는 신고

### PATCH /api/admin/posts/{postId}/visibility (게시글 숨김/해제)

잘못 숨긴 글을 되돌리거나, 신고와 별개로 글을 숨길 때 씀. 작성자가 직접 삭제한(`DELETED`) 글은 바꿀 수 없음.

| 필드 | 타입 | 필수 | 설명 |
| --- | --- | --- | --- |
| visibility | string | O | `VISIBLE` / `HIDDEN` |

**Response `200 OK`**

```json
{ "postId": 12, "visibility": "VISIBLE" }
```

에러: 400 값 오류/삭제된 글, 401, 403 관리자가 아님, 404 없는 글

---

## 부록: 기획서 문구 수정 제안

| 위치 | 기존 | 수정안 |
| --- | --- | --- |
| 5번 표 "결제" | 실제 결제 연동은 하지 않고 금액만 기록 | 앱 내 가상머니 기반 모의결제. 충전 → 확정 시 견주 잔액에서 보관 → 산책 완료 확인 시 도우미에게 지급(취소 시 견주에게 환불). 실제 PG 연동은 하지 않음 |
| 5번 표 "로그인" | JWT 토큰 방식 | JWT (accessToken 30분 + refreshToken 14일) |
| 6번 산책 상태 | 매칭완료 → 산책중 → 완료 | 매칭완료 → 산책중 → 완료 확인 대기 → 완료. 취소는 완료 전까지 언제든 가능. 견주가 24시간 안에 확인하지 않으면 자동 완료 |
| 7번 ERD 표 | 11개 테이블 | `wallet_transaction`(가상머니 거래내역), `refresh_token`, `device_token` 추가 (총 14개). `member`에 권한과 잔액, `post`에 노출 상태(숨김/삭제), `pet`에 삭제 표시 추가 |
| 8번 확장 과제 | 실제 결제(PG) 연동 | 그대로 유지하되 "모의결제는 이번 범위에 포함" 한 줄 추가 |
| 9번 개발 순서 | 회원/로그인 → 반려견 → 게시글 → 게시글 신고 → 관리자 → 채팅방 및 WebSocket → 예약 확정 → 산책 상태 → 실시간 GPS → 알림 및 푸시 → 리뷰 | 회원/로그인 → 반려견 → 게시글 → 게시글 신고 → 관리자 → **가상머니** → 채팅방 및 WebSocket → 예약 확정(돈 보관) → 산책 상태(정산) → 실시간 GPS → 알림 및 푸시 → 리뷰 (확정 API가 잔액을 쓰기 때문에 가상머니가 먼저 필요) |
