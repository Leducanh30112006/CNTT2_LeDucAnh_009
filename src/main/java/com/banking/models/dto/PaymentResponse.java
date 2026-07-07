package com.banking.models.dto;

import com.banking.models.constant.CardTier;
import com.banking.models.constant.SpendingCategory;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PaymentResponse {

    private Long transactionId;
    private Long cardId;
    private CardTier cardTier;
    private BigDecimal amount;
    private SpendingCategory category;
    private BigDecimal cashbackRate;
    private BigDecimal cashbackAmount;
    private BigDecimal totalDeducted;
    private BigDecimal newRewardPoints;
    private LocalDateTime transactionDate;
}
