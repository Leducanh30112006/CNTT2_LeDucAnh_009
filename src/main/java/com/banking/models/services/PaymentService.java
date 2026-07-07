package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.SpendingCategory;
import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Transaction;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import com.banking.models.services.cashback.CashbackCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CreditCardRepository creditCardRepository;
    private final TransactionRepository transactionRepository;
    private final CashbackCalculator cashbackCalculator;

    /**
     * Xử lý giao dịch thanh toán bằng thẻ tín dụng.
     * 1. Validate category
     * 2. Tìm thẻ theo cardId
     * 3. Kiểm tra trạng thái thẻ
     * 4. Tính cashback bằng Strategy Pattern
     * 5. Cập nhật balance và rewardPoints
     * 6. Lưu Transaction
     */
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {

        // 1. Validate và parse category - trả 422 nếu không hợp lệ
        SpendingCategory category = parseCategory(request.getCategory());

        // 2. Validate amount > 0
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(422, "Payment amount must be greater than zero");
        }

        // 3. Tìm thẻ tín dụng theo ID - trả 404 nếu không tìm thấy
        CreditCard creditCard = creditCardRepository.findById(request.getCardId())
                .orElseThrow(() -> new BusinessException(404,
                        "Credit card not found with id: " + request.getCardId()));

        // 4. Kiểm tra trạng thái thẻ - trả 422 nếu thẻ bị khóa (INACTIVE)
        if (creditCard.getStatus() == CardStatus.INACTIVE) {
            throw new BusinessException(422,
                    "Card is inactive. Transaction cannot be processed.");
        }

        // 5. Tính cashback sử dụng Strategy Pattern
        BigDecimal cashbackRate = cashbackCalculator.getCashbackRate(
                creditCard.getCardTier(), category);
        BigDecimal cashbackAmount = cashbackCalculator.calculateCashbackAmount(
                request.getAmount(), cashbackRate);

        // 6. Trừ tiền khỏi balance (tăng số dư đã sử dụng)
        creditCard.setBalance(creditCard.getBalance().add(request.getAmount()));

        // 7. Cộng cashback vào ví điểm thưởng
        creditCard.setRewardPoints(creditCard.getRewardPoints().add(cashbackAmount));
        creditCardRepository.save(creditCard);

        // 8. Tạo và lưu Transaction
        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .category(category)
                .cashbackRate(cashbackRate)
                .cashbackAmount(cashbackAmount)
                .creditCard(creditCard)
                .build();
        transaction = transactionRepository.save(transaction);

        // 9. Trả về response
        return PaymentResponse.builder()
                .transactionId(transaction.getId())
                .cardId(creditCard.getId())
                .cardTier(creditCard.getCardTier())
                .amount(request.getAmount())
                .category(category)
                .cashbackRate(cashbackRate)
                .cashbackAmount(cashbackAmount)
                .totalDeducted(request.getAmount())
                .newRewardPoints(creditCard.getRewardPoints())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }

    /**
     * Parse category string thành SpendingCategory enum.
     * Trả về HTTP 422 nếu category không hợp lệ.
     */
    private SpendingCategory parseCategory(String categoryStr) {
        try {
            return SpendingCategory.valueOf(categoryStr.toUpperCase().trim());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BusinessException(422,
                    "Invalid spending category: " + categoryStr);
        }
    }
}
