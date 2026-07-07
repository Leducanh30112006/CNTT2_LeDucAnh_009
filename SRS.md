# SRS - Đặc tả Yêu cầu Phần mềm
## Hệ thống Tích điểm Hoàn tiền (Cashback/Rewards) cho Thẻ Tín dụng

---

## 1. Tổng quan

Hệ thống Core Banking cần bổ sung tính năng **Tích điểm hoàn tiền (Cashback)** cho thẻ tín dụng. Khi khách hàng thực hiện thanh toán (Payment) bằng thẻ tín dụng, hệ thống sẽ tự động tính toán số tiền hoàn lại dựa trên **Hạng thẻ (Card Tier)** và **Danh mục chi tiêu (Spending Category)**.

---

## 2. Các Entity mới

### 2.1. CreditCard Entity

| Trường | Kiểu dữ liệu | Mô tả |
|--------|---------------|--------|
| id | Long (Auto) | Khóa chính |
| cardNumber | String | Số thẻ tín dụng (unique) |
| cardTier | Enum (STANDARD, PLATINUM) | Hạng thẻ |
| status | Enum (ACTIVE, INACTIVE) | Trạng thái thẻ |
| rewardPoints | BigDecimal | Ví điểm thưởng tích lũy |
| creditLimit | BigDecimal | Hạn mức tín dụng |
| balance | BigDecimal | Số dư hiện tại |
| customer | Customer (ManyToOne) | Khách hàng sở hữu thẻ |
| createdAt | LocalDateTime | Ngày tạo |

### 2.2. Transaction Entity

| Trường | Kiểu dữ liệu | Mô tả |
|--------|---------------|--------|
| id | Long (Auto) | Khóa chính |
| amount | BigDecimal | Số tiền giao dịch |
| category | Enum (GROCERY, TRAVEL, OTHER) | Danh mục chi tiêu |
| cashbackAmount | BigDecimal | Số tiền hoàn lại |
| cashbackRate | BigDecimal | Tỷ lệ hoàn tiền áp dụng |
| creditCard | CreditCard (ManyToOne) | Thẻ thực hiện giao dịch |
| transactionDate | LocalDateTime | Thời gian giao dịch |

---

## 3. Bảng Quyết định (Decision Table) - Logic tính % Cashback

| # | Hạng thẻ (Card Tier) | Danh mục chi tiêu (Category) | Tỷ lệ hoàn tiền (%) | Ví dụ: Giao dịch 1,000,000 VND |
|---|----------------------|------------------------------|----------------------|--------------------------------|
| 1 | **STANDARD** | **GROCERY** (Siêu thị) | **1.0%** | Hoàn 10,000 VND |
| 2 | **STANDARD** | **TRAVEL** (Du lịch) | **0.5%** | Hoàn 5,000 VND |
| 3 | **STANDARD** | **OTHER** (Khác) | **0.0%** | Không hoàn tiền |
| 4 | **PLATINUM** | **GROCERY** (Siêu thị) | **3.0%** | Hoàn 30,000 VND |
| 5 | **PLATINUM** | **TRAVEL** (Du lịch) | **5.0%** | Hoàn 50,000 VND |
| 6 | **PLATINUM** | **OTHER** (Khác) | **0.0%** | Không hoàn tiền |

---

## 4. API Payment

### 4.1. Endpoint

```
POST /api/v1/payments
```

### 4.2. Request Body

```json
{
  "cardId": 1,
  "amount": 1000000,
  "category": "GROCERY"
}
```

### 4.3. Response thành công (HTTP 200)

```json
{
  "data": {
    "transactionId": 1,
    "cardId": 1,
    "cardTier": "PLATINUM",
    "amount": 1000000,
    "category": "GROCERY",
    "cashbackRate": 3.0,
    "cashbackAmount": 30000,
    "totalDeducted": 1000000,
    "newRewardPoints": 30000,
    "transactionDate": "2026-07-07T12:00:00"
  },
  "message": "Payment processed successfully",
  "code": 200
}
```

### 4.4. Response lỗi - Thẻ bị khóa (HTTP 422)

```json
{
  "data": null,
  "message": "Card is inactive. Transaction cannot be processed.",
  "code": 422
}
```

### 4.5. Response lỗi - Danh mục không hợp lệ (HTTP 422)

```json
{
  "data": null,
  "message": "Invalid spending category: INVALID_CATEGORY",
  "code": 422
}
```

---

## 5. Xử lý ngoại lệ

| Điều kiện | HTTP Status | Thông báo |
|-----------|-------------|-----------|
| Thẻ không tồn tại | 404 | Credit card not found with id: {id} |
| Thẻ bị khóa (INACTIVE) | 422 | Card is inactive. Transaction cannot be processed. |
| Danh mục không hợp lệ | 422 | Invalid spending category: {category} |
| Số tiền <= 0 | 422 | Payment amount must be greater than zero |

---

## 6. Design Pattern: Strategy Pattern

Áp dụng **Strategy Pattern** để tính cashback, giúp code clean và dễ mở rộng:

- **Interface**: `CashbackStrategy` - định nghĩa phương thức `calculateCashbackRate(SpendingCategory)`
- **Concrete Strategies**:
  - `StandardCashbackStrategy` - logic cho thẻ STANDARD
  - `PlatinumCashbackStrategy` - logic cho thẻ PLATINUM
- **Context**: `CashbackCalculator` - chọn strategy phù hợp dựa trên `CardTier`

### Lợi ích:
- **Open/Closed Principle**: Thêm hạng thẻ mới không cần sửa code cũ
- **Clean Code**: Tránh tổ hợp if/else dài
- **Testable**: Dễ dàng unit test từng strategy riêng biệt

---

## 7. Luồng xử lý nghiệp vụ (Business Flow)

```
Client gửi POST /api/v1/payments
       │
       ▼
PaymentController nhận request
       │
       ▼
Validate category hợp lệ ──── Không hợp lệ ──▶ HTTP 422
       │
       ▼ (Hợp lệ)
Tìm CreditCard theo cardId ──── Không tìm thấy ──▶ HTTP 404
       │
       ▼ (Tìm thấy)
Kiểm tra status thẻ ──── INACTIVE ──▶ HTTP 422
       │
       ▼ (ACTIVE)
Chọn CashbackStrategy theo CardTier
       │
       ▼
Tính cashbackRate & cashbackAmount
       │
       ▼
Trừ tiền khỏi balance thẻ
       │
       ▼
Cộng cashbackAmount vào rewardPoints
       │
       ▼
Lưu Transaction
       │
       ▼
Trả về PaymentResponse (HTTP 200)
```
