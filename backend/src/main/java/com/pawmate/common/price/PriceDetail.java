package com.pawmate.common.price;

/**
 * 산책 요금 계산 내역. 응답의 priceDetail 로 내려주면 화면에서 "기본 21,000 + 체중 6,000 + 야간 3,000"처럼 보여 줄 수 있다.
 * DB 컬럼이 아니라 계산 값이다. (DB에는 합계만 post.price / reservation.price 로 저장)
 *
 * @param base   시간 기준 기본요금
 * @param weight 체중 추가요금 (반려견이 정해지지 않았거나 소형이면 0)
 * @param night  야간 추가요금 (시작 시각이 21:00 이상 또는 06:00 미만이면 +, 아니면 0)
 */
public record PriceDetail(int base, int weight, int night) {

    /** 합계 = 기본 + 체중 + 야간 */
    public int total() {
        return base + weight + night;
    }
}
