# Database Schema Design

## ERD (Text Representation)

```
drivers
  id, name, phone*, license_number*, status

vehicles
  id, license_plate*, vehicle_type, capacity_gallons, status

vehicle_allocations
  id, driver_id → drivers, vehicle_id → vehicles
  allocation_date, status
  UNIQUE(vehicle_id, allocation_date)        ← conflict prevention

shifts
  id, driver_id → drivers
  vehicle_allocation_id → vehicle_allocations
  start_time, end_time, status

locations
  id, name, type (HUB/TERMINAL), address, latitude, longitude

products
  id, name*, unit, is_active

orders
  id, shift_id → shifts, destination_id → locations
  delivery_date, status, failure_reason

order_items
  id, order_id → orders, product_id → products
  quantity_assigned, quantity_delivered, status, failure_reason

inventory
  id, location_id → locations, product_id → products
  quantity, last_updated
  UNIQUE(location_id, product_id)            ← one row per product per location

gps_locations
  id, vehicle_id → vehicles, shift_id → shifts
  latitude, longitude, recorded_at
  INDEX(shift_id)
  INDEX(vehicle_id, recorded_at)             ← for latest location queries

* = unique constraint
```

---

## Table Descriptions

### `drivers`
Master data for all drivers. `status` indicates whether driver is employed (ACTIVE) or terminated (INACTIVE). Does not track real-time availability — that's derived from allocations.

### `vehicles`
Master data for all vehicles. `status` tracks real-time availability: AVAILABLE → IN_USE (on allocation) → AVAILABLE (on shift end).

### `vehicle_allocations`
Junction between driver and vehicle for a specific day. The unique constraint on `(vehicle_id, allocation_date)` is the core mechanism preventing double-booking. Status: ACTIVE → RELEASED (when shift ends).

### `shifts`
Represents a driver's working period. Links to vehicle_allocation (which gives us vehicle info). `driver_id` is denormalized for query convenience. Status: SCHEDULED → IN_PROGRESS → COMPLETED.

### `locations`
Both Hubs and Terminals in a single table with a `type` discriminator. Avoids schema duplication since both types have identical attributes.

### `products`
Product catalog (Diesel, Petrol, etc.). `is_active` allows soft deletion — products can be retired without deleting historical order data.

### `orders`
A delivery task assigned to a shift with a destination. Can have multiple products via `order_items`. Status follows delivery lifecycle.

### `order_items`
Each product within an order. Tracks both `quantity_assigned` (planned) and `quantity_delivered` (actual) to handle partial or failed deliveries.

### `inventory`
Current stock levels per product per location. Auto-created on first delivery. Updated atomically with order item completion via `@Transactional`.

### `gps_locations`
Append-only location history. High-write table — indexed for the two most common queries: shift history and latest position per vehicle.

---

## Key Design Decisions

- **Single Location table** for Hubs and Terminals (type discriminator pattern)
- **Unique constraint** on vehicle_allocations handles concurrent booking conflicts at DB level
- **Unique constraint** on inventory ensures one row per product per location
- **Indexes** on gps_locations prevent query degradation as the table grows
- **Denormalized driver_id** on shifts for query performance
- **Soft delete** on products via `is_active` flag
