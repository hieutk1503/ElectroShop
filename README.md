# ElectroShop

ElectroShop is a simple e-commerce REST API for an electronics store, built with Spring Boot 3, Spring Data JPA, MySQL, JWT authentication, Lombok, MapStruct, and Swagger UI.

## Requirements

- Java 17
- MySQL 8
- PowerShell or terminal

Maven does not need to be installed globally because this project includes Maven Wrapper.

## Database Configuration

Default database settings are in:

```text
src/main/resources/application.yml
```

Current config:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/electroshop?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true
    username: root
    password: 89hieutk
```

If your MySQL password is different, update `application.yml`.

## Create Database And Tables

Run this from the project root:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p89hieutk --default-character-set=utf8mb4 electroshop -e "source database/schema.sql;"
```

If `mysql.exe` is already in PATH, you can use:

```powershell
mysql -uroot -p89hieutk --default-character-set=utf8mb4 electroshop -e "source database/schema.sql;"
```

## Insert Sample Data

Run:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -uroot -p89hieutk --default-character-set=utf8mb4 electroshop -e "source database/seed.sql;"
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

## Build Project

```powershell
.\mvnw.cmd clean compile
```

## Run Project

```powershell
.\mvnw.cmd spring-boot:run
```

The API will run at:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

## API Groups

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `GET /api/categories`
- `POST /api/categories` - admin
- `GET /api/products`
- `POST /api/products` - admin, multipart upload
- `GET /api/cart` - customer
- `POST /api/cart/items` - customer
- `POST /api/orders` - customer
- `GET /api/orders/admin/all` - admin
- `PUT /api/orders/admin/{id}/status` - admin

## JWT Usage

Login first:

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@electroshop.com",
  "password": "123456"
}
```

Copy `accessToken`, then authorize requests with:

```text
Authorization: Bearer <accessToken>
```

## Upload Images

Product create/update APIs use `multipart/form-data`.

Example fields:

```text
name: iPad Air M2
description: May tinh bang Apple M2
price: 16990000
stockQuantity: 12
categoryId: 1
images: one or more image files
```

Uploaded images are saved to:

```text
uploads/
```

and served through:

```text
http://localhost:8080/uploads/<file-name>
```

## Test Cases

Detailed manual test cases are available in:

```text
TEST_CASES.md
```

## Notes

- Soft delete is implemented with `isActive`.
- Audit fields are `createdAt` and `updatedAt`.
- Order status flow:

```text
PENDING -> CONFIRMED -> SHIPPING -> DELIVERED
PENDING -> CANCELLED
CONFIRMED -> CANCELLED
```

- If `mvnw clean compile` cannot delete `target`, stop the running Spring Boot app first, then run the command again.
