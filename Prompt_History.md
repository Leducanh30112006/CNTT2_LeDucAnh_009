# Prompt History - Lịch sử Điều hướng và Tối ưu hệ thống với AI

---

## 🔄 Vòng 1: Phân tích & Đặc tả Yêu cầu hệ thống (SRS)

**Mục tiêu:** Thiết lập bối cảnh hệ thống Core Banking, bóc tách cấu trúc thực thể và dựng bảng quyết định (Decision Table) cho logic tích điểm hoàn tiền.

**Nội dung Prompt gửi AI:**
> "Act as a Senior System Analyst in the Core Banking domain. Tôi đang phát triển một phân hệ mới có tên 'Hệ thống tích điểm hoàn tiền (Cashback/Rewards)' dựa trên một dự án Java Spring Boot 3.x và Java 17 đã có sẵn các thực thể Base (Customer, BankAccount).
>
> Hãy giúp tôi phân tích nghiệp vụ và xuất ra nội dung cho file tài liệu đặc tả `SRS.md` đáp ứng các yêu cầu sau:
> 1. Thiết kế thực thể `CreditCard` chứa hạng thẻ dưới dạng Enum (`STANDARD`, `PLATINUM`) và trạng thái thẻ (`ACTIVE`, `INACTIVE`).
> 2. Thiết kế thực thể `Transaction` chứa danh mục chi tiêu (`GROCERY`, `TRAVEL`, `OTHER`).
> 3. Thiết lập bảng quyết định (Decision Table) thể hiện trực quan ma trận tỷ lệ hoàn tiền (%) kết hợp giữa 2 hạng thẻ và 3 danh mục chi tiêu trên để làm căn cứ cho Dev lập trình.
>
> Đừng gõ code Java ngay lập tức, hãy chỉ tập trung phân tích nghiệp vụ và lập cấu trúc Markdown sạch cho file `SRS.md`."

---

## 🔄 Vòng 2: Hiện thực hóa mã nguồn & Tối ưu hóa Kiến trúc (Strategy Pattern)

**Mục tiêu:** Sinh mã nguồn các Entity, Repository và xây dựng API Payment. Ép AI sử dụng Pattern nâng cao kết hợp Spring Container để triệt tiêu chuỗi `if-else` dài khi tính toán phần trăm hoàn tiền.

**Nội dung Prompt gửi AI:**
> "Tôi đã chốt tài liệu SRS ở Vòng 1. Bây giờ, đóng vai là Senior Java Developer, hãy viết toàn bộ mã nguồn Java cho phân hệ này.
>
> Ràng buộc kiến trúc khắt khe:
> 1. Sử dụng kiểu dữ liệu `BigDecimal` cho toàn bộ các thuộc tính liên quan đến tiền tệ (`amount`, `cashbackAmount`) và điểm thưởng để đảm bảo an toàn tài chính, tuyệt đối không dùng `double`.
> 2. Áp dụng **Strategy Pattern** để xử lý tính toán tiền hoàn lại theo danh mục chi tiêu. Tuy nhiên, để tối ưu cho Spring Framework, KHÔNG dùng class Context khởi tạo `new` thủ công. Hãy thiết kế các Strategy dưới dạng Spring Beans (`@Component`) có định danh, sau đó tiêm (`@Autowired`) một `Map<String, CashbackStrategy>` vào `PaymentService` để Spring tự động định tuyến Strategy dựa theo hạng thẻ (CardTier) một cách động.
> 3. Sinh đầy đủ các file: `CreditCard`, `Transaction`, `CardTier`, `CardStatus`, `SpendingCategory`, các Spring Data JPA Repositories tương ứng, DTO Requests/Responses, và `PaymentController`."

---

## 🔄 Vòng 3: Tối ưu bảo vệ hệ thống & Xử lý ngoại lệ biên (HTTP 422 & 404)

**Mục tiêu:** Dò lỗi logic từ mã nguồn vừa sinh, cài bẫy dữ liệu biên xử lý lỗi thẻ bị khóa và danh mục không hợp lệ trả về HTTP Status Code 422 (Unprocessable Entity).

**Nội dung Prompt gửi AI:**
> "Mã nguồn ở Vòng 2 chạy tốt nhưng luồng xử lý lỗi trong Service đang ném ra các lỗi `RuntimeException` chung chung, điều này sẽ khiến Spring Boot trả về lỗi HTTP 500 sập luồng, làm rò rỉ cấu trúc hệ thống và không đúng chuẩn RESTful API.
>
> Hãy tối ưu và tái cấu trúc lại tầng xử lý ngoại lệ:
> 1. Bổ sung các câu lệnh điều kiện bảo vệ (Guard Clauses) tại `PaymentService`. Nếu danh mục chi tiêu truyền vào không hợp lệ (`OTHER` nhưng dữ liệu rác) hoặc thẻ `CreditCard` đang ở trạng thái khóa (`CardStatus.INACTIVE`), hệ thống phải lập tức chặn giao dịch và ném ra một Custom Exception để ánh xạ trả về mã trạng thái **HTTP 422 (Unprocessable Entity)** cho Frontend.
> 2. Nếu số tiền thanh toán `amount <= 0`, cũng trả về **HTTP 422**. Nếu không tìm thấy thẻ, trả về **HTTP 404 (Not Found)**.
> 3. Viết một lớp `@RestControllerAdvice` toàn cục để bắt tập trung các Custom Exceptions này và format thông điệp JSON lỗi sạch sẽ. Tích hợp `@Slf4j` ghi log chi tiết tại các chốt chặn giao dịch."

---

## 📊 Báo cáo tổng hợp các thành phần mã nguồn hệ thống sau 3 vòng Refine

Sau chuỗi prompt tinh chỉnh step-by-step, hệ thống đã sinh ra và cấu hình thành công các tệp tin cấu trúc đạt chuẩn doanh nghiệp (Production-ready):

### 1. Tài liệu kiến trúc
- `SRS.md`: Tài liệu đặc tả Use Case, luồng nghiệp vụ và Bảng quyết định Cashback.

### 2. Tầng dữ liệu thực thể (Entities & Enums)
- `CardTier.java`: Enum hạng thẻ (`STANDARD`, `PLATINUM`).
- `CardStatus.java`: Enum trạng thái hoạt động của thẻ (`ACTIVE`, `INACTIVE`).
- `SpendingCategory.java`: Enum danh mục chi tiêu hàng hóa (`GROCERY`, `TRAVEL`, `OTHER`).
- `CreditCard.java`: Thực thể quản lý thông tin thẻ tín dụng và ví điểm thưởng.
- `Transaction.java`: Thực thể lưu vết toàn bộ lịch sử thanh toán hạch toán ròng.

### 3. Tầng kết nối dữ liệu (Repositories)
- `CreditCardRepository.java`: Quản lý truy vấn thông tin thẻ theo ID.
- `TransactionRepository.java`: Lưu bản ghi lịch sử giao dịch.

### 4. Kiến trúc Strategy tối ưu (Spring-managed Strategy Pattern)
- `CashbackStrategy.java`: Core interface định nghĩa hành vi tính toán hoàn tiền.
- `StandardCashbackStrategy.java`: Chiến lược tính tiền hoàn cho hạng thẻ `STANDARD` (Hoàn 1% Grocery, 0.5% Travel).
- `PlatinumCashbackStrategy.java`: Chiến lược tính tiền hoàn cho hạng thẻ `PLATINUM` (Hoàn 3% Grocery, 5% Travel).
  *(Spring IoC tự động nạp 2 Bean này vào Map trong Service thông qua cơ chế tự động phát hiện Component, đảm bảo cấu trúc mở rộng OCP).*

### 5. Tầng điều khiển & Xử lý ngoại lệ tập trung (Web Layer & Exception Handling)
- `UnprocessableEntityException.java`: Custom exception đại diện cho lỗi mã trạng thái HTTP 422.
- `GlobalExceptionHandler.java`: Bộ điều phối lỗi tập trung sử dụng `@RestControllerAdvice` để bắt lỗi an toàn thông tin, chặn hoàn toàn lỗi sập HTTP 500 Whitelabel Page.
- `PaymentRequest.java` & `PaymentResponse.java`: Các Java Record DTOs đóng gói dữ liệu truyền tải.
- `PaymentService.java`: Lớp dịch vụ lõi hạch toán giao dịch, trừ tiền và cộng điểm.
- `PaymentController.java`: API Endpoint đón nhận request tại `/api/v1/payments/checkout`.
