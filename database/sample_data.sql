-- ================= SAMPLE DATA =================

-- =========================================
-- 1. CUSTOMERS
-- =========================================

INSERT INTO customers (customer_id, name, email, phone) VALUES
(1, 'Aarav Sharma', 'aarav@gmail.com', '9876500001'),
(2, 'Priya Verma', 'priya@gmail.com', '9876500002'),
(3, 'Rahul Mehta', 'rahul@gmail.com', '9876500003'),
(4, 'Karan Malhotra', 'karan@gmail.com', '9876500004'),
(5, 'Ananya Singh', 'ananya@gmail.com', '9876500005'),
(6, 'Rohan Kapoor', 'rohan@gmail.com', '9876500006');


-- =========================================
-- 2. PRODUCTS
-- =========================================

INSERT INTO products
(product_id, product_name, category, price, stock_qty, return_window_days)
VALUES
(1, 'Dell Laptop', 'Electronics', 75000.00, 8, 14),
(2, 'Samsung Smartphone', 'Electronics', 45000.00, 12, 7),
(3, 'Mechanical Keyboard', 'Accessories', 5000.00, 20, 30),
(4, 'Wireless Mouse', 'Accessories', 1500.00, 30, 7),
(5, 'LG Monitor', 'Electronics', 18000.00, 10, 14),
(6, 'Professional Camera', 'Electronics', 65000.00, 5, 14),
(7, 'Android Tablet', 'Electronics', 22000.00, 9, 30),
(8, 'Bluetooth Headphones', 'Accessories', 3500.00, 25, 7);


-- =========================================
-- 3. ORDERS
-- =========================================

INSERT INTO orders
(order_id, customer_id, order_date, delivery_date, order_status)
VALUES

-- Customer 1: Normal recent orders
(1, 1, DATE_SUB(CURDATE(), INTERVAL 8 DAY),
        DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'DELIVERED'),

(2, 1, DATE_SUB(CURDATE(), INTERVAL 10 DAY),
        DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'DELIVERED'),

-- Customer 2: Expired return window
(3, 2, DATE_SUB(CURDATE(), INTERVAL 30 DAY),
        DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'DELIVERED'),

-- Customer 3: Normal return
(4, 3, DATE_SUB(CURDATE(), INTERVAL 15 DAY),
        DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'DELIVERED'),

-- Customer 4: Fraud testing orders
(5, 4, DATE_SUB(CURDATE(), INTERVAL 8 DAY),
        DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'DELIVERED'),

(6, 4, DATE_SUB(CURDATE(), INTERVAL 7 DAY),
        DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'DELIVERED'),

(7, 4, DATE_SUB(CURDATE(), INTERVAL 6 DAY),
        DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'DELIVERED'),

(8, 4, DATE_SUB(CURDATE(), INTERVAL 3 DAY),
        DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'DELIVERED'),

-- Customer 5: Another normal order
(9, 5, DATE_SUB(CURDATE(), INTERVAL 8 DAY),
        DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'DELIVERED'),

-- Customer 6: Order still within 14-day window
(10, 6, DATE_SUB(CURDATE(), INTERVAL 12 DAY),
         DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'DELIVERED');


-- =========================================
-- 4. ORDER ITEMS
-- =========================================

INSERT INTO order_items
(order_item_id, order_id, product_id, quantity, unit_price)
VALUES

(1, 1, 1, 1, 75000.00),
(2, 2, 3, 2, 5000.00),

-- Customer 2: Mouse delivered 20 days ago.
(3, 3, 4, 1, 1500.00),

(4, 4, 5, 1, 18000.00),

-- Customer 4: Three previous high-value returns.
(5, 5, 6, 1, 65000.00),
(6, 6, 1, 1, 75000.00),
(7, 7, 5, 1, 18000.00),

-- Customer 4: New item for the fourth return test.
(8, 8, 7, 1, 22000.00),

(9, 9, 8, 2, 3500.00),

(10, 10, 2, 1, 45000.00);


-- =========================================
-- 5. RETURN REQUESTS
-- =========================================

INSERT INTO return_requests
(return_id, order_item_id, quantity_requested, reason,
 request_date, status, inspection_condition, rejection_reason)
VALUES

-- Customer 4: Previous return history.
-- Two damaged claims and one other claim.
(1, 5, 1, 'Product damaged during delivery',
 DATE_SUB(CURDATE(), INTERVAL 5 DAY),
 'REJECTED', NULL, 'Fraud confirmed'),

(2, 6, 1, 'Damaged product received',
 DATE_SUB(CURDATE(), INTERVAL 4 DAY),
 'REJECTED', NULL, 'Fraud confirmed'),

(3, 7, 1, 'Changed my mind',
 DATE_SUB(CURDATE(), INTERVAL 3 DAY),
 'REJECTED', NULL, 'Fraud confirmed'),

-- Normal pending requests for inspection testing.
(4, 1, 1, 'Laptop has a display issue',
 DATE_SUB(CURDATE(), INTERVAL 2 DAY),
 'PENDING', NULL, NULL),

(5, 4, 1, 'Monitor has a screen problem',
 DATE_SUB(CURDATE(), INTERVAL 1 DAY),
 'PENDING', NULL, NULL);
 
INSERT INTO return_requests
(return_id, order_item_id, quantity_requested, reason,
 request_date, status, inspection_condition, rejection_reason)
VALUES
(101, 2, 1, 'Keyboard received in good condition',
 CURDATE(), 'APPROVED', NULL, NULL),

(102, 4, 1, 'Monitor screen is damaged',
 CURDATE(), 'APPROVED', NULL, NULL),

(103, 9, 1, 'Wrong headphones delivered',
 CURDATE(), 'APPROVED', NULL, NULL);