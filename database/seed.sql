USE electroshop;

SET @password_123456 = '$2a$10$X2eSyf12CMus9sBXT6rVTus448v0KhRNstcrTqXs.3YkewkHAsNYu';

INSERT IGNORE INTO users (id, email, password, full_name, phone, address, role, is_active, created_at, updated_at)
VALUES
    (1, 'admin@electroshop.com', @password_123456, 'ElectroShop Admin', '0900000001', 'Ha Noi', 'ROLE_ADMIN', TRUE, NOW(), NOW()),
    (2, 'customer@electroshop.com', @password_123456, 'Nguyen Van Khach', '0900000002', 'So 1 Dai Co Viet, Hai Ba Trung, Ha Noi', 'ROLE_CUSTOMER', TRUE, NOW(), NOW());

INSERT IGNORE INTO categories (id, name, description, is_active, created_at, updated_at)
VALUES
    (1, 'Laptop', 'May tinh xach tay cho hoc tap, van phong va gaming', TRUE, NOW(), NOW()),
    (2, 'Smartphone', 'Dien thoai thong minh Android va iOS', TRUE, NOW(), NOW()),
    (3, 'Audio', 'Tai nghe, loa va thiet bi am thanh', TRUE, NOW(), NOW()),
    (4, 'Accessories', 'Phu kien cong nghe va linh kien bo tro', TRUE, NOW(), NOW());

INSERT IGNORE INTO products (id, name, description, price, stock_quantity, category_id, is_active, created_at, updated_at)
VALUES
    (1, 'Dell Inspiron 15 3530', 'Laptop 15.6 inch, Intel Core i5, RAM 16GB, SSD 512GB', 15990000.00, 18, 1, TRUE, NOW(), NOW()),
    (2, 'MacBook Air M2 13 inch', 'Apple M2, RAM 8GB, SSD 256GB, man hinh Retina', 24990000.00, 10, 1, TRUE, NOW(), NOW()),
    (3, 'Lenovo LOQ 15IRH8', 'Laptop gaming Intel Core i5, RTX 3050, RAM 16GB', 21490000.00, 7, 1, TRUE, NOW(), NOW()),
    (4, 'iPhone 15 128GB', 'Dien thoai Apple iPhone 15, camera 48MP, USB-C', 19990000.00, 22, 2, TRUE, NOW(), NOW()),
    (5, 'Samsung Galaxy S24', 'Dien thoai Samsung Galaxy S24, man hinh AMOLED 120Hz', 18990000.00, 16, 2, TRUE, NOW(), NOW()),
    (6, 'Sony WH-1000XM5', 'Tai nghe chong on chu dong, pin toi 30 gio', 7990000.00, 14, 3, TRUE, NOW(), NOW()),
    (7, 'JBL Flip 6', 'Loa Bluetooth chong nuoc IP67, am thanh manh me', 2390000.00, 25, 3, TRUE, NOW(), NOW()),
    (8, 'Logitech MX Master 3S', 'Chuot khong day cao cap, cam bien 8000 DPI', 2290000.00, 30, 4, TRUE, NOW(), NOW());

INSERT IGNORE INTO product_images (id, product_id, image_url)
VALUES
    (1, 1, '/uploads/sample-dell-inspiron.png'),
    (2, 2, '/uploads/sample-macbook-air.png'),
    (3, 3, '/uploads/sample-lenovo-loq.png'),
    (4, 4, '/uploads/sample-iphone-15.png'),
    (5, 5, '/uploads/sample-galaxy-s24.png'),
    (6, 6, '/uploads/sample-sony-headphone.png'),
    (7, 7, '/uploads/sample-jbl-flip.png'),
    (8, 8, '/uploads/sample-logitech-mouse.png');

INSERT IGNORE INTO carts (id, user_id, created_at, updated_at)
VALUES
    (1, 1, NOW(), NOW()),
    (2, 2, NOW(), NOW());

INSERT IGNORE INTO cart_items (id, cart_id, product_id, quantity)
VALUES
    (1, 2, 1, 1),
    (2, 2, 8, 2);

INSERT IGNORE INTO orders (id, user_id, order_status, total_amount, shipping_address, phone, note, created_at, updated_at)
VALUES
    (1, 2, 'PENDING', 22380000.00, 'So 1 Dai Co Viet, Hai Ba Trung, Ha Noi', '0900000002', 'Don hang mau de test', NOW(), NOW());

INSERT IGNORE INTO order_items (id, order_id, product_id, quantity, price, product_name)
VALUES
    (1, 1, 7, 1, 2390000.00, 'JBL Flip 6'),
    (2, 1, 4, 1, 19990000.00, 'iPhone 15 128GB');
