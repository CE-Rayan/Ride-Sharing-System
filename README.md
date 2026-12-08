# Ride-Sharing System

**CSC 212 — Data Structures | Phase 1 + Phase 2**
King Saud University — College of Computer and Information Sciences

A ride-sharing system that stores riders, drivers, and rides and supports adding, searching, removing, and scheduling rides (private and shared) while preventing time conflicts.

- **Phase 1** stores everything in our own custom **LinkedList** (`RiderList`, `DriverList`, `RideList`).
- **Phase 2** replaces the lists with our own generic **Binary Search Tree (BST)** and keeps each collection in several BST indexes (including BSTs inside BSTs), with a schedule BST per rider and driver keyed by `TimeSlot`.

---

## 📂 Project Contents

### Interfaces — provided by the instructor (do not modify)
`IPerson` · `IRider` · `IRiderList` · `IDriver` · `IDriverList` · `IDateTime` · `IRide` · `IPrivateRide` · `ISharedRide` · `IRideList` · `IRideSharingSystem` (Phase 1) and `IBST` (Phase 2, with the other provided interface files)

### Classes (our implementation)

| | Phase 1 | Phase 2 |
|---|---------|---------|
| Data structures | **LinkedList** · **RiderList** · **DriverList** · **RideList** | **BST** · **BSTNode** (generic) |
| People | **Person** (abstract) → **Rider** · **Driver** | same |
| Rides | **Ride** (abstract) → **PrivateRide** · **SharedRide** | same |
| Time | **DateTime** | **DateTime** · **TimeSlot** |
| Other | **VehicleType** (enum) | **VehicleType** (enum) |
| Core | **RideSharingSystem** (rules and coordination) | **RideSharingSystem** (indexes, rules, coordination) |
| Entry point | **Main** (menu and CSV loading) | **Main** |

### Phase 2: The Nine BST Indexes

| Group | Indexes |
|-------|---------|
| Riders | by ID · by name · by home city |
| Drivers | by ID · by vehicle plate · by vehicle type |
| Rides | by ID · by pickup location · by pickup time |

The name, home-city, vehicle-type, pickup-location, and pickup-time indexes are BSTs inside BSTs: the outer tree is keyed by the search value and each key holds an inner BST of the matching records.

### Data Files (used by both phases)
- `riders_100.csv` — 100 riders
- `drivers_30.csv` — 30 drivers
- `rides_40.csv` — 40 rides

Both Phase 1 and Phase 2 load these three CSV files automatically at startup (`loadRidersFromCSV`, `loadDriversFromCSV`, `loadRidesFromCSV`) and print how many records were loaded from each. In Phase 2 the loaded records go into the nine BST indexes.

---

## ▶️ How to Run

1. Make sure all `.java` files of the phase and the CSV files are in the same folder.
2. Compile:
   ```bash
   javac *.java
   ```
3. Run:
   ```bash
   java Main
   ```
4. `Main` loads the three CSV files automatically, prints how many records were loaded from each, then shows the menu.

---

## ⚙️ Key System Rules

- **Uniqueness:** Rider ID, driver ID, and vehicle plate must be unique (duplicates are rejected).
- **Validation:** Phone number = 10 digits; vehicle plate = 3 uppercase letters + 4 digits (otherwise an `IllegalArgumentException` is thrown).
- **Conflict prevention:** A ride is never scheduled if it overlaps in time with an existing ride of the same rider or driver. (Phase 2 checks this with `findKey(slot)` on each person's schedule BST.)
- **Cascading deletion:** Removing a rider or driver also removes their rides; a shared ride is deleted only when no participant is left.
- **Data structures are ours:** `java.util.LinkedList` and other collections-framework structures are not used.

---

## 👥 Team Members & Work Distribution

| Name | Phase 1 | Phase 2 |
|------|---------|---------|
| Abdulwahab AlShaarawi | Ride Management | Ride & Timeline |
| Rayan Al Quwayi | Rider Management | Rider line |
| Yousef Farhan | Driver & Time Services | Driver & Time line |

### Phase 1 (LinkedList)

**Abdulwahab AlShaarawi — Ride Management**
- **Files:** `LinkedList.java`, `Ride.java`, `PrivateRide.java`, `SharedRide.java`, `RideList.java`
- **Methods:** `schedulePrivateRide`, `scheduleSharedRide`, `searchRidesByPickupLocation`, `searchRidesByRiderName`, `getSharedRideParticipants`, `getAllRidesAlphabetically`
- **Menu options:** 8 – 12
- **Extra:** empty `RideSharingSystem.java` stubs

**Rayan Al Quwayi — Rider Management**
- **Files:** `Person.java`, `Rider.java`, `RiderList.java`
- **Methods:** `addRider`, `searchRiderById`, `searchRiderByEmail`, `searchRidersByName`, `searchRidersByHomeCity`, `getAllRiders`, `removeRider`, `loadRidersFromCSV`
- **Menu options:** 1 – 4 and Exit (0)
- **Extra:** master report compilation and cover page

**Yousef Farhan — Driver & Time Services**
- **Files:** `DateTime.java`, `Driver.java`, `DriverList.java`
- **Methods:** `addDriver`, `searchDriverById`, `searchDriverByVehiclePlate`, `searchDriversByVehicleType`, `getAllDrivers`, `removeDriver`, `loadDriversFromCSV`, `loadRidesFromCSV`
- **Menu options:** 5 – 7
- **Extra:** autoloading all 3 CSV files at startup

### Phase 2 (BST)

**Abdulwahab AlShaarawi — Ride & Timeline**
- **Files:** `BST.java`, `BSTNode.java`, `Ride.java`, `PrivateRide.java`, `SharedRide.java`
- **Indexes:** rides by ID, by pickup location, by pickup time
- **Methods:** `schedulePrivateRide`, `scheduleSharedRide`, `cancelRide`, `searchRidesByPickupLocation`, `searchRidesByRiderName`, `getSharedRideParticipants`, `getAllRidesAlphabetically`, `searchRidesByPickupTimeRange`
- **Menu options:** 4, 8, 10, 11
- **Extra:** the empty `RideSharingSystem.java` with the nine indexes, and two helper methods inside the BST for everyone to use
- **Report:** Question 1 for his methods and for the BST methods

**Rayan Al Quwayi — Rider line**
- **Files:** `Person.java`, `Rider.java`
- **Indexes:** riders by ID, by name, by home city
- **Methods:** `loadRidersFromCSV`, `addRider`, `searchRiderById`, `searchRidersByName`, `searchRidersByHomeCity`, `getAllRiders`, `removeRider`, `nbKeyCompRiderById`
- **Menu options:** the menu structure, 1, 2, 3, 7, 12, and Exit (0)
- **Report:** Question 1 for his methods, Question 2, report compilation, cover page, and class diagram

**Yousef Farhan — Driver & Time line**
- **Files:** `DateTime.java`, `TimeSlot.java`, `Driver.java`
- **Indexes:** drivers by ID, by vehicle plate, by vehicle type
- **Methods:** `loadDriversFromCSV`, `loadRidesFromCSV`, `addDriver`, `searchDriverById`, `searchDriversByVehicleType`, `getAllDrivers`, `removeDriver`, `findAvailableDrivers`, `indexSize`, `indexHeight`
- **Menu options:** 5, 6, 9
- **Extra:** loading the three CSV files at startup and printing how many records were loaded from each
- **Report:** Question 1 for his methods, Question 3, and Question 4

---

## 📋 Program Menu

### Phase 1 (12 options + exit)

```
1.  List all riders
2.  Search riders by home city
3.  Search riders by name
4.  Add a rider
5.  List all drivers
6.  Search drivers by vehicle type
7.  Add a driver
8.  List all rides alphabetically
9.  Search rides by pickup location
10. Search rides by rider name
11. List participants of a shared ride
12. Add a ride (private or shared)
0.  Exit
```

### Phase 2

```
========== Ride-Sharing System ==========
1.  List all riders
2.  Search for a rider by ID
3.  Search for riders by home city
4.  List all rides alphabetically by pickup location
5.  Show the schedule of a rider or a driver
6.  Show the size and height of each index
7.  Add a rider
8.  List the rides in a pickup-time range
9.  Find available drivers for a time slot
10. Add a ride
11. Cancel a ride
12. Remove a rider
0.  Exit
```

| Phase 2 options | Owner |
|-----------------|-------|
| 1, 2, 3, 7, 12, 0 | Rayan Al Quwayi |
| 4, 8, 10, 11 | Abdulwahab AlShaarawi |
| 5, 6, 9 | Yousef Farhan |

---

## 📝 Notes

- Open the CSV files with Notepad or VS Code only — **do not open and save them in Excel** (it strips leading zeros from phone numbers).

---

## 📄 Report

Both phases come with a step-by-step complexity analysis (statement / S/E / Freq / Total tables). The full reports are in the repository; below is a summary.

### Phase 1 — Complexity Analysis (LinkedList)

**Notation:** n = rides in the system, R = riders, D = drivers, p = maximum participants in one shared ride, k = rider IDs of one shared ride, m = lines in the CSV being loaded.

**Counting convention:** every statement counts as one step; creating an object, a getter/setter call, and a string operation (`equals`, `substring`, `indexOf`, `parseInt`) count as one step each. When a statement calls another method, that method's cost is added to the S/E column. `Main` (the menu) is not analysed.

| Class: method | f (worst case) | Big-O |
|---------------|----------------|-------|
| LinkedList: `empty`, `last`, `full`, `findFirst`, `findNext`, `retrieve`, `update` | 1 | O(1) |
| LinkedList: `insert` | 5 | O(1) |
| LinkedList: `remove` | 2n + 2 | O(n) |
| SharedRide: `hasRider` | 3p + 1 | O(p) |
| SharedRide: `addParticipant` | 3p + 8 | O(p) |
| SharedRide: `removeParticipantById` | 5p + 4 | O(p) |
| RideList: `addRide` | 4n + 9 | O(n) |
| RideList: `removeRideById` | 6n + 4 | O(n) |
| RideList: `findByPickupLocation` | 10n + 3 | O(n) |
| RideList: `findByRiderName` | ≤ 4np + 15n + 3 | O(n·p) |
| RideSharingSystem: `riderIsBusy` | 3np + 6n + 3 | O(n·p) |
| RideSharingSystem: `driverIsBusy` | 5n + 3 | O(n) |
| RideSharingSystem: `schedulePrivateRide` | f_R + f_D + 3np + 15n + 40 | O(R + D + n·p) |
| RideSharingSystem: `scheduleSharedRide` | f_D + k·f_R + 3knp + 6kn + (5k² + 39k)/2 + 9n + 34 | O(D + k·R + k·n·p + k²) |
| RideSharingSystem: `searchRidesByPickupLocation` | 10n + 4 | O(n) |
| RideSharingSystem: `searchRidesByRiderName` | ≤ 4np + 15n + 4 | O(n·p) |
| RideSharingSystem: `getAllRidesAlphabetically` | 1 | O(1) |
| RideSharingSystem: `getSharedRideParticipants` | 8np + 17n + 7 | O(n·p) |
| RideSharingSystem: `loadRidesFromCSV` | — | O(m·(D + k·R + k²) + m²·k·p) |
| Person / Rider / Driver / DateTime: constructors, getters, setters, `compareTo`, `toString` | 1 – 65 | O(1) |
| RiderList: `findById` | 3R + 3 | O(R) |
| RiderList: `add` | 8R + 11 | O(R) |
| RiderList: `findByName` / `findByEmail` / `findByHomeCity` | 11R + 4 / 7R + 3 / 13R + 4 | O(R) |
| RiderList: `removeById` / `removeByEmail` / `removeByName` / `removeByHomeCity` | 4R + 2 / 8R + 2 / 8R + 3 / 10R + 3 | O(R) |
| RiderList: `getAll` | 7R + 4 | O(R) |
| RideSharingSystem: `addRider`, `searchRider…`, `getAllRiders` | 3R + 4 … 13R + 5 | O(R) |
| RideSharingSystem: `removeRider` | ≤ 7R + 6n² + 8np + 27n + 11 | O(R + n² + n·p) |
| RideSharingSystem: `loadRidersFromCSV` | 4m² + 60m + 5 | O(m²) |
| DriverList: `add` | 6D + 8 | O(D) |
| DriverList: `findById` / `findByVehiclePlate` | 4D + 2 | O(D) |
| DriverList: `findByName` / `findByVehicleType` | 9D + 3 | O(D) |
| DriverList: `getAll` / `size` | 8D + 3 / 4D + 3 | O(D) |
| DriverList: `removeById` / `removeByVehiclePlate` | 6D + 3 | O(D) |
| DriverList: `removeByName` / `removeByVehicleType` | (D² + 13D + 8)/2 | O(D²) |
| RideSharingSystem: `addDriver`, `searchDriver…`, `getAllDrivers` | 4D + 3 … 10D + 12 | O(D) |
| RideSharingSystem: `removeDriver` | ≤ 10D + 6n² + 18n + 13 | O(D + n²) |
| RideSharingSystem: `loadDriversFromCSV` | 5m² + 85m + 5 | O(m²) |

### Phase 2 — Complexity Analysis (BST)

**Notation:** n = riders, m = drivers, r = rides, h = height of the tree being searched, k = results returned, p = riders of the ride being scheduled or cancelled, d = distinct rider names, y = distinct home cities. Worst case: a BST may be degenerate (a chain), so h = s for a tree with s keys; when balanced, h = O(log s).

**1.1 BST methods**

| Method | T | Big-O |
|--------|---|-------|
| `empty`, `size`, `retrieve` | 1 | O(1) |
| `findKey` | 6h + 5 | O(h) |
| `insert` | 6h + 13 | O(h) |
| `removeKey` | ≤ 6h + 20 | O(h) |
| `inOrder` | 6n + 5 | O(n) |
| `height` | 6n + 3 | O(n) |
| `nbKeyComp` | 6h + 4 | O(h) |
| `rangeSearch` | ≤ 20h + 11k + 5 | O(h + k) |

**1.2 – 1.5 System methods, Phase 1 vs. Phase 2**

| Method | Phase 1 | Phase 2 (worst) | Phase 2 (balanced) |
|--------|---------|-----------------|--------------------|
| `loadRidersFromCSV` | O(n²) | O(n²) | O(n log n) |
| `loadDriversFromCSV` | O(m²) | O(m²) | O(m log m) |
| `loadRidesFromCSV` | r × Phase 1 scheduling | O(r(m + p(n + r))) | O(r(log m + p(log n + log r))) |
| `addRider` | O(n) | O(n) | O(log n) |
| `searchRiderById` | O(n) | O(n) | O(log n) |
| `searchRidersByName` | O(n) | O(n) | O(log d + k) |
| `searchRidersByHomeCity` | O(n) | O(n) | O(log y + k) |
| `getAllRiders` | O(n) | O(n) | O(n) |
| `removeRider` | O(n + rP + sr) | O(n + s(p + r)) | O(log n + s(log p + log r)) |
| `addDriver` | O(m) | O(m) | O(log m) |
| `searchDriverById` | O(m) | O(m) | O(log m) |
| `searchDriversByVehicleType` | O(m) | O(m) | O(k) |
| `getAllDrivers` | O(m) | O(m) | O(m) |
| `removeDriver` | O(m + sr) | O(m + spr) | O(log m + sp log r) |
| `schedulePrivateRide` | O(n + m + rP) | O(n + m + r) | O(log n + log m + log r) |
| `scheduleSharedRide` | O(m + p(n + p + rP)) | O(m + p(n + r)) | O(log m + p(log n + log r + log p)) |
| `cancelRide` | not in Phase 1 | O(pr) | O(p log r) |
| `searchRidesByPickupLocation` | O(r) | O(r) | O(log r + k) |
| `searchRidesByRiderName` | O(rP) | O(n + sk) | O(log d + c + s log k) |
| `getSharedRideParticipants` | O(rP) | O(r) | O(log r + k) |
| `getAllRidesAlphabetically` | O(1) (list kept sorted; `addRide` paid O(r)) | O(r) | O(r) |
| `searchRidesByPickupTimeRange` | not in Phase 1 | O(r) | O(log r + k) |
| `findAvailableDrivers` | not in Phase 1 | O(mr) | O(t log r) |
| `nbKeyCompRiderById` | not in Phase 1 | O(n) | O(log n) |
| `indexSize` | not in Phase 1 | O(1) | O(1) |
| `indexHeight` | not in Phase 1 | O(index size) | O(index size) |

**Question 2 — BSTs inside BSTs**
- `searchRidersByName` searches the outer BST (keyed by name) and then traverses the inner BST (keyed by rider ID): **O(h_outer + k)**, i.e. O(d + k) ≤ O(n) in the worst case and O(log d + k) when balanced. Results come back already sorted by ID.
- Removing one rider from the name index costs **O(h_outer + h_inner)**: best case O(1), worst case O(d + k) ≤ O(n), balanced O(log d + log k).
- Replacing the inner BST with a LinkedList makes removal and ordered insertion O(k) instead of O(log k), and sorted output would need an extra sort. With k = 1024 riders sharing one name, a balanced inner BST needs about 10 steps instead of up to 1024. The advantage disappears when the inner BST degenerates, since the CSV IDs arrive in ascending order.

**Question 3 — Real tree shapes** (after loading the three CSV files; smallest height = ⌈log₂(s + 1)⌉)

| Index | size() | height() | Smallest height | Far from it? |
|-------|--------|----------|-----------------|--------------|
| RIDERS_BY_ID | 100 | 100 | 7 | Yes |
| RIDERS_BY_NAME | 96 | 13 | 7 | Moderately |
| RIDERS_BY_HOME_CITY | 28 | 11 | 5 | Moderately |
| DRIVERS_BY_ID | 30 | 30 | 5 | Yes |
| DRIVERS_BY_PLATE | 30 | 7 | 5 | No |
| DRIVERS_BY_VEHICLE_TYPE | 4 | 3 | 3 | No |
| RIDES_BY_ID | 40 | 40 | 6 | Yes |
| RIDES_BY_PICKUP_LOCATION | 24 | 11 | 5 | Moderately |
| RIDES_BY_PICKUP_TIME | 40 | 10 | 6 | Moderately |

- The ID indexes are chains because the CSV files list IDs in increasing order (and ride IDs are assigned 1, 2, 3, … in scheduling order).
- Rider-ID and driver-ID indexes can be balanced by inserting the middle element of the sorted data first, then recursively the middle of each half (height 7 for 100 riders, 5 for 30 drivers).
- The ride-ID index cannot be balanced the same way, because rides must be scheduled in file order and every new ride gets the largest ID. Keeping it balanced in general needs a self-balancing tree such as an AVL tree.

**Question 4 — Time slots as keys**
- `TimeSlot.compareTo` returns 0 when two slots overlap, so equality is not transitive (A overlaps B, B overlaps C, but A is before C), which breaks the `Comparable` contract.
- It is still correct for a schedule: a schedule never holds two overlapping slots (a ride is inserted only after `findKey(slot)` returns false), and between non-overlapping slots `compareTo` is a proper total order, so the BST property holds.
- `findKey(slot)` returns true if and only if some stored ride overlaps the slot: the search never leaves the subtree that contains an overlapping slot, so it must stop at one.
