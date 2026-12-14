# PawMate ERD

마지막 수정: 2026-11-15

PawMate DB는 14개 테이블, 27개 외래키(FK)로 이루어져 있음. 전체 컬럼과 제약조건은 [schema.sql](./schema.sql)이 기준이고, 이 문서는 그 구조를 그림과 설명으로 풀어 쓴 것임. API 이름과 DB 이름은 같은 단어를 씀(`walk_at` ↔ `walkAt`). API 동작은 [API.md](./API.md) 참고.

- ERDCloud: https://www.erdcloud.com/d/gCBdoCeFEuDApwhf9

## ERD

```mermaid
erDiagram
    member ||--o{ refresh_token : "member_id"
    member ||--o{ device_token : "member_id"
    member ||--o{ pet : "member_id"
    member ||--o{ post : "member_id"
    pet ||--o{ post : "pet_id"
    post ||--o{ chat_room : "post_id"
    member ||--o{ chat_room : "owner_id"
    member ||--o{ chat_room : "helper_id"
    chat_room ||--o{ chat_message : "room_id"
    member ||--o{ chat_message : "sender_id"
    chat_room ||--o{ reservation : "room_id"
    post ||--o{ reservation : "post_id"
    member ||--o{ reservation : "owner_id"
    member ||--o{ reservation : "helper_id"
    pet ||--o{ reservation : "pet_id"
    reservation ||--o{ walk : "reservation_id"
    member ||--o{ walk : "canceled_by"
    member ||--o{ wallet_transaction : "member_id"
    walk ||--o{ wallet_transaction : "walk_id"
    walk ||--o{ live_location : "walk_id"
    walk ||--o{ review : "walk_id"
    member ||--o{ review : "writer_id"
    member ||--o{ review : "target_id"
    member ||--o{ notification : "member_id"
    member ||--o{ report : "reporter_id"
    post ||--o{ report : "post_id"
    member ||--o{ report : "handled_by"
    member {
        BIGINT member_id PK "회원번호"
        VARCHAR(100) email "로그인 ID"
        VARCHAR(255) password_hash "BCrypt 해시"
        VARCHAR(30) nickname "닉네임"
        VARCHAR(10) gender "성별"
        VARCHAR(255) profile_image "프로필 사진"
        TEXT introduction "자기소개"
        VARCHAR(100) active_region "활동지역"
        DOUBLE active_region_latitude "활동지역 위도"
        DOUBLE active_region_longitude "활동지역 경도"
        VARCHAR(20) authority "권한"
        VARCHAR(20) status "계정 상태"
        INT balance "가상머니 잔액"
        TINYINT(1) chat_notification "채팅 알림 설정"
        TINYINT(1) walk_status_notification "산책 상태 알림 설정"
        DATETIME created_at "가입일시"
        DATETIME withdrawn_at "탈퇴일시"
    }
    refresh_token {
        BIGINT token_id PK "토큰번호"
        BIGINT member_id FK "회원번호"
        VARCHAR(255) token_hash "리프레시 토큰 해시"
        DATETIME expires_at "만료일시"
        DATETIME created_at "발급일시"
    }
    device_token {
        BIGINT device_token_id PK "기기토큰번호"
        BIGINT member_id FK "회원번호"
        VARCHAR(255) token "FCM 기기 토큰"
        VARCHAR(20) platform "플랫폼"
        DATETIME created_at "등록일시"
        DATETIME updated_at "갱신일시"
    }
    pet {
        BIGINT pet_id PK "반려견번호"
        BIGINT member_id FK "주인 회원번호"
        VARCHAR(30) name "이름"
        INT age "나이"
        VARCHAR(50) breed "견종"
        DECIMAL(5,2) weight "체중"
        TEXT walk_tendency "산책 경향"
        TEXT caution "주의사항"
        MEDIUMBLOB image_data "사진 파일"
        VARCHAR(50) image_content_type "사진 형식"
        DATETIME created_at "등록일시"
        DATETIME deleted_at "삭제일시"
    }
    post {
        BIGINT post_id PK "게시글번호"
        BIGINT member_id FK "작성자"
        VARCHAR(20) post_type "글 종류"
        BIGINT pet_id FK "맡길 반려견"
        VARCHAR(100) title "제목"
        TEXT content "내용"
        VARCHAR(255) address "장소"
        DOUBLE latitude "위도"
        DOUBLE longitude "경도"
        DATETIME walk_at "산책 시작 가능 시각"
        DATETIME walk_until "산책 종료 희망 시각"
        INT duration_minutes "산책 소요 시간(분)"
        INT price "예상 금액"
        VARCHAR(100) active_region "활동 지역"
        VARCHAR(20) status "모집 상태"
        VARCHAR(20) visibility "노출 상태"
        DATETIME created_at "작성일시"
        DATETIME updated_at "수정일시"
    }
    chat_room {
        BIGINT room_id PK "채팅방번호"
        BIGINT post_id FK "게시글번호"
        BIGINT owner_id FK "견주 역할 회원번호"
        BIGINT helper_id FK "도우미 역할 회원번호"
        DATETIME created_at "생성일시"
    }
    chat_message {
        BIGINT message_id PK "메시지번호"
        BIGINT room_id FK "채팅방번호"
        BIGINT sender_id FK "발신자"
        TEXT content "내용"
        TINYINT(1) is_read "상대방 읽음여부"
        DATETIME sent_at "발신일시"
    }
    reservation {
        BIGINT reservation_id PK "예약번호"
        BIGINT room_id FK "채팅방번호"
        BIGINT post_id FK "게시글번호"
        BIGINT owner_id FK "견주 역할 회원번호"
        BIGINT helper_id FK "도우미 역할 회원번호"
        BIGINT pet_id FK "산책 대상 반려견"
        DATETIME walk_at "확정된 산책 시작 시각"
        DATETIME walk_end_at "확정된 산책 종료 시각"
        INT price "확정 금액"
        TEXT request_note "요청사항"
        VARCHAR(20) status "예약 상태"
        DATETIME created_at "확정일시"
    }
    walk {
        BIGINT walk_id PK "산책번호"
        BIGINT reservation_id FK "예약번호"
        VARCHAR(20) walk_status "진행 상태"
        VARCHAR(20) payment_status "가상머니 상태"
        DATETIME matched_at "매칭"
        DATETIME started_at "산책 시작일시"
        DATETIME complete_requested_at "도우미 완료 요청일시"
        DATETIME completed_at "견주 확인"
        DATETIME canceled_at "취소일시"
        BIGINT canceled_by FK "취소한 회원번호"
        VARCHAR(255) cancel_reason "취소 사유"
    }
    wallet_transaction {
        BIGINT transaction_id PK "거래번호"
        BIGINT member_id FK "잔액이 바뀐 회원"
        BIGINT walk_id FK "관련 산책"
        VARCHAR(20) type "유형"
        INT amount "변동 금액"
        INT balance_after "거래 후 잔액"
        DATETIME created_at "거래일시"
    }
    live_location {
        BIGINT location_id PK "위치기록번호"
        BIGINT walk_id FK "산책번호"
        DOUBLE latitude "위도"
        DOUBLE longitude "경도"
        DATETIME recorded_at "수집일시"
    }
    review {
        BIGINT review_id PK "리뷰번호"
        BIGINT walk_id FK "산책번호"
        BIGINT writer_id FK "작성자"
        BIGINT target_id FK "후기 받는 사람"
        TINYINT rating "별점 1~5"
        TEXT content "후기 내용"
        DATETIME created_at "작성일시"
    }
    notification {
        BIGINT notification_id PK "알림번호"
        BIGINT member_id FK "받는 회원"
        VARCHAR(30) type "알림유형"
        TEXT message "알림내용"
        VARCHAR(20) ref_type "이동 대상 종류"
        BIGINT ref_id "이동 대상 번호"
        TINYINT(1) is_read "읽음여부"
        DATETIME created_at "생성일시"
    }
    report {
        BIGINT report_id PK "신고번호"
        BIGINT reporter_id FK "신고한 회원"
        BIGINT post_id FK "신고 대상 게시글"
        VARCHAR(30) reason_type "신고 사유"
        TEXT reason_detail "신고 내용"
        VARCHAR(20) status "처리 상태"
        BIGINT handled_by FK "처리한 관리자 회원번호"
        TEXT admin_memo "관리자 처리 메모"
        DATETIME created_at "신고일시"
        DATETIME handled_at "처리일시"
    }
```

> 관계선은 부모 1 : 자식 N 입니다. 선 위 글자는 자식 쪽 FK 컬럼입니다. 이 다이어그램은 `schema.sql`에서 만들었습니다.

## 한눈에 보는 구조

회원(`member`)을 가운데 두고 세 갈래로 이어짐.

- **글 → 채팅 → 예약 → 산책**: 글(`post`)에 문의하면 채팅방(`chat_room`)이 생기고, 채팅방에서 확정하면 예약(`reservation`)과 산책(`walk`)이 한 번에 만들어짐. 산책에서 돈 이동(`wallet_transaction`), 위치(`live_location`), 리뷰(`review`)가 생김.
- **계정 부속**: 로그인 유지(`refresh_token`), 푸시 기기(`device_token`), 반려견(`pet`).
- **운영**: 알림(`notification`), 게시글 신고(`report`).

## 테이블 설명

### 회원 영역

| 테이블 | 역할 | 알아둘 점 |
| --- | --- | --- |
| `member` | 회원 한 명 | 견주/도우미 구분 컬럼이 없음(역할은 글·산책마다 정해짐). `email`, `nickname`은 중복 불가. `balance`는 가상머니 잔액(0 이상). `authority`는 일반/관리자(관리자는 DB에서 직접 지정). 탈퇴하면 `status`가 `WITHDRAWN`이 되고 이메일·닉네임은 바뀌며 소개·활동지역은 비워짐(행은 남음) |
| `refresh_token` | 로그인 유지용 토큰 | 원문이 아니라 해시만 저장. 한 번 쓰면 폐기. 회원이 지워질 때 같이 지워짐 |
| `device_token` | 푸시 받을 기기 | 회원 한 명이 여러 기기를 쓸 수 있음. 같은 토큰은 한 번만 저장됨(다른 계정으로 옮겨 쓸 수 있음) |
| `pet` | 반려견 | 사진을 파일이 아니라 `image_data`(MEDIUMBLOB, 최대 2MB)에 저장하고 `image_content_type`에 종류를 기록. 삭제는 `deleted_at` 표시만 함. 글이나 산책에 쓰이는 반려견은 삭제할 수 없음 |

### 글·채팅·예약 영역

| 테이블 | 역할 | 알아둘 점 |
| --- | --- | --- |
| `post` | 견주 글 / 도우미 글 | `post_type`으로 구분. 산책 시간은 `walk_at`(시작 가능) ~ `walk_until`(종료 희망) 사이에 `duration_minutes`분. `price`는 서버가 계산한 예상 금액일 뿐 최종 금액은 `reservation.price`. `status`는 모집 상태(`OPEN`/`MATCHED`/`CLOSED`), `visibility`는 노출 상태(`VISIBLE`/`HIDDEN`/`DELETED`)로 서로 별개. 자기소개는 글이 아니라 `member.introduction` 사용 |
| `chat_room` | 문의자별 1:1 채팅방 | 같은 글에 같은 두 사람의 방은 하나만. 글 작성자와 문의자 중 누가 견주인지 `owner_id`, `helper_id`로 기록 |
| `chat_message` | 채팅 메시지 | WebSocket으로 보내면서 DB에도 저장. `is_read`로 읽음 표시 |
| `reservation` | 확정된 약속 | 확정 순간의 시작·종료 시각(`walk_at`, `walk_end_at`)과 최종 금액(`price`)을 보존(글을 고쳐도 안 바뀜). 방당 1건(`room_id`), **글당 1건**(`post_id` UNIQUE)이라 같은 글의 이중 예약을 DB가 막음. 도우미·반려견별 시간 겹침 조회용 인덱스가 있음 |

### 산책·돈 영역

| 테이블 | 역할 | 알아둘 점 |
| --- | --- | --- |
| `walk` | 산책 진행 | 예약당 1건. `walk_status`는 진행 단계(`MATCHED` → `WALKING` → `WAITING_CONFIRM` → `DONE`, 또는 `CANCELED`), `payment_status`는 돈 상태(`HELD` 보관 / `PAID` 도우미 지급 / `REFUNDED` 견주 환불). 시작·완료 요청·완료·취소 시각을 각각 기록 |
| `wallet_transaction` | 가상머니 거래내역 | 충전(`CHARGE`), 보관(`HOLD`), 지급(`PAY`), 환불(`REFUND`)마다 한 줄. 들어오면 +, 나가면 -이고 거래 후 잔액을 같이 기록 |
| `live_location` | 산책 중 위치 기록 | 몇 초마다 좌표를 저장. 산책이 끝난 뒤 30일이 지나면 삭제 |
| `review` | 산책 후 리뷰 | 산책 한 건에 쓴 사람마다 1개씩(최대 2개). 별점은 1~5 |

### 알림·운영 영역

| 테이블 | 역할 | 알아둘 점 |
| --- | --- | --- |
| `notification` | 앱 안 알림 | 채팅(`CHAT`), 산책 상태(`WALK_STATUS`) 두 종류. `ref_type`, `ref_id`로 누르면 이동할 곳(채팅방 또는 산책)을 가리킴. 같은 내용을 푸시로도 보냄 |
| `report` | 게시글 신고 | 신고한 회원, 대상 글, 사유, 처리 상태(`PENDING` → `REVIEWING` → `RESOLVED`/`REJECTED`), 처리한 관리자와 메모를 기록 |

## 관계 정리

- `member`는 16개의 FK에서 참조되는 중심 테이블임. 채팅방, 예약, 리뷰처럼 "두 사람"이 나오는 곳은 FK가 둘(예: `owner_id`, `helper_id`)이라 선이 여러 개로 보임.
- 한 글에 여러 사람이 문의할 수 있어서 `post` 1 : `chat_room` N이지만, 확정은 한 번뿐이라 `post` 1 : `reservation` 0..1임.
- `reservation` 1 : `walk` 1이고, `walk` 하나에 거래내역, 위치 기록, 리뷰가 여러 개 붙음.
- 회원이 지워지면 함께 지워지는 것은 `refresh_token`, `device_token`, `notification`뿐임(`ON DELETE CASCADE`). 나머지는 기록을 남겨야 해서 회원 행을 지우지 않고 탈퇴 표시만 함.

## 지켜야 할 규칙 (DB가 막는 것)

| 규칙 | 걸려 있는 곳 |
| --- | --- |
| 이메일, 닉네임 중복 불가 | `member` UNIQUE |
| 가상머니 잔액은 음수가 될 수 없음 | `member.balance >= 0` |
| 금액은 1원 이상, 소요 시간은 10~180분 | `post` CHECK |
| 시간대 길이는 소요 시간 이상이어야 함 | `post` CHECK (`walk_at` ~ `walk_until`) |
| 예약 종료는 시작보다 뒤 | `reservation` CHECK |
| 한 글에 예약은 1건, 한 채팅방에 예약은 1건 | `reservation.post_id`, `room_id` UNIQUE |
| 별점은 1~5 | `review` CHECK |
| 같은 FCM 토큰은 한 번만 | `device_token.token` UNIQUE |

시간 겹침 검사(같은 도우미나 같은 반려견에 겹치는 예약 금지)와 잔액 확인은 DB가 아니라 서버가 확정 API 안에서 처리함. 자세한 순서는 API.md의 확정 API 설명 참고.

## 참고

- 반려견 정보는 글 상세의 `pet` 객체로만 공개됨. 사진은 `imageUrl`(`/api/pets/{petId}/image`)로 제공하고, `<img>` 태그로 바로 쓰려고 조회는 인증 없이 열어 둠.
- 상태값은 모두 `VARCHAR` + 영문 코드이고, Spring에서는 `@Enumerated(EnumType.STRING)`으로 매핑함.
- DB에는 있지만 API에서 아직 쓰지 않는 컬럼: `member.gender`, `member.profile_image`.
