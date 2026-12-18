package com.pawmate.common.price;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class PriceCalculatorTest {

    private static LocalDateTime at(int hour, int minute) {
        return LocalDateTime.of(2026, 11, 10, hour, minute);
    }

    @Test
    void 기본요금은_시간에_따라_계산된다() {
        assertThat(PriceCalculator.calculate(10, null, at(18, 0)).base()).isEqualTo(15_000); // 최소 요금
        assertThat(PriceCalculator.calculate(30, null, at(18, 0)).base()).isEqualTo(15_000);
        assertThat(PriceCalculator.calculate(60, null, at(18, 0)).base()).isEqualTo(21_000);
        assertThat(PriceCalculator.calculate(90, null, at(18, 0)).base()).isEqualTo(27_000);
        assertThat(PriceCalculator.calculate(180, null, at(18, 0)).base()).isEqualTo(45_000); // 최대
    }

    @Test
    void 십분_단위가_아니면_올림한다() {
        assertThat(PriceCalculator.calculate(31, null, at(18, 0)).base()).isEqualTo(17_000);
        assertThat(PriceCalculator.calculate(35, null, at(18, 0)).base()).isEqualTo(17_000);
        assertThat(PriceCalculator.calculate(40, null, at(18, 0)).base()).isEqualTo(17_000);
        assertThat(PriceCalculator.calculate(41, null, at(18, 0)).base()).isEqualTo(19_000);
    }

    @Test
    void 체중_추가요금은_이상_기준이다() {
        assertThat(PriceCalculator.calculate(30, new BigDecimal("9.99"), at(18, 0)).weight()).isEqualTo(0);
        assertThat(PriceCalculator.calculate(30, new BigDecimal("10.00"), at(18, 0)).weight()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, new BigDecimal("19.99"), at(18, 0)).weight()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, new BigDecimal("20.00"), at(18, 0)).weight()).isEqualTo(6_000);
    }

    @Test
    void 반려견이_정해지지_않으면_체중_추가는_없다() {
        assertThat(PriceCalculator.calculate(30, null, at(18, 0)).weight()).isEqualTo(0);
    }

    @Test
    void 야간은_21시_이상_또는_6시_미만이다() {
        assertThat(PriceCalculator.calculate(30, null, at(20, 59)).night()).isEqualTo(0);
        assertThat(PriceCalculator.calculate(30, null, at(21, 0)).night()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, null, at(23, 59)).night()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, null, at(0, 0)).night()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, null, at(5, 59)).night()).isEqualTo(3_000);
        assertThat(PriceCalculator.calculate(30, null, at(6, 0)).night()).isEqualTo(0);
    }

    @Test
    void 명세서_예시와_합계가_같다() {
        // 말티즈 4.5kg, 30분, 18시 → 15,000
        assertThat(PriceCalculator.calculate(30, new BigDecimal("4.5"), at(18, 0)).total()).isEqualTo(15_000);
        // 골든리트리버 28kg, 60분, 21시 30분 → 21,000 + 6,000 + 3,000
        PriceDetail d = PriceCalculator.calculate(60, new BigDecimal("28"), at(21, 30));
        assertThat(d).isEqualTo(new PriceDetail(21_000, 6_000, 3_000));
        assertThat(d.total()).isEqualTo(30_000);
    }

    @Test
    void 범위를_벗어난_입력은_거절한다() {
        assertThatThrownBy(() -> PriceCalculator.calculate(9, null, at(18, 0)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PriceCalculator.calculate(181, null, at(18, 0)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PriceCalculator.calculate(30, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
