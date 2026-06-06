# Technical Decisions & Trade-offs

## 1. Database Choice — PostgreSQL

**Decision:** PostgreSQL over MySQL or NoSQL.

**Why:** Strong ACID compliance is critical for inventory management (delivery completion must atomically update inventory). PostgreSQL also supports unique constraints across multiple columns cleanly, which we use for vehicle allocation conflicts.

---

## 2. Vehicle Allocation Conflict Prevention

**Decision:** Two-layered approach — application-level check + DB unique constraint.

**Why:**
- Application check (`existsByVehicleIdAndAllocationDate`) gives a clean error message before hitting the DB.
- DB unique constraint on `(vehicle_id, allocation_date)` is the final safety net for concurrent requests — even if two requests pass the application check simultaneously, only one will succeed at the DB level. The other gets a `DataIntegrityViolationException` which we catch and return as a 409.

This handles the concurrent admin scenario without pessimistic locking.

---

## 3. Inventory Update — @Transactional

**Decision:** `completeOrderItem()` is annotated `@Transactional`.

**Why:** When a delivery is marked COMPLETED, two writes happen — update `order_item.status` and update `inventory.quantity`. If the server crashes between them, we'd have inconsistent data. `@Transactional` ensures both succeed or both roll back.

When status is FAILED, inventory is intentionally NOT updated.

---

## 4. GPS Location — Only Accept During Active Shifts

**Decision:** Reject GPS pings if shift is not `IN_PROGRESS`.

**Why:** Accepting GPS when no shift is active creates orphan data with no business context. The assignment asks us to think about this — our decision is to reject with a clear error message.

---

## 5. Incomplete Orders When Shift Ends

**Decision:** When a shift ends, PENDING orders remain as PENDING. They are not auto-cancelled.

**Why:** Cancelling them automatically could cause data loss. Admin can review and reassign them to a future shift. This is the safer, more recoverable approach.

---

## 6. Location Table — Hub and Terminal Combined

**Decision:** Single `locations` table with a `type` column (HUB/TERMINAL) instead of two separate tables.

**Why:** Both share identical attributes (name, address, coordinates). A type discriminator is simpler, avoids duplication, and makes querying all destinations easier. Adding new location types in future requires zero schema changes.

---

## 7. Denormalization — driver_id on Shift

**Decision:** `shift` table stores `driver_id` directly even though it's derivable via `vehicle_allocation`.

**Why:** "Get all shifts for a driver" is a frequent query (driver's dashboard). Without denormalization it requires a JOIN through `vehicle_allocations`. The minor redundancy is worth the query simplicity.

---

## 8. GPS Location History — Indexed

**Decision:** Added DB indexes on `(shift_id)` and `(vehicle_id, recorded_at)` for `gps_locations` table.

**Why:** This table grows fastest — potentially thousands of rows per vehicle per day. Without indexes, fleet status queries would degrade quickly. The two indexes cover the two main query patterns:
- Get full history for a shift
- Get latest ping for a vehicle (fleet status)

---

## 9. OrderItem Status vs Order Status

**Decision:** Granular status at the `OrderItem` level (PENDING/COMPLETED/FAILED), with `Order` having its own status (ASSIGNED/IN_PROGRESS/COMPLETED).

**Why:** An order can have multiple products. Each product delivery can succeed or fail independently. Tracking at item level gives full visibility into partial deliveries.

---

## 10. DTO Pattern — Never Expose Entities

**Decision:** All controllers accept `*Request` DTOs and return `*Response` DTOs. Entities never leave the service layer.

**Why:** Entities have JPA annotations and lazy-loaded relationships that cause serialization issues. DTOs give full control over what's exposed, prevent accidental data leaks, and decouple the API contract from the DB schema.

---

## Assumptions

1. GPS scheduling (every 5 min) is handled by the client (driver's device), not the server.
2. Authentication/Authorization is out of scope — all endpoints are open.
3. A driver can only have one active/scheduled shift at a time.
4. Orders can be assigned to both SCHEDULED and IN_PROGRESS shifts.
5. Inventory starts at 0 for a new location/product combination — auto-created on first delivery.
6. Vehicle capacity is informational only — no validation against delivery quantities.
