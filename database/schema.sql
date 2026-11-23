CREATE DATABASE IF NOT EXISTS ReturnFlow;

USE ReturnFlow;

-- 1. CUSTOMERS TABLE
CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15)
);


-- 2. PRODUCTS TABLE
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    price DECIMAL(10,2) NOT NULL,
    return_window_days INT NOT NULL,
    CHECK (return_window_days IN (7, 14, 30))
);


-- 3. ORDERS TABLE
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    delivery_date DATE NOT NULL,
    order_status VARCHAR(30) NOT NULL,

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);


-- 4. ORDER ITEMS TABLE
CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (order_id)
        REFERENCES orders(order_id),

    FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    CHECK (quantity > 0)
);


-- 5. RETURN REQUESTS TABLE
CREATE TABLE return_requests (
    return_id INT PRIMARY KEY AUTO_INCREMENT,
    order_item_id INT NOT NULL,
    quantity_requested INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    request_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
    rejection_reason VARCHAR(255),

    FOREIGN KEY (order_item_id)
        REFERENCES order_items(order_item_id),

    CHECK (quantity_requested > 0)
);


-- 6. INSPECTIONS TABLE
CREATE TABLE inspections (
    inspection_id INT PRIMARY KEY AUTO_INCREMENT,
    return_id INT NOT NULL UNIQUE,
    product_condition VARCHAR(30) NOT NULL,
    remarks VARCHAR(255),
    inspection_date DATE,
    inspection_result VARCHAR(30),

    FOREIGN KEY (return_id)
        REFERENCES return_requests(return_id),

    CHECK (product_condition IN
        ('NEW', 'OPENED', 'DAMAGED', 'DEFECTIVE'))
);


-- 7. REFUNDS TABLE
CREATE TABLE refunds (
    refund_id INT PRIMARY KEY AUTO_INCREMENT,
    return_id INT NOT NULL UNIQUE,
    refund_amount DECIMAL(10,2) NOT NULL,
    refund_status VARCHAR(30) DEFAULT 'PENDING',
    refund_date DATE,

    FOREIGN KEY (return_id)
        REFERENCES return_requests(return_id),

    CHECK (refund_amount >= 0)
);


-- 8. REPLACEMENTS TABLE
CREATE TABLE replacements (
    replacement_id INT PRIMARY KEY AUTO_INCREMENT,
    return_id INT NOT NULL UNIQUE,
    replacement_product_id INT NOT NULL,
    replacement_status VARCHAR(30) DEFAULT 'PENDING',
    replacement_date DATE,

    FOREIGN KEY (return_id)
        REFERENCES return_requests(return_id),

    FOREIGN KEY (replacement_product_id)
        REFERENCES products(product_id)
);


-- 9. INVENTORY TABLE
CREATE TABLE inventory (
    inventory_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL UNIQUE,
    available_stock INT DEFAULT 0,
    damaged_stock INT DEFAULT 0,
    defective_stock INT DEFAULT 0,
    repair_stock INT DEFAULT 0,

    FOREIGN KEY (product_id)
        REFERENCES products(product_id),

    CHECK (available_stock >= 0),
    CHECK (damaged_stock >= 0),
    CHECK (defective_stock >= 0),
    CHECK (repair_stock >= 0)
);


-- 10. FRAUD ALERTS TABLE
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

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    FOREIGN KEY (return_id)
        REFERENCES return_requests(return_id)
);


-- VERIFY TABLE CREATION
SHOW TABLES;
