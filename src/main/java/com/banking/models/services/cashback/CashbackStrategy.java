package com.banking.models.services.cashback;

import com.banking.models.constant.SpendingCategory;

import java.math.BigDecimal;

/**
 * Strategy Pattern Interface - Định nghĩa chiến lược tính tỷ lệ hoàn tiền.
 * Mỗi hạng thẻ (Card Tier) sẽ có một implementation riêng.
 */
public interface CashbackStrategy {

    /**
     * Tính tỷ lệ hoàn tiền (%) dựa trên danh mục chi tiêu.
     *
     * @param category Danh mục chi tiêu
     * @return Tỷ lệ hoàn tiền dưới dạng phần trăm (VD: 1.0 = 1%, 3.0 = 3%)
     */
    BigDecimal calculateCashbackRate(SpendingCategory category);
}
