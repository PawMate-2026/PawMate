-- =====================================================
-- PawMate DB 스키마 (MySQL 8.x, 14개 테이블)
-- 최종 수정: 2026-11-15
--
-- 이름 규칙: API 명세와 같은 단어를 씀 (DB는 snake_case, API는 camelCase)
--   예) walk_at <-> walkAt, active_region <-> activeRegion
-- 상태값은 VARCHAR + 영문 코드 (Spring: @Enumerated(EnumType.STRING))
-- 삭제는 실제로 지우지 않고 삭제 표시만 함 (post.visibility, pet.deleted_at, member.status)
-- 사진은 파일이 아니라 DB(MEDIUMBLOB)에 직접 저장함
-- ERDCloud 가져오기용으로 DB 생성/선택 문은 주석 처리
-- =====================================================
-- CREATE DATABASE IF NOT EXISTS pawmate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE pawmate;

-- 1. 회원 ------------------------------------------------
CREATE TABLE member (
  member_id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '회원번호',
  email                    VARCHAR(100)  NOT NULL COMMENT '로그인 ID(이메일, 탈퇴하면 withdrawn-{회원번호}@deleted.pawmate로 바뀜)',
  password_hash            VARCHAR(255)  NOT NULL COMMENT 'BCrypt 해시 (API의 password를 암호화해 저장)',
  nickname                 VARCHAR(30)   NOT NULL COMMENT '닉네임 (중복 불가, 탈퇴하면 탈퇴한회원{회원번호}로 바뀜)',
  gender                   VARCHAR(10)   NULL COMMENT '성별 (API 미사용)',
  profile_image            VARCHAR(255)  NULL COMMENT '프로필 사진 (API 미사용)',
  introduction             TEXT          NULL COMMENT '자기소개',
  active_region            VARCHAR(100)  NULL COMMENT '활동지역(1개)',
  active_region_latitude   DOUBLE        NULL COMMENT '활동지역 위도',
  active_region_longitude  DOUBLE        NULL COMMENT '활동지역 경도',
  authority                VARCHAR(20)   NOT NULL DEFAULT 'USER' COMMENT '권한: USER / ADMIN (가입은 항상 USER, 관리자는 DB에서 지정)',
  status                   VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE' COMMENT '계정 상태: ACTIVE / WITHDRAWN(탈퇴, 개인정보 비움)',
  balance                  INT           NOT NULL DEFAULT 0 COMMENT '가상머니 잔액(원)',
  chat_notification        TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '채팅 알림 설정',
  walk_status_notification TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '산책 상태 알림 설정',
  created_at               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '가입일시',
  withdrawn_at             DATETIME      NULL COMMENT '탈퇴일시',
  PRIMARY KEY (member_id),
  UNIQUE KEY uk_member_email (email),
  UNIQUE KEY uk_member_nickname (nickname),
  CONSTRAINT chk_member_balance CHECK (balance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='회원';

-- 2. 리프레시 토큰 (JWT 재발급) ----------------------------
CREATE TABLE refresh_token (
  token_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '토큰번호',
  member_id  BIGINT       NOT NULL COMMENT '회원번호',
  token_hash VARCHAR(255) NOT NULL COMMENT '리프레시 토큰 해시 (API의 refreshToken을 해시해 저장)',
  expires_at DATETIME     NOT NULL COMMENT '만료일시',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '발급일시',
  PRIMARY KEY (token_id),
  UNIQUE KEY uk_refresh_token_hash (token_hash),
  KEY idx_refresh_member (member_id),
  CONSTRAINT fk_refresh_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='리프레시 토큰';

-- 3. 기기 토큰 (FCM 푸시) ---------------------------------
CREATE TABLE device_token (
  device_token_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '기기토큰번호',
  member_id       BIGINT       NOT NULL COMMENT '회원번호',
  token           VARCHAR(255) NOT NULL COMMENT 'FCM 기기 토큰',
  platform        VARCHAR(20)  NOT NULL DEFAULT 'WEB' COMMENT '플랫폼: WEB / ANDROID / IOS',
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시',
  updated_at      DATETIME     NULL COMMENT '갱신일시',
  PRIMARY KEY (device_token_id),
  UNIQUE KEY uk_device_token (token),
  KEY idx_device_member (member_id),
  CONSTRAINT fk_device_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='푸시 기기 토큰 (회원당 여러 기기)';

-- 4. 반려견 -----------------------------------------------
CREATE TABLE pet (
  pet_id        BIGINT        NOT NULL AUTO_INCREMENT COMMENT '반려견번호',
  member_id     BIGINT        NOT NULL COMMENT '주인 회원번호',
  name          VARCHAR(30)   NOT NULL COMMENT '이름',
  age           INT           NOT NULL COMMENT '나이',
  breed         VARCHAR(50)   NOT NULL COMMENT '견종',
  weight        DECIMAL(5,2)  NOT NULL COMMENT '체중(kg)',
  walk_tendency TEXT          NULL COMMENT '산책 경향',
  caution       TEXT          NULL COMMENT '주의사항',
  image_data         MEDIUMBLOB    NULL COMMENT '사진 파일(최대 2MB, 서버에서 크기 제한)',
  image_content_type VARCHAR(50)   NULL COMMENT '사진 형식: image/jpeg / image/png',
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시',
  deleted_at    DATETIME      NULL COMMENT '삭제일시 (소프트 삭제, NULL이면 사용 중)',
  PRIMARY KEY (pet_id),
  KEY idx_pet_member (member_id, deleted_at),
  CONSTRAINT fk_pet_member FOREIGN KEY (member_id) REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='반려견 (회원당 여러 마리, 삭제는 소프트 삭제)';

-- 5. 게시글 -----------------------------------------------
CREATE TABLE post (
  post_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '게시글번호',
  member_id      BIGINT       NOT NULL COMMENT '작성자',
  post_type      VARCHAR(20)  NOT NULL COMMENT '글 종류: OWNER_POST / HELPER_POST',
  pet_id         BIGINT       NULL COMMENT '맡길 반려견 (견주글만)',
  title          VARCHAR(100) NOT NULL COMMENT '제목',
  content        TEXT         NOT NULL COMMENT '내용',
  address        VARCHAR(255) NOT NULL COMMENT '장소(주소)',
  latitude       DOUBLE       NOT NULL COMMENT '위도',
  longitude      DOUBLE       NOT NULL COMMENT '경도',
  walk_at        DATETIME     NOT NULL COMMENT '산책 시작 가능 시각 (희망 시간대의 시작)',
  walk_until     DATETIME     NOT NULL COMMENT '산책 종료 희망 시각 (희망 시간대의 끝)',
  duration_minutes INT        NOT NULL COMMENT '산책 소요 시간(분)',
  price          INT          NOT NULL COMMENT '서버가 요금 기준으로 계산한 예상 금액 (최종 금액은 reservation.price)',
  active_region  VARCHAR(100) NULL COMMENT '활동 지역 (도우미글만)',
  status         VARCHAR(20)  NOT NULL DEFAULT 'OPEN' COMMENT '모집 상태: OPEN / MATCHED / CLOSED',
  visibility     VARCHAR(20)  NOT NULL DEFAULT 'VISIBLE' COMMENT '노출 상태: VISIBLE / HIDDEN(관리자 조치) / DELETED(작성자 삭제, 소프트 삭제)',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '작성일시',
  updated_at     DATETIME     NULL COMMENT '수정일시',
  PRIMARY KEY (post_id),
  KEY idx_post_list (post_type, status, visibility, created_at),
  KEY idx_post_geo (latitude, longitude),
  KEY idx_post_member (member_id),
  CONSTRAINT chk_post_price CHECK (price > 0),
  CONSTRAINT chk_post_duration CHECK (duration_minutes BETWEEN 10 AND 180),
  CONSTRAINT chk_post_window CHECK (TIMESTAMPDIFF(MINUTE, walk_at, walk_until) >= duration_minutes),
  CONSTRAINT fk_post_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_post_pet    FOREIGN KEY (pet_id)    REFERENCES pet (pet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='게시글 (견주글/도우미글, 삭제는 소프트 삭제)';

-- 6. 채팅방 -----------------------------------------------
CREATE TABLE chat_room (
  room_id    BIGINT   NOT NULL AUTO_INCREMENT COMMENT '채팅방번호',
  post_id    BIGINT   NOT NULL COMMENT '게시글번호',
  owner_id   BIGINT   NOT NULL COMMENT '견주 역할 회원번호',
  helper_id  BIGINT   NOT NULL COMMENT '도우미 역할 회원번호',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
  PRIMARY KEY (room_id),
  UNIQUE KEY uk_room_post_members (post_id, owner_id, helper_id),
  KEY idx_room_owner (owner_id),
  KEY idx_room_helper (helper_id),
  CONSTRAINT fk_room_post   FOREIGN KEY (post_id)   REFERENCES post (post_id),
  CONSTRAINT fk_room_owner  FOREIGN KEY (owner_id)  REFERENCES member (member_id),
  CONSTRAINT fk_room_helper FOREIGN KEY (helper_id) REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅방 (문의자별 1:1)';

-- 7. 채팅 메시지 (WebSocket 실시간 전송 + DB 저장) ----------
CREATE TABLE chat_message (
  message_id BIGINT     NOT NULL AUTO_INCREMENT COMMENT '메시지번호',
  room_id    BIGINT     NOT NULL COMMENT '채팅방번호',
  sender_id  BIGINT     NOT NULL COMMENT '발신자',
  content    TEXT       NOT NULL COMMENT '내용',
  is_read    TINYINT(1) NOT NULL DEFAULT 0 COMMENT '상대방 읽음여부',
  sent_at    DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '발신일시',
  PRIMARY KEY (message_id),
  KEY idx_message_room (room_id, message_id),
  KEY idx_message_unread (room_id, is_read, sender_id),
  CONSTRAINT fk_message_room   FOREIGN KEY (room_id)   REFERENCES chat_room (room_id),
  CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 메시지 (대화 기록 유지)';

-- 8. 예약 (확정 시 walk와 같이 생성) ------------------------
CREATE TABLE reservation (
  reservation_id BIGINT      NOT NULL AUTO_INCREMENT COMMENT '예약번호',
  room_id        BIGINT      NOT NULL COMMENT '채팅방번호 (방당 예약 1건)',
  post_id        BIGINT      NOT NULL COMMENT '게시글번호 (글당 예약 1건, 동시 확정 방지)',
  owner_id       BIGINT      NOT NULL COMMENT '견주 역할 회원번호',
  helper_id      BIGINT      NOT NULL COMMENT '도우미 역할 회원번호',
  pet_id         BIGINT      NOT NULL COMMENT '산책 대상 반려견',
  walk_at        DATETIME    NOT NULL COMMENT '확정된 산책 시작 시각 (글 수정과 무관하게 보존)',
  walk_end_at    DATETIME    NOT NULL COMMENT '확정된 산책 종료 시각 (시작 + 소요 시간)',
  price          INT         NOT NULL COMMENT '확정 시 서버가 다시 계산한 최종 금액, 견주가 올려 입력했으면 그 금액 (차감·지급 기준, 글 수정과 무관하게 보존)',
  request_note   TEXT        NULL COMMENT '요청사항',
  status         VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED' COMMENT '예약 상태: CONFIRMED / CANCELED',
  created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '확정일시',
  PRIMARY KEY (reservation_id),
  UNIQUE KEY uk_reservation_room (room_id),
  UNIQUE KEY uk_reservation_post (post_id),
  KEY idx_reservation_owner (owner_id),
  KEY idx_reservation_helper_time (helper_id, walk_at, walk_end_at),
  KEY idx_reservation_pet_time (pet_id, walk_at, walk_end_at),
  CONSTRAINT fk_reservation_room   FOREIGN KEY (room_id)   REFERENCES chat_room (room_id),
  CONSTRAINT fk_reservation_post   FOREIGN KEY (post_id)   REFERENCES post (post_id),
  CONSTRAINT chk_reservation_time  CHECK (walk_end_at > walk_at),
  CONSTRAINT fk_reservation_owner  FOREIGN KEY (owner_id)  REFERENCES member (member_id),
  CONSTRAINT fk_reservation_helper FOREIGN KEY (helper_id) REFERENCES member (member_id),
  CONSTRAINT fk_reservation_pet    FOREIGN KEY (pet_id)    REFERENCES pet (pet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='예약 (채팅에서 확정)';

-- 9. 산책 -------------------------------------------------
CREATE TABLE walk (
  walk_id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '산책번호',
  reservation_id        BIGINT       NOT NULL COMMENT '예약번호 (예약당 산책 1건)',
  walk_status           VARCHAR(20)  NOT NULL DEFAULT 'MATCHED' COMMENT '진행 상태: MATCHED / WALKING / WAITING_CONFIRM / DONE / CANCELED',
  payment_status        VARCHAR(20)  NOT NULL DEFAULT 'HELD' COMMENT '가상머니 상태: HELD(보관) / PAID(도우미 지급) / REFUNDED(견주 환불)',
  matched_at            DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '매칭(확정)일시',
  started_at            DATETIME     NULL COMMENT '산책 시작일시',
  complete_requested_at DATETIME     NULL COMMENT '도우미 완료 요청일시 (24시간 후 자동 확정 기준)',
  completed_at          DATETIME     NULL COMMENT '견주 확인(또는 자동 확정) 일시',
  canceled_at           DATETIME     NULL COMMENT '취소일시',
  canceled_by           BIGINT       NULL COMMENT '취소한 회원번호',
  cancel_reason         VARCHAR(255) NULL COMMENT '취소 사유',
  PRIMARY KEY (walk_id),
  UNIQUE KEY uk_walk_reservation (reservation_id),
  KEY idx_walk_auto_confirm (walk_status, complete_requested_at),
  CONSTRAINT fk_walk_reservation FOREIGN KEY (reservation_id) REFERENCES reservation (reservation_id),
  CONSTRAINT fk_walk_canceled_by FOREIGN KEY (canceled_by)    REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='산책 (진행 상태와 결제 상태의 기준)';

-- 10. 가상머니 거래내역 (모의결제) --------------------------
CREATE TABLE wallet_transaction (
  transaction_id BIGINT      NOT NULL AUTO_INCREMENT COMMENT '거래번호',
  member_id      BIGINT      NOT NULL COMMENT '잔액이 바뀐 회원',
  walk_id        BIGINT      NULL COMMENT '관련 산책 (충전은 NULL)',
  type           VARCHAR(20) NOT NULL COMMENT '유형: CHARGE(충전) / HOLD(보관 차감) / PAY(지급) / REFUND(환불)',
  amount         INT         NOT NULL COMMENT '변동 금액 (들어오면 +, 나가면 -)',
  balance_after  INT         NOT NULL COMMENT '거래 후 잔액',
  created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '거래일시',
  PRIMARY KEY (transaction_id),
  KEY idx_wallet_member (member_id, created_at),
  KEY idx_wallet_walk (walk_id),
  CONSTRAINT fk_wallet_member FOREIGN KEY (member_id) REFERENCES member (member_id),
  CONSTRAINT fk_wallet_walk   FOREIGN KEY (walk_id)   REFERENCES walk (walk_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='가상머니 거래내역 (실제 PG 연동 없음)';

-- 11. 실시간 위치 (GPS 기록, 산책 중 여러 번 저장) ----------
CREATE TABLE live_location (
  location_id BIGINT   NOT NULL AUTO_INCREMENT COMMENT '위치기록번호',
  walk_id     BIGINT   NOT NULL COMMENT '산책번호',
  latitude    DOUBLE   NOT NULL COMMENT '위도',
  longitude   DOUBLE   NOT NULL COMMENT '경도',
  recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '수집일시',
  PRIMARY KEY (location_id),
  KEY idx_location_walk (walk_id, location_id),
  KEY idx_location_recorded (recorded_at),
  CONSTRAINT fk_location_walk FOREIGN KEY (walk_id) REFERENCES walk (walk_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='산책 중 GPS 위치 기록 (종료 후 30일 지나면 배치 삭제)';

-- 12. 리뷰 ------------------------------------------------
CREATE TABLE review (
  review_id  BIGINT   NOT NULL AUTO_INCREMENT COMMENT '리뷰번호',
  walk_id    BIGINT   NOT NULL COMMENT '산책번호',
  writer_id  BIGINT   NOT NULL COMMENT '작성자',
  target_id  BIGINT   NOT NULL COMMENT '후기 받는 사람',
  rating     TINYINT  NOT NULL COMMENT '별점 1~5',
  content    TEXT     NOT NULL COMMENT '후기 내용',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '작성일시',
  PRIMARY KEY (review_id),
  UNIQUE KEY uk_review_walk_writer (walk_id, writer_id),
  KEY idx_review_target (target_id, created_at),
  CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
  CONSTRAINT fk_review_walk   FOREIGN KEY (walk_id)   REFERENCES walk (walk_id),
  CONSTRAINT fk_review_writer FOREIGN KEY (writer_id) REFERENCES member (member_id),
  CONSTRAINT fk_review_target FOREIGN KEY (target_id) REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='리뷰';

-- 13. 알림 (앱 내부 알림, 같은 내용을 푸시로도 발송) --------
CREATE TABLE notification (
  notification_id BIGINT      NOT NULL AUTO_INCREMENT COMMENT '알림번호',
  member_id       BIGINT      NOT NULL COMMENT '받는 회원',
  type            VARCHAR(30) NOT NULL COMMENT '알림유형: CHAT / WALK_STATUS',
  message         TEXT        NOT NULL COMMENT '알림내용',
  ref_type        VARCHAR(20) NULL COMMENT '이동 대상 종류: ROOM / WALK',
  ref_id          BIGINT      NULL COMMENT '이동 대상 번호 (roomId 또는 walkId)',
  is_read         TINYINT(1)  NOT NULL DEFAULT 0 COMMENT '읽음여부',
  created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일시',
  PRIMARY KEY (notification_id),
  KEY idx_noti_member (member_id, is_read, created_at),
  CONSTRAINT fk_noti_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='알림';

-- 14. 신고 ------------------------------------------------
CREATE TABLE report (
  report_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT '신고번호',
  reporter_id   BIGINT       NOT NULL COMMENT '신고한 회원',
  post_id       BIGINT       NOT NULL COMMENT '신고 대상 게시글',
  reason_type   VARCHAR(30)  NOT NULL COMMENT '신고 사유: AD(홍보) / IRRELEVANT(산책 무관) / INAPPROPRIATE(부적절) / OTHER(직접 입력)',
  reason_detail TEXT         NULL COMMENT '신고 내용 (OTHER는 필수)',
  status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '처리 상태: PENDING / REVIEWING / RESOLVED / REJECTED',
  handled_by    BIGINT       NULL COMMENT '처리한 관리자 회원번호',
  admin_memo    TEXT         NULL COMMENT '관리자 처리 메모',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '신고일시',
  handled_at    DATETIME     NULL COMMENT '처리일시',
  PRIMARY KEY (report_id),
  UNIQUE KEY uk_report_reporter_post (reporter_id, post_id),
  KEY idx_report_status (status, created_at),
  KEY idx_report_post (post_id),
  CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES member (member_id),
  CONSTRAINT fk_report_post     FOREIGN KEY (post_id)     REFERENCES post (post_id),
  CONSTRAINT fk_report_admin    FOREIGN KEY (handled_by)  REFERENCES member (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='게시글 신고';
