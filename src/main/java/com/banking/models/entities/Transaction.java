package com.banking.models.entities;

import com.banking.models.constant.SpendingCategory;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Số tiền giao dịch
    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    // Danh mục chi tiêu
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private SpendingCategory category;

    // Số tiền hoàn lại
    @Column(name = "cashback_amount", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal cashbackAmount = BigDecimal.ZERO;

    // Tỷ lệ hoàn tiền áp dụng (%)
    @Column(name = "cashback_rate", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal cashbackRate = BigDecimal.ZERO;

    // Quan hệ Nhiều-1 với CreditCard
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_card_id", nullable = false)
    private CreditCard creditCard;

    @Column(name = "transaction_date", updatable = false)
    private LocalDateTime transactionDate;

    @PrePersist
    protected void onCreate() {
        this.transactionDate = LocalDateTime.now();
    }
}
