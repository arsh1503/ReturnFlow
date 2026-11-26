CREATE DATABASE IF NOT EXISTS ReturnFlow;
USE ReturnFlow;

-- 1. Customers
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15)
);

-- 2. Products (includes stock_qty directly—no separate inventory table needed)
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10,2) NOT NULL,
    stock_qty INT NOT NULL DEFAULT 10,
    return_window_days INT NOT NULL,
    CHECK (return_window_days IN (7, 14, 30)),
    CHECK (stock_qty >= 0)
);

-- 3. Orders (delivery_date included cleanly here)
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    delivery_date DATE NOT NULL,
    order_status VARCHAR(30) NOT NULL DEFAULT 'DELIVERED',
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- 4. Order Items (needed by Member 2's ReturnValidator & FraudDetector)
CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id),
    CHECK (quantity > 0)
);

-- 5. Return Requests (includes inspection_condition—no separate inspections table needed)
CREATE TABLE return_requests (
    return_id INT PRIMARY KEY AUTO_INCREMENT,
    order_item_id INT NOT NULL,
    quantity_requested INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    request_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
    inspection_condition VARCHAR(30) DEFAULT NULL,
    rejection_reason VARCHAR(255),
    FOREIGN KEY (order_item_id) REFERENCES order_items(order_item_id),
    CHECK (quantity_requested > 0)
);

-- 6. Refunds & Replacements (combined into one simple table)
CREATE TABLE refunds (
    refund_id INT PRIMARY KEY AUTO_INCREMENT,
    return_id INT NOT NULL UNIQUE,
    resolution_type VARCHAR(30) NOT NULL,
    refund_amount DECIMAL(10,2) NOT NULL,
    deduction_amount DECIMAL(10,2) DEFAULT 0.00,
    processed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (return_id) REFERENCES return_requests(return_id),
    CHECK (refund_amount >= 0)
);

-- 7. Fraud Alerts (needed by Member 2's FraudDetector & FraudAdmin)
CREATE TABLE fraud_alerts (
    alert_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    return_id INT,
    rule_type VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    alert_date DATE NOT NULL,
    alert_status VARCHAR(30) DEFAULT 'PENDING',
    admin_decision VARCHAR(30),
    admin_remarks VARCHAR(255),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id),
    FOREIGN KEY (return_id) REFERENCES return_requests(return_id)
);