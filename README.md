# Food Delivery System — Project Reference

## Tech Stack
Java 21 · Spring Boot 4.1.0 · PostgreSQL + JPA · MongoDB · Redis · Spring Security + JWT (JJWT 0.12.x) · ModelMapper · springdoc-openapi

**Why three databases:** Postgres (users, orders, payments, delivery) for ACID/relational integrity. MongoDB (restaurants, menu items) for flexible, read-heavy catalog data. Redis (cart) for disposable, high-frequency-write, TTL-expiring data. No live joins across databases — cross-database references are plain ids, resolved explicitly in the service layer.

---

## Key Rules & Design Decisions

**Order State Machine** — `OrderStateMachine` component, transitions defined as `Map<OrderStatus, Set<OrderStatus>>`:
```
PLACED           → ACCEPTED, CANCELLED
ACCEPTED         → PREPARING, CANCELLED
PREPARING        → OUT_FOR_DELIVERY
OUT_FOR_DELIVERY → DELIVERED
DELIVERED        → (terminal)
CANCELLED        → (terminal)
```
Invalid transitions throw `IllegalStateException` → `409 Conflict`.

**Idempotency** — `POST /orders` requires an `Idempotency-Key` header. A retried request with the same key returns the original order instead of creating a duplicate.

**Optimistic locking** — `Order.version` (`@Version`). Concurrent updates to the same order: the second to commit fails with `OptimisticLockException` → `409 Conflict`, instead of silently overwriting.

**Ownership pattern** — enforced in the service layer, not just `@PreAuthorize`, since ownership can't be evaluated until the resource is fetched (e.g. restaurant owner can only edit *their own* restaurant, menu item ownership flows through its parent restaurant, delivery assignment checked against the authenticated partner).

**Cart** — Redis key `cart:{userId}`, TTL-based, scoped to one restaurant at a time (adding a different restaurant's item is rejected).

**Delivery reassignment** — on timeout (`@Scheduled` job) or explicit rejection, the system reassigns to the next available partner, excluding partners who already rejected/timed out on that specific order (prevents re-offering to the same partner who just declined).

**Payment (mocked)** — outcome passed in the request body (`paymentStatus: SUCCESS/FAILED`) rather than a real gateway integration. Failure prevents order creation entirely and leaves the cart untouched. Real gateways are async (webhook-driven); this is a deliberate synchronous simplification.

---

## Features by Module
- **Auth**: JWT signup/login, role-based (`CUSTOMER`, `RESTAURANT_OWNER`, `DELIVERY_PARTNER`, `ADMIN`)
- **User**: self-or-admin profile access
- **Restaurant**: CRUD, owner/admin-restricted writes, multi-filter search (name, cuisine, food type, min rating) + pagination
- **Menu Item**: CRUD nested under restaurant, ownership via parent restaurant, public browsing
- **Cart**: Redis-backed, TTL, single-restaurant constraint
- **Order**: state machine, idempotency, optimistic locking, snapshot pricing at order time
- **Delivery**: auto-assignment, timeout detection, auto-reassignment, partner accept/reject/pickup/deliver
- **Payment**: mocked success/failure, transactional with order creation
- **Admin**: system-wide order/user views, stats (order counts by status, revenue)

---

## API Reference

### Auth
| Method | Endpoint | Body |
|---|---|---|
| POST | `/auth/signup` | `{"name":"","email":"","password":"","role":"CUSTOMER"}` |
| POST | `/auth/login` | `{"email":"","password":""}` → returns `{token, user}` |

### User
| Method | Endpoint | Body |
|---|---|---|
| GET | `/users/{id}` | — |
| PUT | `/users/{id}` | `{"name":""}` |
| DELETE | `/users/{id}` | — |

### Restaurant
| Method | Endpoint | Body |
|---|---|---|
| POST | `/restaurants` | `{"name":"","cuisines":[""],"address":"","foodType":"VEG","openTime":"10:00:00","closeTime":"23:00:00"}` |
| PUT | `/restaurants/{id}` | same as above |
| DELETE | `/restaurants/{id}` | — |
| GET | `/restaurants/{id}` | — |
| GET | `/restaurants?page=0&size=10&sortBy=name` | — |
| GET | `/restaurants/owner?id={userId}` | — (owner: self only, admin: any id) |
| GET | `/restaurants/search?name=&cuisine=&foodType=&minRating=&page=&size=` | — (all filters optional, combine with AND) |

### Menu Item
| Method | Endpoint | Body |
|---|---|---|
| POST | `/restaurants/{restaurantId}/menu-items` | `{"name":"","description":"","price":0.0,"category":"","foodType":"VEG","availability":true}` |
| PUT | `/restaurants/{restaurantId}/menu-items/{itemId}` | same as above |
| DELETE | `/restaurants/{restaurantId}/menu-items/{itemId}` | — |
| PATCH | `/restaurants/{restaurantId}/menu-items/{itemId}/availability` | — |
| GET | `/restaurants/{restaurantId}/menu-items` | — (public) |

### Cart
| Method | Endpoint | Body |
|---|---|---|
| POST | `/cart/items` | `{"menuItemId":"","quantity":2}` |
| PUT | `/cart/items/{menuItemId}?quantity=5` | — |
| DELETE | `/cart/items/{menuItemId}` | — |
| GET | `/cart` | — |
| DELETE | `/cart` | — |

### Order
| Method | Endpoint | Body |
|---|---|---|
| POST | `/orders` (header `Idempotency-Key: <uuid>`) | `{"deliveryAddress":"","paymentMethod":"UPI","paymentStatus":"SUCCESS"}` |
| PATCH | `/orders/{orderId}/status` | `{"newStatus":"ACCEPTED"}` |
| GET | `/orders/{orderId}` | — (self/owner/admin) |
| GET | `/orders/my?status=` | — |
| GET | `/orders/user/{userId}?status=` | — (admin only) |
| GET | `/orders/restaurant/{restaurantId}?status=` | — (owner/admin) |
| GET | `/orders/{orderId}/payment` | — |

### Delivery Partner
| Method | Endpoint | Body |
|---|---|---|
| POST | `/delivery-partners/register` | — |
| PATCH | `/delivery-partners/status` | `{"status":"AVAILABLE"}` |
| GET | `/delivery-partners/me` | — |

### Delivery Assignment
| Method | Endpoint | Body |
|---|---|---|
| GET | `/delivery-assignments/pending` | — |
| PATCH | `/delivery-assignments/{assignmentId}/accept` | — |
| PATCH | `/delivery-assignments/{assignmentId}/reject` | — |
| PATCH | `/delivery-assignments/{assignmentId}/picked-up` | — |
| PATCH | `/delivery-assignments/{assignmentId}/delivered` | — |

### Admin (all admin-only)
| Method | Endpoint | Body |
|---|---|---|
| GET | `/admin/orders?status=&page=&size=` | — |
| GET | `/admin/users?role=` | — |
| GET | `/admin/stats` | — |

All paths prefixed with `/api`. Swagger UI: `/api/swagger-ui/index.html`.

---

## What Interviewers Tend to Probe On (and where this project answers it)

- **"Walk me through a tricky bug/design decision"** → the reassignment-exclusion fix (partner who rejects shouldn't be immediately reassigned the same order), or the idempotency-vs-optimistic-locking distinction.
- **"Why this database for this data?"** → polyglot persistence rationale above; be ready to explain the trade-off, not just name the databases.
- **"How do you prevent race conditions?"** → `@Version` optimistic locking on `Order`, demonstrated concretely with two concurrent status updates.
- **"How do you handle a client retry / duplicate request?"** → idempotency key on order placement.
- **"How do you structure authorization?"** → `@PreAuthorize` for role gates + service-layer ownership checks for resource-level access, explain why both layers are needed.
- **"What would you do differently at scale / in production?"** → async payment via webhooks instead of synchronous mock, event-driven status updates (Kafka) instead of synchronous, WebSocket/SSE push instead of polling, geolocation-based partner assignment. Framing these as *known, deliberate* cuts (not oversights) is the strongest answer.
- **"Show me your tests"** → JUnit + Mockito on `OrderService`/`OrderStateMachine`, covering valid/invalid transitions and idempotency.
