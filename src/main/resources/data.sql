-- =====================================================
-- DỮ LIỆU MẪU CHO TEST POSTMAN
-- Spring Boot sẽ tự động chạy file này khi khởi động
-- =====================================================

-- 1. Tạo Customer mẫu (password = BCrypt encode của "123456")
INSERT IGNORE INTO customers (id, full_name, email, password, phone_number, identity_number, date_of_birth, address, status, role)
VALUES (1, 'Nguyen Van A', 'nguyenvana@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '0901234567', '012345678901', '2000-01-15', '123 Le Loi, Quan 1, TP.HCM', 'ACTIVE', 'CUSTOMER');

-- 2. Tạo Credit Card STANDARD (ACTIVE) - cardId = 1
INSERT IGNORE INTO credit_cards (id, card_number, card_tier, status, reward_points, credit_limit, balance, customer_id, created_at)
VALUES (1, '4111111111111111', 'STANDARD', 'ACTIVE', 0, 50000000, 0, 1, NOW());

-- 3. Tạo Credit Card PLATINUM (ACTIVE) - cardId = 2
INSERT IGNORE INTO credit_cards (id, card_number, card_tier, status, reward_points, credit_limit, balance, customer_id, created_at)
VALUES (2, '5500000000000004', 'PLATINUM', 'ACTIVE', 0, 200000000, 0, 1, NOW());

-- 4. Tạo Credit Card INACTIVE (để test lỗi 422) - cardId = 3
INSERT IGNORE INTO credit_cards (id, card_number, card_tier, status, reward_points, credit_limit, balance, customer_id, created_at)
VALUES (3, '4000000000000002', 'STANDARD', 'INACTIVE', 0, 30000000, 0, 1, NOW());
