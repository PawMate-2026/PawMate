# PawMate
반려동물 산책 대행 서비스 개발 프로젝트


## ERD

```mermaid
erDiagram
  MEMBER ||--o{ NOTIFICATION : "받음"
  MEMBER ||--o{ PET : "키움"
  MEMBER ||--o{ POST : "작성"
  PET |o--o{ POST : "견주글에 등장"
  POST ||--o{ CHAT_ROOM : "문의 발생"
  MEMBER ||--o{ CHAT_ROOM : "견주로 참여"
  MEMBER ||--o{ CHAT_ROOM : "대행자로 참여"
  CHAT_ROOM ||--o{ CHAT_MESSAGE : "포함"
  MEMBER ||--o{ CHAT_MESSAGE : "보냄"
  CHAT_ROOM ||--o| RESERVATION : "확정되면 생성"
  MEMBER ||--o{ RESERVATION : "견주로 의뢰"
  MEMBER ||--o{ RESERVATION : "대행자로 수행"
  PET ||--o{ RESERVATION : "산책 대상"
  RESERVATION ||--o| WALK : "실제 진행"
  WALK ||--o| LIVE_LOCATION : "위치 기록"
  WALK ||--o{ REVIEW : "후기"
  MEMBER ||--o{ REVIEW : "작성함"
  MEMBER ||--o{ REVIEW : "받음"

  MEMBER {
    bigint member_id PK "회원번호"
    varchar login_id UK "로그인 ID"
    varchar password_hash "비밀번호 해시"
    varchar nickname "닉네임"
    varchar gender "성별"
    varchar profile_image "프로필 사진"
    text introduction "자기소개"
    varchar region_name "활동지역"
    double region_lat "활동지역 위도"
    double region_lng "활동지역 경도"
    boolean chat_noti_on "채팅 알림"
    boolean walk_noti_on "산책 상태 알림"
    datetime created_at "가입일시"
  }
  PET {
    bigint pet_id PK "반려견번호"
    bigint member_id FK "회원번호"
    varchar name "이름"
    int age "나이"
    varchar breed "품종"
    decimal weight "몸무게"
    text walk_tendency "산책 경향"
    text caution_notes "주의사항"
    varchar image "사진"
    datetime created_at "등록일시"
  }
  POST {
    bigint post_id PK "게시글번호"
    bigint member_id FK "작성자"
    varchar post_type "견주글 또는 대행자글"
    bigint pet_id FK "견주글만 사용"
    varchar title "제목"
    text content "내용"
    varchar place_name "장소"
    double lat "위도"
    double lng "경도"
    date wish_date "희망 날짜"
    time wish_start_time "희망 시작"
    time wish_end_time "희망 종료"
    int price "제시 금액"
    varchar recruit_status "모집중 또는 마감"
    datetime created_at "작성일시"
  }
  CHAT_ROOM {
    bigint room_id PK "채팅방번호"
    bigint owner_id FK "견주 회원번호"
    bigint helper_id FK "대행자 회원번호"
    bigint post_id FK "게시글번호"
    datetime created_at "생성일시"
    datetime accepted_at "수락일시"
  }
  CHAT_MESSAGE {
    bigint message_id PK "메시지번호"
    bigint room_id FK "채팅방번호"
    bigint sender_id FK "발신자"
    text content "내용"
    boolean is_read "읽음여부"
    datetime sent_at "발신일시"
  }
  RESERVATION {
    bigint reservation_id PK "예약번호"
    bigint room_id FK "채팅방번호"
    bigint owner_id FK "견주 회원번호"
    bigint helper_id FK "대행자 회원번호"
    bigint pet_id FK "반려견번호"
    date wish_date "희망날짜"
    time wish_start_time "희망시작시간"
    time wish_end_time "희망종료시간"
    int price "확정 금액"
    text request_note "요청사항"
    varchar status "확정 또는 취소"
    datetime created_at "생성일시"
  }
  WALK {
    bigint walk_id PK "산책번호"
    bigint reservation_id FK "예약번호"
    datetime started_at "시작일시"
    datetime ended_at "종료일시"
    varchar progress_status "산책 전, 산책중, 완료"
  }
  LIVE_LOCATION {
    bigint walk_id PK "산책번호"
    double lat "위도"
    double lng "경도"
    datetime updated_at "갱신일시"
  }
  REVIEW {
    bigint review_id PK "리뷰번호"
    bigint walk_id FK "산책번호"
    bigint writer_id FK "작성자"
    bigint target_id FK "후기 받는 사람"
    tinyint rating "별점 1~5"
    text content "후기 내용"
    datetime created_at "작성일시"
  }
  NOTIFICATION {
    bigint notification_id PK "알림번호"
    bigint member_id FK "회원번호"
    varchar noti_type "알림유형"
    text content "알림내용"
    boolean is_read "읽음여부"
    datetime created_at "생성일시"
  }
```

## 테이블 설명

| 테이블 | 한글 이름 | 설명 |
|---|---|---|
| MEMBER | 회원 | 가입한 사람 정보 (한 계정으로 견주·도우미 모두 가능) |
| PET | 반려견 | 회원이 등록한 강아지 정보 |
| POST | 게시글 | 견주글 / 대행자글 (post_type으로 구분) |
| CHAT_ROOM | 채팅방 | 게시글 문의 시 생기는 1:1 대화방 |
| CHAT_MESSAGE | 채팅메시지 | 채팅방 안의 대화 내용 |
| RESERVATION | 예약 | 채팅에서 확정한 산책 약속 |
| WALK | 산책 | 실제 산책 진행 기록 (지도 상태 표시 기준) |
| LIVE_LOCATION | 현재위치 | 실시간 GPS 위치 (2차 개발) |
| REVIEW | 리뷰 | 산책 후 별점과 후기 |
| NOTIFICATION | 알림 | 회원이 받은 알림 내역 |

## 상태값

| 컬럼 | 값 |
|---|---|
| POST.recruit_status | 모집중 / 마감 |
| RESERVATION.status | 확정 / 취소 |
| WALK.progress_status | 산책 전 / 산책중 / 완료 |
