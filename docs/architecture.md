# Architecture

## Overview

The Order Pricing & Promotion Engine is a full-stack application that allows users to:

* Create and manage products
* Create and manage coupons
* Configure promotion rules
* Calculate final order prices
* Apply coupon discounts and promotion strategies

The system is designed using a layered architecture and follows SOLID principles to support extensibility and maintainability.

---

## High-Level Architecture

```text
┌─────────────────┐
│     React UI    │
└────────┬────────┘
         │ HTTP/JSON
         ▼
┌─────────────────┐
│  Spring Boot API│
└────────┬────────┘
         │ JPA
         ▼
┌─────────────────┐
│   PostgreSQL    │
└─────────────────┘
```

---

## Backend Architecture

### Layered Design

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

### Responsibilities

#### Controller Layer

Responsible for:

* Request validation
* HTTP response handling
* DTO mapping

#### Service Layer

Responsible for:

* Business logic
* Promotion calculation
* Coupon validation
* Order pricing

#### Repository Layer

Responsible for:

* Database access
* CRUD operations

---

## Promotion Engine Design

The promotion engine is implemented using the Strategy Pattern.

### Motivation

Promotion rules may change frequently.

Examples:

* Percentage Discount
* Fixed Amount Discount
* Buy X Get Y
* Category Discount
* Future Promotion Types

Adding new promotion types should not require modifying existing calculation logic.

### Strategy Pattern

```text
PromotionStrategy
        ▲
        │
 ┌──────┼─────────────┐
 │      │             │
 ▼      ▼             ▼

PercentageDiscountStrategy
FixedAmountStrategy
BuyXGetYStrategy
```

### Strategy Resolution

A factory resolves the correct strategy implementation based on promotion type.

```text
Promotion Type
       │
       ▼
PromotionStrategyFactory
       │
       ▼
PromotionStrategy
```

Benefits:

* Open for extension
* Closed for modification
* Easy unit testing

---

## Database Design

### Main Entities

#### Product

Stores product information.

#### Coupon

Stores coupon definitions.

#### Promotion

Stores promotion metadata.

#### Order

Stores customer orders.

#### Order Item

Stores purchased products.

---

## Frontend Architecture

### Feature-Based Structure

```text
src
├── components
├── pages
├── services
├── hooks
├── types
├── utils
└── config
```

### Responsibilities

#### Pages

Application screens.

#### Components

Reusable UI elements.

#### Services

API communication layer.

#### Types

TypeScript interfaces and models.

---

## Error Handling

### Backend

Global exception handling using:

```text
@ControllerAdvice
```

Standard error response:

```json
{
  "timestamp": "...",
  "status": 400,
  "message": "Validation failed"
}
```

### Frontend

API errors are handled centrally through Axios interceptors.

---

## Scalability Considerations

Future improvements may include:

* Authentication & Authorization
* Redis Caching
* Event-driven promotion processing
* API Gateway
* Kubernetes Deployment
* Horizontal Scaling
* Distributed Logging

---

## Design Patterns Used

### Strategy Pattern

Used for promotion calculation.

### Factory Pattern

Used for strategy resolution.

### Repository Pattern

Used for persistence abstraction.

### DTO Pattern

Used to separate API contracts from domain entities.
