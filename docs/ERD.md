# PawMate ERD (v3.2, 2026-11-14)

![PawMate ERD](./erd-v3.png)

## ERD (Mermaid)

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
        INT balance "가상머니 잔액"
        TINYINT(1) chat_notification "채팅 알림 설정"
        TINYINT(1) walk_status_notification "산책 상태 알림 설정"
        DATETIME created_at "가입일시"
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
        DATETIME walk_at "산책 희망 날짜·시간"
        INT price "제시"
        VARCHAR(100) active_region "활동 지역"
        VARCHAR(100) available_time "가능 시간"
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
        BIGINT owner_id FK "견주 역할 회원번호"
        BIGINT helper_id FK "도우미 역할 회원번호"
        BIGINT pet_id FK "산책 대상 반려견"
        DATETIME walk_at "확정된 산책 날짜·시간"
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

> 관계선은 부모 1 : 자식 N 입니다. 선 위 글자는 자식 쪽 FK 컬럼입니다. 이 다이어그램은 `schema.sql`에서 생성했습니다.

- ERDCloud: https://www.erdcloud.com/d/gCBdoCeFEuDApwhf9
- DDL: [schema.sql](./schema.sql)
- API 명세: [API.md](./API.md)

## 테이블 (14개)

member, pet, post, walk, chat_room, chat_message, review, report 등 14개 테이블.
전체 컬럼과 제약조건은 `schema.sql`을 기준으로 합니다.

## v3.2 변경 사항

| 구분 | 내용 |
|---|---|
| post | `introduction` 삭제. 작성자 소개는 `member.introduction`을 프로필로 조회 |
| 회원 | 가입은 통합. 견주/도우미 구분은 계정이 아니라 글·산책 단위 |
| pet | 사진을 DB에 저장: `image_data`(MEDIUMBLOB, 최대 2MB), `image_content_type` 추가 |
| API | `GET /api/members/{memberId}`, `PUT /api/members/me/pets/{petId}/image`, `GET /api/pets/{petId}/image` 추가 |

## 참고

- 반려견 정보는 게시글 상세의 `pet` 객체로만 공개됩니다.
- 사진은 `imageUrl`(`/api/pets/{petId}/image`)로 제공되며, `<img>` 태그 사용을 위해 조회는 인증 없이 허용합니다.
