package com.banking.models.services.cashback;

import com.banking.models.constant.SpendingCategory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Concrete Strategy - Tính cashback cho thẻ hạng STANDARD.
 *
 * Bảng tỷ lệ:
 * - GROCERY (Siêu thị): 1.0%
 * - TRAVEL (Du lịch):    0.5%
 * - OTHER (Khác):        0.0%
 */
@Component
public class StandardCashbackStrategy implements CashbackStrategy {

    private static final BigDecimal GROCERY_RATE = new BigDecimal("1.0");
    private static final BigDecimal TRAVEL_RATE = new BigDecimal("0.5");
    private static final BigDecimal DEFAULT_RATE = BigDecimal.ZERO;

    @Override
    public BigDecimal calculateCashbackRate(SpendingCategory category) {
        return switch (category) {
            case GROCERY -> GROCERY_RATE;
            case TRAVEL -> TRAVEL_RATE;
            case OTHER -> DEFAULT_RATE;
        };
    }
}
