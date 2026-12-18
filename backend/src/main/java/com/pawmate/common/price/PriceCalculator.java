package com.pawmate.common.price;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * PawMate 산책 요금 계산기. 금액은 항상 서버가 이 클래스로 계산한다. (프론트가 보낸 금액을 믿지 않는다)
 *
 *   price = 기본요금(소요 시간) + 체중 추가 + 야간 추가
 *
 * ① 기본요금: 30분 이하 15,000원, 30분을 넘으면 10분마다 2,000원 추가 (10분 단위 올림, 예: 35분 → 40분으로 계산)
 * ② 체중 추가: 10kg 미만 0원 / 10kg 이상 20kg 미만 +3,000원 / 20kg 이상 +6,000원
 *    - 도우미 글은 반려견이 정해지지 않으므로 weightKg 에 null 을 넘기면 체중 추가 없이 계산한다.
 *      (확정할 때 견주가 반려견을 고르면 그 체중으로 다시 계산한다)
 * ③ 야간 추가: 산책 시작 시각이 21:00 이상이거나 06:00 미만이면 +3,000원 (시작 시각만 본다)
 *
 * 규칙이 바뀌면 아래 상수만 고치면 된다. 글 작성(게시글)과 예약 확정(예약)이 같은 클래스를 쓰므로
 * 두 곳의 금액이 어긋나지 않는다.
 *
 * 사용 예)
 *   PriceDetail d = PriceCalculator.calculate(60, new BigDecimal("28"), LocalDateTime.of(2026, 11, 10, 21, 30));
 *   d.total();  // 30000
 */
public final class PriceCalculator {

    // 소요 시간 (post 테이블 제약과 같은 범위)
    public static final int MIN_DURATION_MINUTES = 10;
    public static final int MAX_DURATION_MINUTES = 180;

    // ① 기본요금
    public static final int BASE_MINUTES = 30;
    public static final int BASE_PRICE = 15_000;
    public static final int EXTRA_UNIT_MINUTES = 10;
    public static final int EXTRA_UNIT_PRICE = 2_000;

    // ② 체중 (kg, 이상 기준)
    public static final BigDecimal MEDIUM_FROM_KG = new BigDecimal("10");
    public static final BigDecimal LARGE_FROM_KG = new BigDecimal("20");
    public static final int MEDIUM_SURCHARGE = 3_000;
    public static final int LARGE_SURCHARGE = 6_000;

    // ③ 야간 (시작 시각이 NIGHT_START 이상이거나 NIGHT_END 미만)
    public static final LocalTime NIGHT_START = LocalTime.of(21, 0);
    public static final LocalTime NIGHT_END = LocalTime.of(6, 0);
    public static final int NIGHT_SURCHARGE = 3_000;

    private PriceCalculator() {
    }

    /**
     * @param durationMinutes 산책 소요 시간(분), 10 ~ 180
     * @param weightKg        반려견 체중(kg). 반려견이 아직 정해지지 않았으면 null (체중 추가 없음)
     * @param walkAt          산책 시작 시각 (야간 여부 판단용)
     * @throws IllegalArgumentException 소요 시간이 범위 밖이거나 walkAt 이 null 일 때
     */
    public static PriceDetail calculate(int durationMinutes, BigDecimal weightKg, LocalDateTime walkAt) {
        if (durationMinutes < MIN_DURATION_MINUTES || durationMinutes > MAX_DURATION_MINUTES) {
            throw new IllegalArgumentException(
                    "소요 시간은 " + MIN_DURATION_MINUTES + "분 이상 " + MAX_DURATION_MINUTES + "분 이하여야 합니다.");
        }
        if (walkAt == null) {
            throw new IllegalArgumentException("산책 시작 시각이 필요합니다.");
        }
        return new PriceDetail(basePrice(durationMinutes), weightSurcharge(weightKg), nightSurcharge(walkAt));
    }

    private static int basePrice(int durationMinutes) {
        if (durationMinutes <= BASE_MINUTES) {
            return BASE_PRICE;
        }
        int extraMinutes = durationMinutes - BASE_MINUTES;
        int units = (extraMinutes + EXTRA_UNIT_MINUTES - 1) / EXTRA_UNIT_MINUTES; // 올림
        return BASE_PRICE + units * EXTRA_UNIT_PRICE;
    }

    private static int weightSurcharge(BigDecimal weightKg) {
        if (weightKg == null) {
            return 0;
        }
        if (weightKg.compareTo(LARGE_FROM_KG) >= 0) {
            return LARGE_SURCHARGE;
        }
        if (weightKg.compareTo(MEDIUM_FROM_KG) >= 0) {
            return MEDIUM_SURCHARGE;
        }
        return 0;
    }

    private static int nightSurcharge(LocalDateTime walkAt) {
        LocalTime time = walkAt.toLocalTime();
        boolean night = !time.isBefore(NIGHT_START) || time.isBefore(NIGHT_END);
        return night ? NIGHT_SURCHARGE : 0;
    }
}
