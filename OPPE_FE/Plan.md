# Order Pricing & Promotion Engine — Frontend Implementation Plan

## Overview

Implement a modern, responsive frontend for the Order Pricing & Promotion Engine using **React + TypeScript + Vite**.

The application allows users to:

* Build an order with multiple products
* Apply customer types and coupon codes
* Calculate final pricing through backend promotion rules
* View available promotions and coupons
* Handle loading, success, validation, and error states gracefully

The frontend should be designed to work with both mock services and future backend APIs without requiring UI changes.

---

# Architecture Goals

The solution should demonstrate:

* Component-based architecture
* Type-safe development with TypeScript
* Separation of concerns
* API abstraction layer
* Form validation
* Responsive design
* Testability
* Clean and maintainable code structure

---

# Technology Stack

## Core

* React 19
* TypeScript
* Vite

## Routing

* React Router DOM

## Forms & Validation

* React Hook Form
* Zod

## State Management

* Zustand

## HTTP Client

* Axios

## Testing

* Vitest
* React Testing Library

## Styling

* TailwindCSS

---

# Project Structure

```text
src/
├── assets/
│
├── components/
│   ├── order/
│   │   ├── OrderForm.tsx
│   │   ├── OrderItemTable.tsx
│   │   ├── CustomerTypeSelect.tsx
│   │   ├── CouponInput.tsx
│   │   ├── PricingSummary.tsx
│   │   └── AppliedPromotions.tsx
│   │
│   └── promotion/
│       ├── PromotionTable.tsx
│       ├── PromotionCard.tsx
│       └── CouponTable.tsx
│
├── hooks/
│
├── pages/
│   ├── OrderPage.tsx
│   └── PromotionsPage.tsx
│
├── routes/
│   └── AppRoutes.tsx
│
├── services/
│   ├── PricingApi.ts
│   ├── MockPricingApi.ts
│   └── HttpPricingApi.ts
│
├── stores/
│   └── orderStore.ts
│
├── types/
│   ├── order.ts
│   ├── promotion.ts
│   └── api.ts
│
├── utils/
│
├── App.tsx
└── main.tsx
```

---

# Routing

## Pages

### Order Page

Route:

```text
/
```

Responsibilities:

* Create and manage orders
* Add/remove order items
* Select customer type
* Apply coupon code
* Submit pricing calculation
* Display pricing results

---

### Promotions Page

Route:

```text
/promotions
```

Responsibilities:

* Display active promotions
* Display available coupons
* Show promotion descriptions and rules

---

# Domain Models

## Order Item

```typescript
export interface OrderItem {
  sku: string;
  quantity: number;
}
```

## Order Calculation Request

```typescript
export interface OrderCalculateRequest {
  customerType: "NORMAL" | "VIP";
  couponCode?: string;
  items: OrderItem[];
}
```

## Applied Discount

```typescript
export interface AppliedDiscount {
  description: string;
  amount: number;
}
```

## Order Calculation Response

```typescript
export interface OrderCalculateResponse {
  subtotal: number;
  discount: number;
  finalPrice: number;
  appliedDiscounts: AppliedDiscount[];
}
```

---

# API Abstraction

The UI must not depend directly on HTTP implementation.

## PricingApi

```typescript
export interface PricingApi {
  calculateOrder(
    request: OrderCalculateRequest
  ): Promise<OrderCalculateResponse>;
}
```

---

## MockPricingApi

Used for:

* Development
* Demo mode
* Offline execution

Simulates:

* Network delay
* Loading states
* Validation failures
* Successful responses

---

## HttpPricingApi

Used when backend endpoints become available.

Responsibilities:

* Axios integration
* Error handling
* API request/response mapping

---

# State Management

Use Zustand for UI state.

## orderStore

Responsibilities:

* Current order items
* Customer type
* Coupon code
* Calculation result
* Loading state
* Error state

Example state:

```typescript
{
  items: [],
  customerType: "NORMAL",
  couponCode: "",
  result: null,
  loading: false,
  error: null
}
```

---

# Form Handling

Use React Hook Form + Zod.

## Validation Rules

### Order Item

```text
SKU:
- Required

Quantity:
- Required
- Must be greater than 0
```

### Coupon Code

```text
Optional
```

### Order

```text
At least one item required
```

---

# UI Components

## OrderForm

Responsibilities:

* Capture customer type
* Capture coupon code
* Manage order submission

---

## OrderItemTable

Responsibilities:

* Add item
* Remove item
* Update quantity
* Display item list

---

## PricingSummary

Display:

```text
Subtotal
Discount
Final Price
```

---

## AppliedPromotions

Display:

```text
Promotion Description
Discount Amount
```

Example:

```text
10% Discount          -25.00
VIP Discount          -12.50
SUMMER10 Coupon       -10.00
```

---

## PromotionTable

Display:

* Promotion type
* Description
* Active status

---

## CouponTable

Display:

* Coupon code
* Discount value
* Active status

---

# Responsive Design

## Desktop

```text
+------------------+------------------+
|                  |                  |
|  Order Form      | Pricing Summary  |
|                  |                  |
+------------------+------------------+
```

---

## Tablet

```text
+------------------------+
| Order Form             |
+------------------------+
| Pricing Summary        |
+------------------------+
```

---

## Mobile

```text
Order Form

Pricing Summary

Applied Promotions
```

Single-column layout.

---

# Loading and Error Handling

## Loading State

Show:

* Loading spinner
* Disabled submit button

---

## Empty State

Before calculation:

```text
No pricing result available.
```

---

## Error State

Display user-friendly messages:

```text
Failed to calculate order.
Please try again.
```

---

## Success State

Display:

* Pricing summary
* Applied promotions

---

# Testing Plan

## Unit Tests

### PricingSummary

Verify:

* Correct subtotal rendering
* Correct discount rendering
* Correct final price rendering

---

### OrderForm

Verify:

* Validation errors
* Submit behavior
* Disabled state during loading

---

### MockPricingApi

Verify:

* Successful response
* Error response
* Simulated delay

---

# Build Verification

Run:

```bash
npm install
npm run build
npm run preview
```

Expected:

* No TypeScript errors
* No lint errors
* Production build generated successfully

---

# Manual Verification Checklist

## Order Flow

* Add products
* Remove products
* Update quantities
* Apply coupon
* Submit calculation
* Verify pricing summary

---

## Promotions Page

* View promotions
* View coupons
* Verify responsive layout

---

## Validation

* Empty SKU
* Quantity = 0
* Empty order submission

---

## Responsive

Verify layouts on:

* Desktop
* Tablet
* Mobile

---

# Deliverables

The completed frontend should provide:

* Responsive React application
* Strong TypeScript typing
* Form validation
* API abstraction layer
* Mock API support
* State management
* Unit tests
* Clean and maintainable architecture
