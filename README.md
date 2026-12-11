# Mini E-Commerce Backend — Postman API Demo

## 1. Project Overview

A modular monolith built using:

- Java 21
- Spring Boot
- Spring Security
- JWT Authentication (Nimbus JOSE + JWT)
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven

### Modules

| Module | Responsibilities |
|---|---|
| Auth | Login and JWT generation |
| User | Registration, profiles, roles and account management |
| Product | Product management, stock and dynamic pricing |
| Order | Order creation, cancellation and stock coordination |

The application uses a shared PostgreSQL database, with module boundaries enforced through interfaces and facades.

---

## 2. Postman Environment Setup

Create a Postman environment named `Mini E-Commerce`.

Add these variables:

| Variable | Initial value |
|---|---|
| `baseUrl` | `http://localhost:8080` |
| `customerToken` | Empty |
| `adminToken` | Empty |
| `userId` | Empty |
| `productId` | Empty |
| `orderId` | Empty |

env: DB URL, DB Username, DB Password, JWT Secret

For authenticated requests, use:

**Authorization → Bearer Token**

Enter `{{customerToken}}` or `{{adminToken}}`, depending on the request.

---

## 3. Authentication

### 3.1 Register a customer

**POST** `{{baseUrl}}/users/register`

Body → raw → JSON:

```json
{
    "firstName": "Kabir",
    "lastName": "Sharma",
    "email": "kabir@example.com",
    "password": "Password123",
    "phoneNumber": "9876543210"
}
```

Expected: `201 Created`

Save the returned user ID as `userId`.

### 3.2 Customer login

**POST** `{{baseUrl}}/auth/login`

```json
{
    "email": "kabir@example.com",
    "password": "Password123"
}
```

Expected: `200 OK`

Response:

```json
{
    "accessToken": "JWT_TOKEN",
    "tokenType": "Bearer",
    "expiresIn": 900
}
```

Copy `accessToken` into `customerToken`.

### 3.3 Admin login

Use an existing admin account.

**POST** `{{baseUrl}}/auth/login`

Copy the returned `accessToken` into `adminToken`.

---

## 4. User Module

### 4.1 Get current user

**GET** `{{baseUrl}}/users/me`

Authorization: Customer Bearer Token.

Expected: `200 OK`

### 4.2 Get user by ID

**GET** `{{baseUrl}}/users/{{userId}}`

Expected: `200 OK` for the account owner or an admin.

### 4.3 Update user details

**PUT** `{{baseUrl}}/users/{{userId}}`

```json
{
    "firstName": "Kabir",
    "lastName": "Sharma",
    "phoneNumber": "9999999999"
}
```

Expected: `200 OK`

### 4.4 Change password

**PUT** `{{baseUrl}}/users/{{userId}}/password`

```json
{
    "currentPassword": "Password123",
    "newPassword": "NewPassword123"
}
```

Expected: `200 OK`

### 4.5 Get all users (Admin)

**GET** `{{baseUrl}}/admin/users`

Authorization: Admin Bearer Token.

Supports pagination through Spring Data parameters:

`{{baseUrl}}/admin/users?page=0&size=10`

Expected: `200 OK`

### 4.6 Promote a user (Admin)

**PUT** `{{baseUrl}}/admin/users/{{userId}}/promote`

Expected: `200 OK`

---

## 5. Product Module

### 5.1 Get all products

**GET** `{{baseUrl}}/products`

Public endpoint.

Expected: `200 OK`

### 5.2 Get product by ID

**GET** `{{baseUrl}}/products/{{productId}}`

### 5.3 Search products

**GET** `{{baseUrl}}/products/search?name=mouse`

### 5.4 Filter by category

**GET** `{{baseUrl}}/products/category/Electronics`

### 5.5 Create product (Admin)

**POST** `{{baseUrl}}/products`

Authorization: Admin Bearer Token.

```json
{
    "name": "Wireless Mouse",
    "description": "Ergonomic wireless mouse",
    "basePrice": 799.00,
    "stockQuantity": 50,
    "category": "Electronics"
}
```

Expected: `201 Created`

Save the returned product ID as `productId`.

### 5.6 Update product (Admin)

**PUT** `{{baseUrl}}/products/{{productId}}`

```json
{
    "name": "Wireless Mouse Pro",
    "description": "Updated ergonomic wireless mouse",
    "basePrice": 899.00,
    "category": "Electronics"
}
```

### 5.7 Add stock (Admin)

**PATCH** `{{baseUrl}}/products/{{productId}}/stock/add`

```json
{
    "quantity": 20
}
```

### 5.8 Remove stock (Admin)

**PATCH** `{{baseUrl}}/products/{{productId}}/stock/remove`

```json
{
    "quantity": 5
}
```

### 5.9 Delist product (Admin)

**PATCH** `{{baseUrl}}/products/{{productId}}/delist`

### 5.10 Relist product (Admin)

**PATCH** `{{baseUrl}}/products/{{productId}}/relist`

---

## 6. Dynamic Pricing Rules

Product pricing is determined by available stock.

| Available stock | Selling price |
|---|---|
| More than 20 | Base price |
| 1–20 | Base price × 1.20 |
| 0 | Product unavailable |

Additional rules:

- Delisted products cannot be ordered.
- Out-of-stock products cannot be ordered.
- Replenishing an out-of-stock product makes it active again.
- Delisted products require explicit relisting.

### Demo scenario

1. Create a product with base price ₹1,000 and stock 50.
2. Fetch the product. Selling price should be ₹1,000.
3. Reduce stock to 20.
4. Fetch again. Selling price should be ₹1,200.
5. Reduce stock to 0.
6. Fetch again. Product should be out of stock and unavailable for ordering.

---

## 7. Order Module

### 7.1 Create an order

**POST** `{{baseUrl}}/orders`

Authorization: Customer Bearer Token.

```json
{
    "items": [
        {
            "productId": "{{productId}}",
            "quantity": 2
        }
    ]
}
```

Expected: `201 Created`

Save the returned order ID as `orderId`.

### 7.2 Get all customer orders

**GET** `{{baseUrl}}/orders`

Authorization: Customer Bearer Token.

### 7.3 Get order by ID

**GET** `{{baseUrl}}/orders/{{orderId}}`

Authorization: Customer Bearer Token.

### 7.4 Cancel order

**PATCH** `{{baseUrl}}/orders/{{orderId}}/cancel`

Authorization: Customer Bearer Token.

Expected: `200 OK`

The reserved stock should be released back to the product.

---

## 8. Important Business Logic Demonstrations

### Transaction rollback

1. Add two products to an order.
2. Ensure the first product has sufficient stock.
3. Ensure the second product has insufficient stock.
4. Submit the order.
5. Verify that the order is not created.
6. Verify that the first product's stock was not deducted.

This demonstrates transactional coordination between the Order and Product modules.

### Order price snapshot

1. Create an order.
2. Record its item unit price.
3. Change the product's base price.
4. Fetch the existing order again.
5. Verify that its item unit price remains unchanged.

This demonstrates that order items retain the selling price at the time of purchase.

### Authorization

| Action | Customer | Admin |
|---|---|---|
| View products | Allowed | Allowed |
| Create product | Forbidden | Allowed |
| Update product | Forbidden | Allowed |
| Adjust stock | Forbidden | Allowed |
| View own orders | Allowed | Allowed |
| Access another user's order | Forbidden | Forbidden |

---

## 9. Expected Error Responses

| Scenario | Expected status |
|---|---|
| Invalid login credentials | 401 |
| Missing or invalid JWT | 401 |
| Customer attempts admin operation | 403 |
| User or product not found | 404 |
| Insufficient stock | 409 |
| Product unavailable | 409 |
| Invalid request body | 400 |
| Attempt to cancel completed order | 409 |

---

## 10. Architecture Highlights

### Modular Monolith

The application is deployed as one Spring Boot application but divided into independently organized modules.

### Module communication

Other modules communicate through public interfaces and facades rather than directly accessing internal repositories, entities or services.

### Database ownership

All modules share PostgreSQL, but each module owns its data and persistence logic.

### Transaction management

Order creation and cancellation coordinate with Product stock operations through Spring's transaction management.

### Security

- JWT-based stateless authentication.
- BCrypt password hashing.
- Role-based authorization.
- `CUSTOMER` and `ADMIN` roles.
- Ownership checks for user-specific operations.

---

## 11. Suggested Demo Sequence

For a clean project demonstration, follow this order:

1. Register a customer.
2. Log in and obtain a customer JWT.
3. Attempt to create a product as a customer — demonstrate `403 Forbidden`.
4. Log in as an admin.
5. Create a product.
6. Demonstrate dynamic pricing by adjusting stock.
7. Log back in as the customer.
8. Create an order containing multiple products.
9. Demonstrate stock deduction.
10. Change a product's price and show that the existing order price remains unchanged.
11. Cancel the order and demonstrate stock restoration.
12. Attempt an order with insufficient stock and demonstrate rollback.

**Demo conclusion:** The project demonstrates authentication, authorization, modular architecture, dynamic business rules, transactional stock management, and REST API development using Spring Boot.