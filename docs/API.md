# EcoTrace REST API

Base URL: `http://localhost:8080/api`

All responses use envelope:

```json
{ "success": true, "message": "optional", "data": { } }
```

Auth header: `Authorization: Bearer <token>`

---

## Auth (public)

| Method | Path | Body |
|--------|------|------|
| POST | `/auth/login` | `{ email, password }` |
| POST | `/auth/register` | `{ email, password, firstName, lastName, phone?, locale?, role?, farmName? }` |

`role`: `ROLE_CONSUMER` | `ROLE_FARMER`

---

## Products (public read)

| Method | Path | Query |
|--------|------|-------|
| GET | `/products` | `search`, `categoryId`, `farmerId`, `minEco`, `featured`, `page`, `size`, `sort` |
| GET | `/products/{slug}` | — |

`sort`: `ecoScore` (default), `price_asc`, `price_desc`, `newest`

---

## Categories (public)

| GET | `/categories` |

---

## Farmers (public read)

| GET | `/farmers` | `search`, `page`, `size` |
| GET | `/farmers/{slug}` | — |

---

## Cart (authenticated)

| Method | Path |
|--------|------|
| GET | `/cart` |
| POST | `/cart` | `{ productId, quantity }` |
| DELETE | `/cart/{productId}` |
| DELETE | `/cart` |

---

## Orders (authenticated)

| POST | `/orders/checkout` | `{ shippingAddress, notes? }` |
| GET | `/orders` | `page`, `size` |
| GET | `/orders/{id}` | — |
| PATCH | `/orders/{id}/status` | `?status=PENDING|CONFIRMED|...` |

---

## Farmer (ROLE_FARMER)

| Method | Path |
|--------|------|
| GET | `/farmer/profile` |
| PUT | `/farmer/profile` |
| GET | `/farmer/products` |
| POST | `/farmer/products` |
| PUT | `/farmer/products/{id}` |
| DELETE | `/farmer/products/{id}` |
| GET | `/farmer/orders` |

---

## Chats (authenticated)

| GET | `/chats` |
| GET | `/chats/{chatId}/messages` |
| POST | `/chats/messages` | `{ chatId?, farmerId?, content }` |

### WebSocket

- Endpoint: `/api/ws` (SockJS)
- Subscribe: `/topic/chat/{chatId}`
- Subscribe: `/topic/notifications/{userId}`

---

## Users (authenticated)

| GET | `/users/me` |
| PUT | `/users/me` |

---

## Notifications

| GET | `/notifications` |
| PATCH | `/notifications/{id}/read` |

---

## Upload

| POST | `/upload` | `multipart/form-data` field `file` |

---

## Admin (ROLE_ADMIN)

| GET | `/admin/analytics` |
| GET | `/admin/users` | `search`, `page`, `size` |
| PATCH | `/admin/users/{id}/suspend` | `?value=true` |
| PATCH | `/admin/users/{id}/ban` | `?value=true` |
| GET | `/admin/products` |
| PATCH | `/admin/products/{id}/approve` |
| PATCH | `/admin/farmers/{id}/approve` |

---

## Pagination

```json
{
  "content": [],
  "page": 0,
  "size": 12,
  "totalElements": 100,
  "totalPages": 9,
  "last": false
}
```
