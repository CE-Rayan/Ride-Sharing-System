package phase2_CSC212;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * The Ride-Sharing System (Phase 2). All data is stored in the nine BST
 * indexes of Section 2.3. Unique fields map a key to one object; fields that
 * can repeat map a key to an inner BST keyed by ID.
 */
public class RideSharingSystem implements IRideSharingSystem {

	// ---------------- riders
	private IBST<Integer, IRider> ridersById;
	private IBST<String, IBST<Integer, IRider>> ridersByName;
	private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

	// ---------------- drivers
	private IBST<Integer, IDriver> driversById;
	private IBST<String, IDriver> driversByPlate;
	private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

	// ---------------- rides
	private IBST<Integer, IRide> ridesById;
	private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
	private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

	// Next ride ID to assign; IDs are never reused
	private int nextRideId;

	public RideSharingSystem() {
		ridersById = new BST<Integer, IRider>();
		ridersByName = new BST<String, IBST<Integer, IRider>>();
		ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();

		driversById = new BST<Integer, IDriver>();
		driversByPlate = new BST<String, IDriver>();
		driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

		ridesById = new BST<Integer, IRide>();
		ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
		ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();

		nextRideId = 1;
	}

	// ================================================================
	// Helpers for non-unique-key indexes (BST inside BST), used by everyone
	// ================================================================

	// Adds obj under key: into the existing inner BST, or into a new one
	private static <K extends Comparable<K>, T> void addToMultiIndex(IBST<K, IBST<Integer, T>> index,
			K key, int id, T obj) {
		if (index.findKey(key)) {
			index.retrieve().insert(id, obj);
		} else {
			IBST<Integer, T> inner = new BST<Integer, T>();
			inner.insert(id, obj);
			index.insert(key, inner);
		}
	}

	// Removes the object with this id under key; removes the key if its inner BST becomes empty
	private static <K extends Comparable<K>, T> void removeFromMultiIndex(IBST<K, IBST<Integer, T>> index,
			K key, int id) {
		if (!index.findKey(key))
			return;

		IBST<Integer, T> inner = index.retrieve();
		inner.removeKey(id);
		if (inner.empty())
			index.removeKey(key);
	}

	// Appends every element of src to the end of dest
	private static <T> void appendAll(LinkedList<T> dest, LinkedList<T> src) {
		if (src.empty())
			return;

		src.findFirst();
		while (true) {
			dest.insert(src.retrieve());
			if (src.last())
				break;
			src.findNext();
		}
	}

	// ================================================================
	// Loading
	// ================================================================

	@Override
	public int loadRidersFromCSV(String ridersFilePath) {
		Scanner file;
		try {
			file = new Scanner(new File(ridersFilePath));
		} catch (FileNotFoundException e) {
			return -1;
		}

		int added = 0;
		while (file.hasNextLine()) {
			String line = file.nextLine().trim();
			if (line.isEmpty())
				continue;
			try {
				String[] parts = line.split(",");
				int id = Integer.parseInt(parts[0].trim());
				String name = parts[1].trim();
				String email = parts[2].trim();
				String phone = parts[3].trim();
				String city = parts[4].trim();
				if (addRider(new Rider(id, name, email, phone, city)))
					added++;
			} catch (RuntimeException e) {
			}
		}
		file.close();
		return added;
	}

	@Override
	public int loadDriversFromCSV(String driversFilePath) {
		Scanner file;
    try {
        file = new Scanner(new File(driversFilePath));
    } catch (FileNotFoundException e) {
        return -1;
    }
    int added = 0;
    while (file.hasNextLine()) {
        String line = file.nextLine().trim();
        if (line.isEmpty())
            continue;
        try {
            String[] parts = line.split(",");
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String phone = parts[2].trim();
            String plate = parts[3].trim();
            VehicleType type = VehicleType.valueOf(parts[4].trim());
            if (addDriver(new Driver(id, name, phone, plate, type)))
                added++;
        } catch (RuntimeException e) {
        }
    }
    file.close();
    return added;
	}

	// Line format: TYPE,pickup,MM/DD/YYYY HH:MM,MM/DD/YYYY HH:MM,dropoff,driverId,riderId;riderId;...
	@Override
	public int loadRidesFromCSV(String ridesFilePath) {
		Scanner file;
		try {
			file = new Scanner(new File(ridesFilePath));
		} catch (FileNotFoundException e) {
			return -1;
		}

		int loaded = 0;
		while (file.hasNextLine()) {
			String line = file.nextLine().trim();
			if (line.isEmpty())
				continue;

			try {
				String[] parts = line.split(",");
				String type = parts[0].trim();
				String pickup = parts[1].trim();
				ITimeSlot slot = new TimeSlot(parseDateTime(parts[2]), parseDateTime(parts[3]));
				String dropoff = parts[4].trim();
				int driverId = Integer.parseInt(parts[5].trim());

				String[] idTexts = parts[6].split(";");
				int[] riderIds = new int[idTexts.length];
				for (int i = 0; i < idTexts.length; i++)
					riderIds[i] = Integer.parseInt(idTexts[i].trim());

				int id;
				if (type.equalsIgnoreCase("PRIVATE") && riderIds.length == 1)
					id = schedulePrivateRide(pickup, dropoff, slot, riderIds[0], driverId);
				else if (type.equalsIgnoreCase("SHARED"))
					id = scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
				else
					id = -1;

				if (id != -1)
					loaded++;
			} catch (RuntimeException e) {
				// skip lines that cannot be parsed (bad numbers, missing fields, invalid slot)
			}
		}
		file.close();
		return loaded;
	}

	// Parses "MM/DD/YYYY HH:MM"
	private static IDateTime parseDateTime(String text) {
		String[] p = text.trim().split("[/ :]+");
		int month = Integer.parseInt(p[0]);
		int day = Integer.parseInt(p[1]);
		int year = Integer.parseInt(p[2]);
		int hour = Integer.parseInt(p[3]);
		int minute = Integer.parseInt(p[4]);
		return new DateTime(year, month, day, hour, minute);
	}

	// ================================================================
	// Riders (Rayan)
	// ================================================================

	@Override
	// Returns false if a rider with the same ID already exists.
	public boolean addRider(IRider rider) {
		if (rider == null) {
			return false;
		}
		if (ridersById.findKey(rider.getId())) {
			return false;
		}
		ridersById.insert(rider.getId(), rider);

		if (rider.getName() != null) {
			if (!ridersByName.findKey(rider.getName())) {
				BST<Integer, IRider> in = new BST<Integer, IRider>();
				in.insert(rider.getId(), rider);
				ridersByName.insert(rider.getName(), in);
			} else {
				ridersByName.retrieve().insert(rider.getId(), rider);
			}
		}
		if (rider.getHomeCity() != null) {
			if (!ridersByHomeCity.findKey(rider.getHomeCity())) {
				BST<Integer, IRider> in = new BST<Integer, IRider>();
				in.insert(rider.getId(), rider);
				ridersByHomeCity.insert(rider.getHomeCity(), in);
			} else {
				ridersByHomeCity.retrieve().insert(rider.getId(), rider);
			}
		}
		return true;
	}

	// Returns null if not found.
	public IRider searchRiderById(int riderId) {
		if (ridersById.findKey(riderId)) {
			return ridersById.retrieve();
		}
		return null;
	}

	// Riders whose full name exactly matches, sorted by ID.
	public LinkedList<IRider> searchRidersByName(String fullName) {
		if (fullName == null) {
			return new LinkedList<IRider>();
		}
		if (ridersByName.findKey(fullName)) {
			return ridersByName.retrieve().inOrder();
		}
		return new LinkedList<IRider>();
	}

	// Riders from the home city, sorted by ID.
	public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
		if (homeCity == null) {
			return new LinkedList<IRider>();
		}
		if (ridersByHomeCity.findKey(homeCity)) {
			return ridersByHomeCity.retrieve().inOrder();
		}
		return new LinkedList<IRider>();
	}

	// All riders, sorted by ID.
	public LinkedList<IRider> getAllRiders() {
		return ridersById.inOrder();
	}

	@Override
	public boolean removeRider(int riderId) {
		if (!ridersById.findKey(riderId))
			return false;
		IRider rider = ridersById.retrieve();

		LinkedList<IRide> rides = rider.getSchedule().inOrder();
		if (!rides.empty()) {
			rides.findFirst();
			while (true) {
				IRide ride = rides.retrieve();

				if (ride instanceof ISharedRide) {
					ISharedRide shared = (ISharedRide) ride;
					shared.removeParticipantById(riderId);
					rider.getSchedule().removeKey(shared.getTimeSlot());
					if (shared.isEmpty())
						cancelRide(shared.getRideId());
				} else {
					cancelRide(ride.getRideId());
				}

				if (rides.last())
					break;
				rides.findNext();
			}
		}

		ridersById.removeKey(riderId);
		removeFromIndex(ridersByName, rider.getName(), riderId);
		removeFromIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
		return true;
	}

	private static <K extends Comparable<K>, T> void removeFromIndex(
			IBST<K, IBST<Integer, T>> index, K key, int id) {
		if (key != null && index.findKey(key)) {
			IBST<Integer, T> inner = index.retrieve();
			inner.removeKey(id);
			if (inner.empty())
				index.removeKey(key);
		}
	}

	// ================================================================
	// Drivers (Youssef)
	// ================================================================

	@Override
	public boolean addDriver(IDriver driver) {
		if (driver==null)
		return false;
		if (driversById.findKey(driver.getId()))
			return false;
		if ( driversByPlate.findKey(driver.getVehiclePlate()))
			return false;
       driversById.insert( driver.getId(), driver );
	   driversByPlate.insert(driver.getVehiclePlate() , driver );
	addToMultiIndex(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
		return true;
	}
	@Override
	public IDriver searchDriverById(int driverId) {
    if ( driversById.findKey(driverId) )
        return driversById.retrieve();
    return null;
}
	@Override
	public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
		 if ( driversByVehicleType.findKey(vehicleType) )
        return driversByVehicleType.retrieve().inOrder();
    return new LinkedList<IDriver>();
	}

	@Override
	public LinkedList<IDriver> getAllDrivers() {
		return driversById.inOrder();
	}

	
	@Override
	public boolean removeDriver(int driverId) {
		 if ( !driversById.findKey(driverId) )
        return false;
        IDriver driver = driversById.retrieve();

    LinkedList<IRide> rides = driver.getSchedule().inOrder();
    if ( !rides.empty() ) {
        rides.findFirst();
        while (true) {
            deleteRide(rides.retrieve());           
            if ( rides.last() ) break;
            rides.findNext();
        }
    }

    driversById.removeKey(driverId);
    driversByPlate.removeKey( driver.getVehiclePlate());        
    removeFromMultiIndex(driversByVehicleType, driver.getVehicleType(), driverId);  
    return true;
	}

	@Override
	public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
    LinkedList<IDriver> result = new LinkedList<IDriver>();
    if (timeSlot == null || !driversByVehicleType.findKey(vehicleType))
        return result;
    LinkedList<IDriver> drivers = driversByVehicleType.retrieve().inOrder();
    if (drivers.empty())
        return result;
    drivers.findFirst();
    while (true) {
        IDriver d = drivers.retrieve();
        if (!d.getSchedule().findKey(timeSlot))
            result.insert(d);
        if (drivers.last())
            break;
        drivers.findNext();
    }
    return result;
}
	// ================================================================
	// Rides (Abdulwahhab)
	// ================================================================

	// Inserts the ride into the three ride indexes
	private void addRideToIndexes(IRide ride) {
		int id = ride.getRideId();
		ridesById.insert(id, ride);
		addToMultiIndex(ridesByPickupLocation, ride.getPickupLocation(), id, ride);
		addToMultiIndex(ridesByPickupTime, ride.getTimeSlot().getStart(), id, ride);
	}

	// Deletes the ride from the three ride indexes and from the schedules of its
	// driver and riders. Also used by removeRider and removeDriver.
	private void deleteRide(IRide ride) {
		int id = ride.getRideId();
		ITimeSlot slot = ride.getTimeSlot();

		ridesById.removeKey(id);
		removeFromMultiIndex(ridesByPickupLocation, ride.getPickupLocation(), id);
		removeFromMultiIndex(ridesByPickupTime, slot.getStart(), id);

		ride.getDriver().getSchedule().removeKey(slot);

		if (ride instanceof IPrivateRide) {
			((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
		} else if (ride instanceof ISharedRide) {
			LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
			if (!riders.empty()) {
				riders.findFirst();
				while (true) {
					riders.retrieve().getSchedule().removeKey(slot);
					if (riders.last())
						break;
					riders.findNext();
				}
			}
		}
	}

	@Override
	public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
			int riderId, int driverId) {
		if (pickupLocation == null || dropoffLocation == null || timeSlot == null)
			return -1;

		// rider and driver must exist
		if (!ridersById.findKey(riderId))
			return -1;
		IRider rider = ridersById.retrieve();

		if (!driversById.findKey(driverId))
			return -1;
		IDriver driver = driversById.retrieve();

		// conflict check: one search per schedule
		if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
			return -1;

		// all checks passed: create the ride and update everything
		int id = nextRideId++;
		IRide ride = new PrivateRide(id, pickupLocation, dropoffLocation, timeSlot, rider, driver);

		addRideToIndexes(ride);
		rider.getSchedule().insert(timeSlot, ride);
		driver.getSchedule().insert(timeSlot, ride);
		return id;
	}

	@Override
	public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
			int[] riderIds, int driverId) {
		if (pickupLocation == null || dropoffLocation == null || timeSlot == null)
			return -1;
		if (riderIds == null || riderIds.length < 2)
			return -1;

		// driver must exist and be free
		if (!driversById.findKey(driverId))
			return -1;
		IDriver driver = driversById.retrieve();
		if (driver.getSchedule().findKey(timeSlot))
			return -1;

		// check every rider before changing anything; a temporary BST rejects duplicate IDs
		IBST<Integer, IRider> checked = new BST<Integer, IRider>();
		for (int i = 0; i < riderIds.length; i++) {
			if (!ridersById.findKey(riderIds[i]))
				return -1;
			IRider rider = ridersById.retrieve();

			if (rider.getSchedule().findKey(timeSlot))
				return -1;
			if (!checked.insert(rider.getId(), rider))
				return -1; // duplicate ID
		}

		// all checks passed: create the ride and update everything
		int id = nextRideId++;
		ISharedRide ride = new SharedRide(id, pickupLocation, dropoffLocation, timeSlot, driver);

		LinkedList<IRider> riders = checked.inOrder();
		riders.findFirst();
		while (true) {
			IRider rider = riders.retrieve();
			ride.addParticipant(rider);
			rider.getSchedule().insert(timeSlot, ride);
			if (riders.last())
				break;
			riders.findNext();
		}

		addRideToIndexes(ride);
		driver.getSchedule().insert(timeSlot, ride);
		return id;
	}

	@Override
	public boolean cancelRide(int rideId) {
		if (!ridesById.findKey(rideId))
			return false;

		deleteRide(ridesById.retrieve());
		return true;
	}

	@Override
	public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
		if (pickupLocation == null || !ridesByPickupLocation.findKey(pickupLocation))
			return new LinkedList<IRide>();

		return ridesByPickupLocation.retrieve().inOrder();
	}

	@Override
	public LinkedList<IRide> searchRidesByRiderName(String riderName) {
		if (riderName == null || !ridersByName.findKey(riderName))
			return new LinkedList<IRide>();

		// temporary BST keyed by ride ID: keeps each ride once, sorted by ID
		IBST<Integer, IRide> found = new BST<Integer, IRide>();

		LinkedList<IRider> riders = ridersByName.retrieve().inOrder();
		riders.findFirst();
		while (true) {
			LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
			if (!rides.empty()) {
				rides.findFirst();
				while (true) {
					IRide ride = rides.retrieve();
					found.insert(ride.getRideId(), ride);
					if (rides.last())
						break;
					rides.findNext();
				}
			}
			if (riders.last())
				break;
			riders.findNext();
		}

		return found.inOrder();
	}

	@Override
	public LinkedList<IRider> getSharedRideParticipants(int rideId) {
		if (!ridesById.findKey(rideId))
			return new LinkedList<IRider>();

		IRide ride = ridesById.retrieve();
		if (!(ride instanceof ISharedRide))
			return new LinkedList<IRider>();

		return ((ISharedRide) ride).getParticipants();
	}

	// Outer BST in location order, each inner BST in ride-ID order
	@Override
	public LinkedList<IRide> getAllRidesAlphabetically() {
		LinkedList<IRide> result = new LinkedList<IRide>();
		LinkedList<IBST<Integer, IRide>> groups = ridesByPickupLocation.inOrder();

		if (!groups.empty()) {
			groups.findFirst();
			while (true) {
				appendAll(result, groups.retrieve().inOrder());
				if (groups.last())
					break;
				groups.findNext();
			}
		}
		return result;
	}

	// Outer BST in time order (only the needed part, by rangeSearch), each inner BST in ride-ID order
	@Override
	public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (from == null || to == null)
			return result;

		LinkedList<IBST<Integer, IRide>> groups = ridesByPickupTime.rangeSearch(from, to);

		if (!groups.empty()) {
			groups.findFirst();
			while (true) {
				appendAll(result, groups.retrieve().inOrder());
				if (groups.last())
					break;
				groups.findNext();
			}
		}
		return result;
	}

	// ================================================================
	// Tree statistics
	// ================================================================

	@Override
	public int nbKeyCompRiderById(int riderId) {
		return ridersById.nbKeyComp(riderId);
	}

	@Override
	public int indexSize(IndexName index) {
		switch (index) {
		case RIDERS_BY_ID:             return ridersById.size();
		case RIDERS_BY_NAME:           return ridersByName.size();
		case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.size();
		case DRIVERS_BY_ID:            return driversById.size();
		case DRIVERS_BY_PLATE:         return driversByPlate.size();
		case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.size();
		case RIDES_BY_ID:              return ridesById.size();
		case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.size();
		case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.size();
		default:                       return 0;
		}
	}

	@Override
	public int indexHeight(IndexName index) {
		switch (index) {
		case RIDERS_BY_ID:             return ridersById.height();
		case RIDERS_BY_NAME:           return ridersByName.height();
		case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.height();
		case DRIVERS_BY_ID:            return driversById.height();
		case DRIVERS_BY_PLATE:         return driversByPlate.height();
		case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.height();
		case RIDES_BY_ID:              return ridesById.height();
		case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.height();
		case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.height();
		default:                       return 0;
		}
	}
}
