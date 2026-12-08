package proj;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
public class RideSharingSystem implements IRideSharingSystem{
	private IRiderList riders;
	private IDriverList drivers;
	private IRideList rides;

	public RideSharingSystem() {
		riders = new RiderList();
		drivers = new DriverList(); 
		rides = new RideList();
	}

	@Override
	public boolean loadRidersFromCSV(String ridersFilePath) {
		
		    try {
		        BufferedReader br = new BufferedReader(new FileReader(ridersFilePath));

		        String line = br.readLine();
		        

		        while (line != null) {
		        	if (line.length() == 0) {    
			            line = br.readLine();
			            continue;
			        }
		            int c1 = line.indexOf(',');
		            int c2 = line.indexOf(',', c1 + 1);
		            int c3 = line.indexOf(',', c2 + 1);
		            int c4 = line.indexOf(',', c3 + 1);

		            int id = Integer.parseInt(line.substring(0, c1));
		            String name = line.substring(c1 + 1, c2);
		            String email = line.substring(c2 + 1, c3);
		            String phone = line.substring(c3 + 1, c4);
		            String city = line.substring(c4 + 1);

		            Rider r = new Rider(id, name,phone,  email, city);
		            addRider(r);

		            line = br.readLine();
		        }

		        br.close();
		        return true;

		    } catch (Exception e) {
		        return false;
		    }
		}
	

	@Override
	public boolean loadDriversFromCSV(String driversFilePath) {
	 try {
        BufferedReader br = new BufferedReader(new FileReader(driversFilePath));
        String line = br.readLine();          
        while (line != null) {
            if (line.length() == 0) {         
                line = br.readLine();
                continue;
            }

            int c1 = line.indexOf(',');
            int c2 = line.indexOf(',', c1 + 1);
            int c3 = line.indexOf(',', c2 + 1);
            int c4 = line.indexOf(',', c3 + 1);

            int id = Integer.parseInt(line.substring(0, c1));
            String name  = line.substring(c1 + 1, c2);
            String phone = line.substring(c2 + 1, c3);
            String plate = line.substring(c3 + 1, c4);
            VehicleType type = VehicleType.valueOf(line.substring(c4 + 1));

            Driver d = new Driver(id, name, phone, plate, type);
            addDriver(d);

            line = br.readLine();              
        }

        br.close();
        return true;

    } catch (Exception e) {
        return false;
    }
	}

	@Override
	public boolean loadRidesFromCSV(String ridesFilePath) {
	  try {
        BufferedReader br = new BufferedReader(new FileReader(ridesFilePath));
        String line = br.readLine();

        while (line != null) {
            if (line.length() == 0) {
                line = br.readLine();
                continue;
            }

            int c1 = line.indexOf(',');
            int c2 = line.indexOf(',', c1 + 1);
            int c3 = line.indexOf(',', c2 + 1);
            int c4 = line.indexOf(',', c3 + 1);
            int c5 = line.indexOf(',', c4 + 1);
            int c6 = line.indexOf(',', c5 + 1);

            String type    = line.substring(0, c1);
            String pickup  = line.substring(c1 + 1, c2);
            String pStr    = line.substring(c2 + 1, c3);    
            String dStr    = line.substring(c3 + 1, c4);   
            String dropoff = line.substring(c4 + 1, c5);
            int driverId   = Integer.parseInt(line.substring(c5 + 1, c6));
            String riderStr = line.substring(c6 + 1);

           
            int ps1 = pStr.indexOf('/');
            int ps2 = pStr.indexOf('/', ps1 + 1);
            int psp = pStr.indexOf(' ');
            int pco = pStr.indexOf(':');
            IDateTime pTime = new DateTime(
                Integer.parseInt(pStr.substring(ps2 + 1, psp)),  
                Integer.parseInt(pStr.substring(0, ps1)),        
                Integer.parseInt(pStr.substring(ps1 + 1, ps2)),  
                Integer.parseInt(pStr.substring(psp + 1, pco)),   
                Integer.parseInt(pStr.substring(pco + 1)));       

            int ds1 = dStr.indexOf('/');
            int ds2 = dStr.indexOf('/', ds1 + 1);
            int dsp = dStr.indexOf(' ');
            int dco = dStr.indexOf(':');
            IDateTime dTime = new DateTime(
                Integer.parseInt(dStr.substring(ds2 + 1, dsp)),   
                Integer.parseInt(dStr.substring(0, ds1)),         
                Integer.parseInt(dStr.substring(ds1 + 1, ds2)),   
                Integer.parseInt(dStr.substring(dsp + 1, dco)),   
                Integer.parseInt(dStr.substring(dco + 1)));       

            if (type.equals("PRIVATE")) {
                int riderId = Integer.parseInt(riderStr);
                schedulePrivateRide(pickup, pTime, dTime, dropoff, riderId, driverId);
            } else {    
                int count = 1;
                for (int i = 0; i < riderStr.length(); i++)
                    if (riderStr.charAt(i) == ';')
                        count++;
                int[] riderIds = new int[count];
                int idx = 0, start = 0;
                for (int i = 0; i < riderStr.length(); i++) {
                    if (riderStr.charAt(i) == ';') {
                        riderIds[idx++] = Integer.parseInt(riderStr.substring(start, i));
                        start = i + 1;
                    }
                }
                riderIds[idx] = Integer.parseInt(riderStr.substring(start));
                scheduleSharedRide(pickup, pTime, dTime, dropoff, riderIds, driverId);
            }

            line = br.readLine();
        }

        br.close();
        return true;

    } catch (Exception e) {
        return false;
    }

	}

	@Override
	
	public boolean addRider(IRider rider) {
	
		return riders.add(rider);
	}

	@Override
	public IRider searchRiderById(int riderId) {
	
		return riders.findById(riderId);
	}

	@Override
	public IRider searchRiderByEmail(String email) {
	
		return riders.findByEmail(email);
	}

	@Override
	public LinkedList<IRider> searchRidersByName(String fullName) {
		
		return riders.findByName(fullName);
	}

	@Override
	public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
		return riders.findByHomeCity(homeCity);
	}

	@Override
	public LinkedList<IRider> getAllRiders() {
		return riders.getAll();
	}

	@Override
	public boolean removeRider(int riderId) {
	    if (riders.findById(riderId) == null)
	        return false;
	    riders.removeById(riderId);

	    LinkedList<Integer> toDelete = new LinkedList<Integer>();
	    LinkedList<IRide> all = rides.getAllAlphabetically();
	    if (!all.empty()) {
	        all.findFirst();
	        while (true) {
	            IRide ride = all.retrieve();
	            if (ride.hasRider(riderId)) {
	                if (ride instanceof ISharedRide) {
	                    ISharedRide shared = (ISharedRide) ride;
	                    shared.removeParticipantById(riderId);
	                    if (shared.isEmpty())
	                        toDelete.insert(ride.getRideId());
	                } else {
	                    toDelete.insert(ride.getRideId());
	                }
	            }
	            if (all.last())
	                break;
	            all.findNext();
	        }
	    }

	    if (!toDelete.empty()) {
	        toDelete.findFirst();
	        while (true) {
	            rides.removeRideById(toDelete.retrieve());
	            if (toDelete.last())
	                break;
	            toDelete.findNext();
	        }
	    }
	    return true;
	}

	@Override
	public boolean addDriver(IDriver driver) {
    if (drivers.findByVehiclePlate(driver.getVehiclePlate()) != null)
        return false;                  
    return drivers.add(driver);        
}

	@Override
	public IDriver searchDriverById(int driverId) {
	
	  return drivers.findById(driverId);
	}

	@Override
	public IDriver searchDriverByVehiclePlate(String vehiclePlate) {
		return drivers.findByVehiclePlate(vehiclePlate);
	}

	@Override
	public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
		return drivers.findByVehicleType(vehicleType);
	}

	@Override
	public LinkedList<IDriver> getAllDrivers() {
		return drivers.getAll();
	}

	@Override
	public boolean removeDriver(int driverId) {
		IDriver d = drivers.findById(driverId);
    if (d == null)
        return false;
		
		drivers.removeById(driverId);
		 LinkedList<Integer> toDelete = new LinkedList<Integer>();
    LinkedList<IRide> all = rides.getAllAlphabetically();
    if (!all.empty()) {
        all.findFirst();
        while (true) {
            IRide ride = all.retrieve();
            if (ride.getDriver() != null && ride.getDriver().getId() == driverId)
                toDelete.insert(ride.getRideId());
            if (all.last())
                break;
            all.findNext();
        }
    }
		if (!toDelete.empty()) {
        toDelete.findFirst();
        while (true) {
            rides.removeRideById(toDelete.retrieve());
            if (toDelete.last())
                break;
            toDelete.findNext();
        }
    }

    return true;
	}

	@Override
	public boolean schedulePrivateRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, int riderId, int driverId) {
		IRider rider = riders.findById(riderId);
		IDriver driver = drivers.findById(driverId);
		if (rider == null || driver == null)
			return false;
		if (!validTimes(pickupTime, dropoffTime))
			return false;
		if (riderIsBusy(riderId, pickupTime, dropoffTime) || driverIsBusy(driverId, pickupTime, dropoffTime))
			return false;

		IRide ride = new PrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver, rider);
		rides.addRide(ride);
		rider.getRideHistory().insert(ride);
		driver.getRideHistory().insert(ride);
		return true;
	}

	@Override
	public boolean scheduleSharedRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, int[] riderIds, int driverId) {
		IDriver driver = drivers.findById(driverId);
		if (driver == null || riderIds == null || riderIds.length == 0)
			return false;
		if (!validTimes(pickupTime, dropoffTime))
			return false;
		if (driverIsBusy(driverId, pickupTime, dropoffTime))
			return false;

		// check every rider before creating anything
		IRider[] list = new IRider[riderIds.length];
		for (int i = 0; i < riderIds.length; i++) {
			list[i] = riders.findById(riderIds[i]);
			if (list[i] == null)
				return false;
			for (int j = 0; j < i; j++)
				if (riderIds[j] == riderIds[i])
					return false;
			if (riderIsBusy(riderIds[i], pickupTime, dropoffTime))
				return false;
		}

		SharedRide ride = new SharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver);
		for (int i = 0; i < list.length; i++) {
			ride.addParticipant(list[i]);
			list[i].getRideHistory().insert(ride);
		}
		rides.addRide(ride);
		driver.getRideHistory().insert(ride);
		return true;
	}

	@Override
	public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
		return rides.findByPickupLocation(pickupLocation);
	}

	@Override
	public LinkedList<IRide> searchRidesByRiderName(String riderName) {
		return rides.findByRiderName(riderName);
	}

	@Override
	public LinkedList<IRider> getSharedRideParticipants(String pickupLocation) {
		LinkedList<IRider> result = new LinkedList<IRider>();
		LinkedList<IRide> found = rides.findByPickupLocation(pickupLocation);
		if (found.empty())
			return result;

		found.findFirst();
		while (true) {
			IRide ride = found.retrieve();
			if (ride instanceof ISharedRide) {
				LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
				if (!participants.empty()) {
					participants.findFirst();
					while (true) {
						result.insert(participants.retrieve());
						if (participants.last())
							break;
						participants.findNext();
					}
				}
			}
			if (found.last())
				break;
			found.findNext();
		}
		return result;
	}

	@Override
	public LinkedList<IRide> getAllRidesAlphabetically() {
		return rides.getAllAlphabetically();
	}

	private boolean validTimes(IDateTime pickupTime, IDateTime dropoffTime) {
		return pickupTime != null && dropoffTime != null && pickupTime.compareTo(dropoffTime) < 0;
	}

	// [pickup1, dropoff1] and [pickup2, dropoff2] overlap when pickup1 < dropoff2 and pickup2 < dropoff1
	private boolean overlaps(IDateTime pickup1, IDateTime dropoff1, IDateTime pickup2, IDateTime dropoff2) {
		return pickup1.compareTo(dropoff2) < 0 && pickup2.compareTo(dropoff1) < 0;
	}

	private boolean riderIsBusy(int riderId, IDateTime pickupTime, IDateTime dropoffTime) {
		LinkedList<IRide> all = rides.getAllAlphabetically();
		if (all.empty())
			return false;

		all.findFirst();
		while (true) {
			IRide ride = all.retrieve();
			if (ride.hasRider(riderId)
					&& overlaps(pickupTime, dropoffTime, ride.getPickupTime(), ride.getDropoffTime()))
				return true;
			if (all.last())
				return false;
			all.findNext();
		}
	}

	private boolean driverIsBusy(int driverId, IDateTime pickupTime, IDateTime dropoffTime) {
		LinkedList<IRide> all = rides.getAllAlphabetically();
		if (all.empty())
			return false;

		all.findFirst();
		while (true) {
			IRide ride = all.retrieve();
			if (ride.getDriver() != null && ride.getDriver().getId() == driverId
					&& overlaps(pickupTime, dropoffTime, ride.getPickupTime(), ride.getDropoffTime()))
				return true;
			if (all.last())
				return false;
			all.findNext();
		}
	}

}
