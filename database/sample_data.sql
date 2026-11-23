INSERT INTO customers
(customer_id, name, email, phone)
VALUES
(1, 'Rahul Sharma', 'rahul@gmail.com', '9876543210'),
(2, 'Aman Verma', 'aman@gmail.com', '9876543211'),
(3, 'Priya Singh', 'priya@gmail.com', '9876543212');

INSERT INTO products
(product_id, product_name, category, price, return_window_days)
VALUES
(1, 'Laptop', 'Electronics', 55000.00, 14),
(2, 'Wireless Mouse', 'Accessories', 1200.00, 7),
(3, 'Mechanical Keyboard', 'Accessories', 3500.00, 30);

INSERT INTO orders
(order_id, customer_id, order_date, order_status)
VALUES
(1, 1, '2026-11-18', 'DELIVERED'),
(2, 2, '2026-11-10', 'DELIVERED'),
(3, 3, '2026-11-01', 'DELIVERED');

INSERT INTO order_items
(order_item_id, order_id, product_id, quantity, unit_price)
VALUES
(1, 1, 1, 1, 55000.00),
(2, 1, 2, 2, 1200.00),
(3, 2, 3, 1, 3500.00),
(4, 3, 1, 1, 55000.00);

INSERT INTO inventory
(inventory_id, product_id, available_stock,
 damaged_stock, defective_stock, repair_stock)
VALUES
(1, 1, 20, 0, 0, 0),
(2, 2, 50, 0, 0, 0),
(3, 3, 30, 0, 0, 0);