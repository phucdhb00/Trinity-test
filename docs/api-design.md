# API Design

## Overview

The Order Pricing & Promotion Engine exposes a REST API for:

* Product catalog management
* Coupon management
* Promotion management
* Order pricing calculation
* Order checkout and persistence

## Base URL

```text
http://localhost:8080/api/v1
```

---

# Products

Manage product catalog information.

## Create Product

```http
POST /products
```

### Request

```json
{
  "sku": "SKU-001",
  "name": "Laptop",
  "price": 1200.00
}
```

### Response

```json
{
  "id": 1,
  "sku": "SKU-001",
  "name": "Laptop",
  "price": 1200.00
}
```

---

## List Products

```http
GET /products
```

### Response

```json
[
  {
    "id": 1,
    "sku": "SKU-001",
    "name": "Laptop",
    "price": 1200.00
  }
]
```

---

## Get Product By Id

```http
GET /products/{id}
```

### Response

```json
{
  "id": 1,
  "sku": "SKU-001",
  "name": "Laptop",
  "price": 1200.00
}
```

---

# Coupons

Manage fixed-value coupon discounts.

## Create Coupon

```http
POST /coupons
```

### Request

```json
{
  "code": "SAVE10",
  "discountAmount": 10
}
```

### Response

```json
{
  "id": 1,
  "code": "SAVE10",
  "discountAmount": 10,
  "active": true
}
```

---

## List Coupons

```http
GET /coupons
```

---

## Get Coupon By Id

```http
GET /coupons/{id}
```

---

## Delete Coupon

Soft delete operation.

```http
DELETE /coupons/{id}
```

Behavior:

```text
active = false
```

---

# Promotions

Manage promotion rules used by the pricing engine.

## Supported Promotion Types

| Type                | Description           |
| ------------------- | --------------------- |
| PERCENTAGE_DISCOUNT | Percentage discount   |
| BUY_X_GET_Y         | Buy X Get Y promotion |
| VIP_DISCOUNT        | VIP customer discount |
| COUPON              | Coupon-based discount |

---

## Create Promotion

```http
POST /promotions
```

### Request

```json
{
  "type": "PERCENTAGE_DISCOUNT",
  "description": "10% off for all orders",
  "config": {
    "percentage": 10
  }
}
```

### Request Example (Buy X Get Y)

```json
{
  "type": "BUY_X_GET_Y",
  "description": "Buy 2 Get 1 Free",
  "config": {
    "buyQuantity": 2,
    "freeQuantity": 1
  }
}
```

### Response

```json
{
  "id": 1,
  "type": "BUY_X_GET_Y",
  "description": "Buy 2 Get 1 Free",
  "config": {
    "buyQuantity": 2,
    "freeQuantity": 1
  },
  "active": true
}
```

---

## List Promotions

```http
GET /promotions
```

---

## Get Promotion By Id

```http
GET /promotions/{id}
```

---

## Delete Promotion

Soft delete operation.

```http
DELETE /promotions/{id}
```

Behavior:

```text
active = false
```

---

# Orders

The pricing engine supports two order workflows:

1. Calculate order price without saving.
2. Checkout and persist order.

---

## Calculate Order

```http
POST /orders/calculate
```

### Request

```json
{
  "customerType": "VIP",
  "couponCode": "SAVE10",
  "items": [
    {
      "sku": "SKU-001",
      "quantity": 2
    }
  ]
}
```

### Response

```json
{
  "subtotal": 2400.00,
  "discount": 250.00,
  "finalPrice": 2150.00,
  "appliedDiscounts": [
    {
      "description": "VIP Discount",
      "amount": 240.00
    },
    {
      "description": "Coupon SAVE10",
      "amount": 10.00
    }
  ]
}
```

### Notes

This endpoint performs calculation only.

No order is stored in the database.

---

## Checkout Order

```http
POST /orders
```

### Request

```json
{
  "customerType": "NORMAL",
  "couponCode": "SAVE10",
  "items": [
    {
      "sku": "SKU-001",
      "quantity": 2
    }
  ]
}
```

### Response

```json
{
  "id": 1,
  "customerType": "NORMAL",
  "couponCode": "SAVE10",
  "subtotal": 2400.00,
  "discount": 10.00,
  "finalPrice": 2390.00,
  "createdAt": "2026-06-01T10:00:00Z",
  "items": [
    {
      "id": 1,
      "sku": "SKU-001",
      "price": 1200.00,
      "quantity": 2
    }
  ]
}
```

### Notes

This endpoint:

* Calculates discounts
* Persists the order
* Persists order items
* Returns stored order information

---

# Customer Types

| Type   | Description      |
| ------ | ---------------- |
| NORMAL | Regular customer |
| VIP    | VIP customer     |

---

# Validation Rules

## Product

* SKU is required
* SKU maximum length: 50
* Name is required
* Price must be greater than 0

## Coupon

* Code is required
* Discount amount must be greater than 0

## Order

* At least one item is required
* Quantity must be greater than 0

## Promotion

* Type is required
* Description is required
* Configuration must match promotion type

---

# Error Responses

Typical error format:

```json
{
  "timestamp": "2026-06-01T10:00:00Z",
  "status": 400,
  "message": "Validation failed"
}
```

| HTTP Status | Description           |
| ----------- | --------------------- |
| 200         | Success               |
| 400         | Validation Error      |
| 404         | Resource Not Found    |
| 409         | Conflict              |
| 500         | Internal Server Error |

---

# API Documentation

Swagger UI

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI Specification

```text
http://localhost:8080/v3/api-docs
```
