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
| Entry point | **Main** (menu and CSV loading) | **Main** (menu and CSV loading) |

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
