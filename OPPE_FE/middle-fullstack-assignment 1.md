# Middle Fullstack Java Engineer Coding Exercise (8-Hour)

## Goal

Choose ONE of the following 3 real business problems and implement a working fullstack service.

Your solution should demonstrate (but not limited):

- Clean architecture
- SOLID principles
- At least 2 design patterns
- Database modeling
- Unit tests
- Frontend implementation
- Clear README

> **Fullstack Note — Dual Input Sources**
>
> In a real system, the same API endpoint can receive requests from two different sources:
>
> - **System / service-to-service** — another backend service or automated job calls the API directly (e.g. an order service triggers a notification, a scheduler triggers a reservation cleanup).
> - **UI / user-facing** — the frontend you build calls the same API in response to a user action.
>
> Your API design should work correctly for both callers. This means: do not rely on session state or browser-only headers for correctness, keep the contract clean and stateless, and ensure error responses are machine-readable (structured JSON) so both a UI and a downstream service can handle failures gracefully.

## Challenge 1 - Order Pricing & Promotion Engine

### Real Business Context

An e-commerce platform must calculate the final order price after applying multiple promotion rules.

This is a common backend challenge in retail and logistics systems.

### Functional Requirements

Build a service that calculates the final order price.

Build a simple UI that allows users to create an order, apply promotions, and view the pricing result.

### Example Input

POST /orders/calculate

```json
{
  "customerType": "VIP",
  "items": [
    { "sku": "A100", "price": 100, "quantity": 2 },
    { "sku": "B200", "price": 50, "quantity": 1 }
  ],
  "couponCode": "SUMMER10"
}
```

### Example Promotions

Promotion rules may include:

Percentage Discount

10% off order total

Buy X Get Y

Buy 2 get 1 free

VIP Customer Discount

VIP customers get 5% extra discount

Coupon Code

SUMMER10 = 10$ discount

### Output

```json
{
  "subtotal": 250,
  "discount": 35,
  "finalPrice": 215
}
```

### Database Tables

Example schema:

- products
- orders
- order_items
- promotions
- coupons

### Suggested Design Patterns

Candidates should naturally use patterns like:

Strategy Pattern

Different promotion rules.

Chain of Responsibility

Promotion pipeline.

### SOLID Expectations

- Open/Closed Principle for new promotions
- Single Responsibility for services
- Dependency Injection

### Frontend Requirements (Challenge 1)

Build a React UI (TypeScript preferred) that includes:

**Order Builder**
- Add / remove line items dynamically (SKU, price, quantity)
- Select customer type (NORMAL / VIP) via dropdown or toggle
- Input field for coupon code with inline apply button

**Pricing Result Panel**
- Display subtotal, applied discounts breakdown (which promotions fired and their amounts), and final price
- Show a loading indicator while the API call is in-flight
- Show a clear error message if the calculation fails

**Promotion & Coupon Management**
- A separate page/tab listing all configured promotions
- Ability to view details of each promotion rule

**UX Expectations**
- Form validation (e.g. price and quantity must be positive numbers)
- Disabled submit button while request is pending
- Responsive layout that works on desktop and tablet

## Challenge 2 - Warehouse Inventory Reservation System

This simulates real warehouse systems similar to those used in logistics companies.

### Real Scenario

Multiple services try to reserve inventory concurrently for orders.

You must ensure:

- No overselling
- Reservation tracking
- Stock consistency

### Functional Requirements

Reserve inventory

POST /reservations

Example:

```json
{
  "orderId": "ORD-1001",
  "items": [
    { "sku": "A100", "quantity": 5 }
  ]
}
```

Confirm reservation

POST /reservations/{id}/confirm

Cancel reservation

POST /reservations/{id}/cancel

Build a simple UI that allows users to create, confirm, and cancel reservations and view stock status.

### Inventory Rules

Example:

Stock = 100

Reserve 30

Reserve 40

Remaining = 30

Cannot reserve:

Reserve 50

### Database Schema

Example:

- products
- inventory
- reservations
- reservation_items

### Suggested Design Patterns

Factory Pattern

Reservation creation logic.

State Pattern

Reservation lifecycle.

### Frontend Requirements (Challenge 2)

Build a React UI (TypeScript preferred) that includes:

**Inventory Dashboard**
- Table/grid showing each SKU with: total stock, reserved quantity, and available quantity
- Visual indicator (e.g. progress bar or color badge) for stock health (ample / low / out)

**Reservation Form**
- Input for Order ID and one or more SKU + quantity rows
- Submit creates a reservation; display the returned reservation ID and initial status

**Reservation List & State Actions**
- List all reservations with their current state (PENDING / CONFIRMED / CANCELLED)
- Inline action buttons: Confirm and Cancel, enabled only when the state allows the transition
- Optimistic UI update or spinner while the state-change request is in-flight

**UX Expectations**
- Disable reserve button when available stock would be exceeded (client-side check)
- Error toast/banner for failed API responses
- Responsive layout that works on desktop and tablet

## Challenge 3 - Notification Delivery System

This simulates a multi-channel messaging system used by real SaaS platforms.

### Real Scenario

The system sends notifications through different channels:

- Email
- SMS
- Push notification

Each message may support multiple delivery channels.

### Functional Requirements

Create notification

POST /notifications

Example:

```json
{
  "userId": "user1",
  "message": "Your order shipped",
  "channels": ["EMAIL", "SMS"]
}
```

Delivery simulation

System should process the notification and send through selected channels.

Example response:

```json
{
  "status": "SENT"
}
```

Build a simple UI that allows users to create notifications, choose channels, and track delivery status.

### Database Tables

- notifications
- notification_channels
- delivery_logs
- users

### Required Design Patterns

Strategy Pattern

Channel implementations.

Observer Pattern

Multiple services reacting to events.

### Frontend Requirements (Challenge 3)

Build a React UI (TypeScript preferred) that includes:

**Notification Compose Form**
- Text area for the message body
- User ID input field
- Multi-select channel picker (EMAIL, SMS, PUSH) — use checkboxes or a tag selector
- Submit sends the notification and displays the returned status

**Delivery Status Tracker**
- Per-notification breakdown showing each channel's delivery status (PENDING / SENT / FAILED)
- Status badges with distinct colors (e.g. green = SENT, red = FAILED, grey = PENDING)
- Poll or manual refresh button to re-fetch latest delivery status

**Notification History**
- Paginated or scrollable list of all past notifications
- Filter by channel or status
- Click a row to expand delivery log details

**UX Expectations**
- At least one channel must be selected before submitting
- Loading state while submission is in-flight
- Responsive layout that works on desktop and tablet

### Possible Extension

Retry failed delivery.

## Expected Project Features

Minimum expectations:

| Feature | Required |
| --- | --- |
| REST API | Yes |
| Frontend UI (React + TypeScript) | Yes |
| Component decomposition (reusable components) | Yes |
| API integration with loading & error states | Yes |
| Form validation | Yes |
| Responsive layout | Yes |
| Database | Yes |
| Unit Tests | Yes |
| README | Yes |

### General Frontend Expectations

Regardless of which challenge you pick, the UI must:

- Be written in **React** (TypeScript strongly preferred)
- Use proper **component decomposition** — avoid monolithic page components
- Handle all three async states: **loading**, **success**, and **error**
- Perform **client-side form validation** before hitting the API
- Have a clean, readable layout — no need for pixel-perfect design, but avoid raw unstyled HTML
- Be runnable with a single command (e.g. `npm run dev`) documented in the README

## README Requirements

Explain:

- Architecture decisions
- SOLID principles used
- Design patterns used
- Database design
- Frontend approach
- Trade-offs
- How to run the project

## Evaluation Rubric

| Category | Weight |
| --- | --- |
| Architecture | 20% |
| Code quality | 15% |
| Design patterns | 15% |
| Database design | 15% |
| Frontend implementation | 20% |
| Testing | 10% |
| Documentation | 5% |

### Frontend Sub-Criteria

| Sub-category | What we look for |
| --- | --- |
| Component design | Reusable, single-responsibility components |
| State management | Correct use of local state, props, and side effects |
| API integration | Loading / error / success handling; no direct fetch in render |
| Form & validation | Controlled inputs, validation feedback before submission |
| UX polish | Responsive layout, disabled states, meaningful feedback |

## Production Thinking

- What would break at scale?
- How would you monitor this service?