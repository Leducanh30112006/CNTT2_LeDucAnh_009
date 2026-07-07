package com.banking.models.services.cashback;

import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Context class cho Strategy Pattern.
 * Chọn CashbackStrategy phù hợp dựa trên CardTier và tính toán cashback.
 */
@Component
@RequiredArgsConstructor
public class CashbackCalculator {

    private final StandardCashbackStrategy standardStrategy;
    private final PlatinumCashbackStrategy platinumStrategy;

    /**
     * Chọn strategy phù hợp dựa trên hạng thẻ.
     */
    private CashbackStrategy getStrategy(CardTier cardTier) {
        return switch (cardTier) {
            case STANDARD -> standardStrategy;
            case PLATINUM -> platinumStrategy;
        };
    }

    /**
     * Lấy tỷ lệ cashback (%) dựa trên hạng thẻ và danh mục chi tiêu.
     */
    public BigDecimal getCashbackRate(CardTier cardTier, SpendingCategory category) {
        CashbackStrategy strategy = getStrategy(cardTier);
        return strategy.calculateCashbackRate(category);
    }

    /**
     * Tính số tiền cashback = amount * rate / 100.
     */
    public BigDecimal calculateCashbackAmount(BigDecimal amount, BigDecimal cashbackRate) {
        return amount.multiply(cashbackRate)
                .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
    }
}
