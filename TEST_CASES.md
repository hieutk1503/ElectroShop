# ElectroShop Test Cases

Base URL:

```text
http://localhost:8080
```

Run app:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Seed accounts:

```text
Admin:
email: admin@electroshop.com
password: 123456

Customer:
email: customer@electroshop.com
password: 123456
```

## 1. Authentication

| TC | API | Body | Expected |
| --- | --- | --- | --- |
| AUTH-01 | `POST /api/auth/login` | `{"email":"admin@electroshop.com","password":"123456"}` | `success=true`, returns `accessToken`, role `ROLE_ADMIN` |
| AUTH-02 | `POST /api/auth/login` | `{"email":"customer@electroshop.com","password":"123456"}` | `success=true`, returns `accessToken`, role `ROLE_CUSTOMER` |
| AUTH-03 | `POST /api/auth/login` | `{"email":"customer@electroshop.com","password":"wrong"}` | HTTP `401` |
| AUTH-04 | `POST /api/auth/register` | `{"email":"newuser@test.com","password":"123456","fullName":"New User","phone":"0900111222","address":"Ha Noi"}` | New customer created, returns token |
| AUTH-05 | `POST /api/auth/refresh` | `{"refreshToken":"<refreshToken>"}` | Returns new `accessToken` |

Save tokens:

```text
Authorization: Bearer <accessToken>
```

## 2. Category

| TC | Role | API | Body | Expected |
| --- | --- | --- | --- | --- |
| CAT-01 | Public | `GET /api/categories` | none | Returns 4 seeded categories |
| CAT-02 | Public | `GET /api/categories/1` | none | Returns category `Laptop` |
| CAT-03 | Admin | `POST /api/categories` | `{"name":"Tablet","description":"May tinh bang"}` | Category created |
| CAT-04 | Customer | `POST /api/categories` | same as above | HTTP `403` |
| CAT-05 | Admin | `PUT /api/categories/3` | `{"name":"Audio","description":"Tai nghe, loa Bluetooth"}` | Category updated |
| CAT-06 | Admin | `DELETE /api/categories/4` | none | Soft delete, category hidden from public list |

## 3. Product

| TC | Role | API | Input | Expected |
| --- | --- | --- | --- | --- |
| PROD-01 | Public | `GET /api/products?page=0&size=5&sort=price,asc` | none | Paginated product list |
| PROD-02 | Public | `GET /api/products/1` | none | Product detail with `imageUrls` |
| PROD-03 | Public | `GET /api/products/search?name=iphone` | none | Returns iPhone product |
| PROD-04 | Public | `GET /api/products/search?categoryId=1&minPrice=15000000&maxPrice=25000000` | none | Returns laptop products in price range |
| PROD-05 | Admin | `POST /api/products` | `multipart/form-data` | Product created |
| PROD-06 | Customer | `POST /api/products` | `multipart/form-data` | HTTP `403` |
| PROD-07 | Admin | `PUT /api/products/1` | `multipart/form-data` | Product updated |
| PROD-08 | Admin | `DELETE /api/products/8` | none | Soft delete product |

Multipart fields for `POST /api/products`:

```text
name: iPad Air M2
description: May tinh bang Apple M2
price: 16990000
stockQuantity: 12
categoryId: 1
images: choose one or more files
```

## 4. Cart

Use customer token.

| TC | API | Body | Expected |
| --- | --- | --- | --- |
| CART-01 | `GET /api/cart` | none | Returns seeded cart with 2 items |
| CART-02 | `POST /api/cart/items` | `{"productId":5,"quantity":1}` | Adds product to cart |
| CART-03 | `PUT /api/cart/items/1` | `{"productId":1,"quantity":2}` | Updates quantity |
| CART-04 | `POST /api/cart/items` | `{"productId":5,"quantity":9999}` | HTTP `400`, quantity exceeds stock |
| CART-05 | `DELETE /api/cart/items/1` | none | Item removed |
| CART-06 | `DELETE /api/cart` | none | Cart cleared |

## 5. Order

Before `ORDER-01`, make sure cart has at least one item.

| TC | Role | API | Body | Expected |
| --- | --- | --- | --- | --- |
| ORDER-01 | Customer | `POST /api/orders` | `{"shippingAddress":"Ha Noi","phone":"0900000002","note":"Giao gio hanh chinh"}` | Order created, stock reduced, cart cleared |
| ORDER-02 | Customer | `GET /api/orders` | none | Returns customer order history |
| ORDER-03 | Customer | `GET /api/orders/1` | none | Returns own order detail |
| ORDER-04 | Admin | `GET /api/orders/admin/all?page=0&size=10` | none | Returns all orders |
| ORDER-05 | Customer | `GET /api/orders/admin/all` | none | HTTP `403` |

## 6. Order Status Flow

Use admin token.

| TC | API | Body | Expected |
| --- | --- | --- | --- |
| STATUS-01 | `PUT /api/orders/admin/1/status` | `{"status":"CONFIRMED"}` | `PENDING -> CONFIRMED` |
| STATUS-02 | `PUT /api/orders/admin/1/status` | `{"status":"SHIPPING"}` | `CONFIRMED -> SHIPPING` |
| STATUS-03 | `PUT /api/orders/admin/1/status` | `{"status":"DELIVERED"}` | `SHIPPING -> DELIVERED` |
| STATUS-04 | `PUT /api/orders/admin/1/status` | `{"status":"PENDING"}` | HTTP `400`, invalid transition |
| STATUS-05 | New pending order | `{"status":"CANCELLED"}` | Cancel allowed from `PENDING` or `CONFIRMED`, stock restored |

Valid flow:

```text
PENDING -> CONFIRMED -> SHIPPING -> DELIVERED
PENDING -> CANCELLED
CONFIRMED -> CANCELLED
```

## 7. Quick SQL Checks

```sql
USE electroshop;

SELECT id, email, role, is_active FROM users;
SELECT id, name, is_active FROM categories;
SELECT id, name, price, stock_quantity, is_active FROM products;
SELECT id, user_id, order_status, total_amount FROM orders;
```
