package proj;

import java.util.Scanner;

public class Main {

	private static Scanner input = new Scanner(System.in);
	private static IRideSharingSystem system = new RideSharingSystem();

	public static void main(String[] args) {
		system.loadRidersFromCSV("riders_100.csv");
		system.loadDriversFromCSV("drivers_30.csv");
		system.loadRidesFromCSV("rides_40.csv");

		int choice;
		do {
			printMenu();
			choice = readInt("Enter your choice: ");
			System.out.println();

			switch (choice) {
			case 1:
			    listAllRiders();
			    break;
			case 2:
			    searchRidersByHomeCity();
			    break;
			case 3:
			    searchRidersByName();
			    break;
			case 4:
			    addRider();
			    break;

			case 5: 
					
					listAllDrivers();
				break;
			case 6: 
					searchDriversByVehicleType();
				break;
			case 7: 
					 addDriver();
				break;
			case 8:
				listAllRides();
				break;
			case 9:
				searchRidesByPickupLocation();
				break;
			case 10:
				searchRidesByRiderName();
				break;
			case 11:
				listSharedRideParticipants();
				break;
			case 12:
				addRide();
				break;
			case 0:
				System.out.println("Goodbye!");
				break;
			default:
				System.out.println("Invalid choice, please try again.");
			}
			System.out.println();
		} while (choice != 0);
	}

	private static void printMenu() {
		System.out.println("========== Ride-Sharing System ==========");
		System.out.println("1. List all riders");
		System.out.println("2. Search for riders by home city");
		System.out.println("3. Search for riders by name");
		System.out.println("4. Add a rider");
		System.out.println("5. List all drivers");
		System.out.println("6. Search for drivers by vehicle type");
		System.out.println("7. Add a driver");
		System.out.println("8. List all rides alphabetically by pickup location");
		System.out.println("9. Search for rides by pickup location");
		System.out.println("10. Search for rides by rider name");
		System.out.println("11. List the participants of a shared ride by pickup location");
		System.out.println("12. Add a ride");
		System.out.println("0. Exit");
	}
	
	// ===================== Options 1 - 4 =====================
	

	private static void listAllRiders() {
	    printList(system.getAllRiders());
	}

	private static void searchRidersByHomeCity() {
	    String city = readLine("Home city: ");
	    printList(system.searchRidersByHomeCity(city));
	}

	private static void searchRidersByName() {
	    String name = readLine("Rider full name: ");
	    printList(system.searchRidersByName(name));
	}

	private static void addRider() {
	    int id = readInt("Rider ID: ");
	    String name = readLine("Name: ");
	    String email = readLine("Email: ");
	    String phonenumber = readLine("Phone number (10 digits): ");
	    String city = readLine("Home city: ");

	    try {
	        IRider rider = new Rider(id, name, email , phonenumber , city);
	        if (system.addRider(rider))
	            System.out.println("Rider added ");
	        else
	            System.out.println("failed to add the rider duplicate id or invalid data");
	    } catch (IllegalArgumentException e) {
	        System.out.println("failed to add the rider: " + e.getMessage());
	    }
	}

	// ===================== Options 5 - 7 =====================

	private static void listAllDrivers() {
    printList(system.getAllDrivers());
                                      }

	private static void searchDriversByVehicleType() {
    String typeStr = readLine("Vehicle type (SEDAN / LUXURY_SEDAN / SUV / VAN): ").toUpperCase();
    try {
        VehicleType type = VehicleType.valueOf(typeStr);
        printList(system.searchDriversByVehicleType(type));
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid vehicle type.");
    }
}


	private static void addDriver() {
    int id = readInt("Driver ID: ");
    String name = readLine("Name: ");
    String phone = readLine("Phone number (10 digits): ");
    String plate = readLine("Vehicle plate (e.g. ABC1234): ");
    String typeStr = readLine("Vehicle type (SEDAN / LUXURY_SEDAN / SUV / VAN): ").toUpperCase();

    try {
        VehicleType type = VehicleType.valueOf(typeStr);
        IDriver driver = new Driver(id, name, phone, plate, type);
        if (system.addDriver(driver))
            System.out.println("Driver added");
        else
            System.out.println("Failed to add the driver: duplicate ID or duplicate plate");
    } catch (IllegalArgumentException e) {
        System.out.println("Failed to add the driver: " + e.getMessage());
    }
}

	
	


	// ===================== Options 8 - 12 =====================

	private static void listAllRides() {
		printList(system.getAllRidesAlphabetically());
	}

	private static void searchRidesByPickupLocation() {
		String location = readLine("Pickup location: ");
		printList(system.searchRidesByPickupLocation(location));
	}

	private static void searchRidesByRiderName() {
		String name = readLine("Rider full name: ");
		printList(system.searchRidesByRiderName(name));
	}

	private static void listSharedRideParticipants() {
		String location = readLine("Pickup location of the shared ride: ");
		printList(system.getSharedRideParticipants(location));
	}

	private static void addRide() {
		String type = readLine("Private or shared ride? (P/S): ").toUpperCase();
		if (!type.equals("P") && !type.equals("S")) {
			System.out.println("Invalid ride type.");
			return;
		}

		String pickupLocation = readLine("Pickup location: ");
		IDateTime pickupTime = readDateTime("Pickup date/time (MM/DD/YYYY HH:MM): ");
		IDateTime dropoffTime = readDateTime("Drop-off date/time (MM/DD/YYYY HH:MM): ");
		if (pickupTime == null || dropoffTime == null) {
			System.out.println("Invalid date/time format.");
			return;
		}
		String dropoffLocation = readLine("Drop-off location: ");
		int driverId = readInt("Driver ID: ");

		boolean success;
		if (type.equals("P")) {
			int riderId = readInt("Rider ID: ");
			success = system.schedulePrivateRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation,
					riderId, driverId);
		} else {
			int count = readInt("Number of riders: ");
			if (count < 2) {
				System.out.println("A shared ride needs more than one rider.");
				return;
			}
			int[] riderIds = new int[count];
			for (int i = 0; i < count; i++)
				riderIds[i] = readInt("Rider ID #" + (i + 1) + ": ");
			success = system.scheduleSharedRide(pickupLocation, pickupTime, dropoffTime, dropoffLocation,
					riderIds, driverId);
		}

		if (success)
			System.out.println("Ride scheduled successfully.");
		else
			System.out.println("Failed to schedule the ride (check the IDs, the times, and schedule conflicts).");
	}

	// ===================== Shared helpers =====================

	private static <T> void printList(LinkedList<T> list) {
		if (list == null || list.empty()) {
			System.out.println("No results.");
			return;
		}

		list.findFirst();
		while (true) {
			System.out.println(list.retrieve());
			if (list.last())
				break;
			list.findNext();
		}
	}

	private static String readLine(String prompt) {
		System.out.print(prompt);
		return input.nextLine().trim();
	}

	private static int readInt(String prompt) {
		while (true) {
			String text = readLine(prompt);
			try {
				return Integer.parseInt(text);
			} catch (NumberFormatException e) {
				System.out.println("Please enter a whole number.");
			}
		}
	}

	// Reads "MM/DD/YYYY HH:MM"; returns null if the format or the values are invalid
	private static IDateTime readDateTime(String prompt) {
		String[] parts = readLine(prompt).split("[/ :]+");
		if (parts.length != 5)
			return null;

		try {
			int month = Integer.parseInt(parts[0]);
			int day = Integer.parseInt(parts[1]);
			int year = Integer.parseInt(parts[2]);
			int hour = Integer.parseInt(parts[3]);
			int minute = Integer.parseInt(parts[4]);
			return new DateTime(year, month, day, hour, minute);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
