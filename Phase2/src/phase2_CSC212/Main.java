package phase2_CSC212;
import java.util.Scanner;

/**
 * Command-line menu of the Ride-Sharing System (Phase 2).
 * All input and output happens here; RideSharingSystem never prints.
 */
public class Main {

	private static Scanner input = new Scanner(System.in);
	private static IRideSharingSystem system = new RideSharingSystem();

	public static void main(String[] args) {
		System.out.println("Riders loaded: " + system.loadRidersFromCSV("riders_100.csv"));
		System.out.println("Drivers loaded: " + system.loadDriversFromCSV("drivers_30.csv"));
		System.out.println("Rides loaded: " + system.loadRidesFromCSV("rides_40.csv"));
		System.out.println();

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
				searchRiderById();
				break;
			case 3:
				searchRidersByHomeCity();
				break;
			case 4:
				listAllRidesAlphabetically();
				break;
			case 5: 
				showSchedule();
			break;
		case 6: 
				showIndexStats();
			break;

			case 7:
				addRider();
				break;
			case 8:
				searchRidesByPickupTimeRange();
				break;
			case 9:
					findAvailableDrivers();
				break;

			case 10:
				addRide();
				break;
			case 11:
				cancelRide();
				break;
			case 12:
				removeRider();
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
		System.out.println("2. Search for a rider by ID");
		System.out.println("3. Search for riders by home city");
		System.out.println("4. List all rides alphabetically by pickup location");
		System.out.println("5. Show the schedule of a rider or a driver");
		System.out.println("6. Show the size and height of each index");
		System.out.println("7. Add a rider");
		System.out.println("8. List the rides in a pickup-time range");
		System.out.println("9. Find available drivers for a time slot");
		System.out.println("10. Add a ride");
		System.out.println("11. Cancel a ride");
		System.out.println("12. Remove a rider");
		System.out.println("0. Exit");
	}
	// ===================== Options 1, 2, 3, 7, 12 =====================
		private static void listAllRiders() {
			printList(system.getAllRiders());
		}
		// Option 2
		private static void searchRiderById() {
			int riderId = readInt("Rider ID: ");
			IRider rider = system.searchRiderById(riderId);
			if (rider != null) {
				System.out.println(rider);
			} else {
				System.out.println("No rider with this ID.");
			}
			System.out.println("Key comparisons: " + system.nbKeyCompRiderById(riderId));
		}

		// Option 3
		private static void searchRidersByHomeCity() {
			String homeCity = readLine("Home city: ");
			printList(system.searchRidersByHomeCity(homeCity));
		}

		// Option 7
		private static void addRider() {
			int id = readInt("Rider ID: ");
			String name = readLine("Name: ");
			String email = readLine("Email: ");
			String phone = readLine("Phone number (10 digits): ");
			String homeCity = readLine("Home city: ");

			try {
				IRider rider = new Rider(id, name, email, phone, homeCity);
				if (system.addRider(rider)) {
					System.out.println("Rider added successfully.");
				} else {
					System.out.println("Failed to add rider (ID may already exist).");
				}
			} catch (IllegalArgumentException e) {
				System.out.println("Invalid rider data: " + e.getMessage());
			}
		}

		// Option 12
		private static void removeRider() {
			int riderId = readInt("Rider ID: ");
			if (system.removeRider(riderId)) {
				System.out.println("Rider #" + riderId + " removed successfully.");
			} else {
				System.out.println("No rider with this ID.");
			}
		}
		

	// ===================== Options 4, 8, 10, 11 =====================

	// Option 4
	private static void listAllRidesAlphabetically() {
		printList(system.getAllRidesAlphabetically());
	}

	// Option 8
	private static void searchRidesByPickupTimeRange() {
		IDateTime from = readDateTime("From (MM/DD/YYYY HH:MM): ");
		IDateTime to = readDateTime("To (MM/DD/YYYY HH:MM): ");
		if (from == null || to == null) {
			System.out.println("Invalid date/time format.");
			return;
		}
		printList(system.searchRidesByPickupTimeRange(from, to));
	}

	// Option 10
	private static void addRide() {
		String type = readLine("Private or shared ride? (P/S): ").toUpperCase();
		if (!type.equals("P") && !type.equals("S")) {
			System.out.println("Invalid ride type.");
			return;
		}

		String pickupLocation = readLine("Pickup location: ");
		String dropoffLocation = readLine("Drop-off location: ");
		IDateTime pickupTime = readDateTime("Pickup date/time (MM/DD/YYYY HH:MM): ");
		IDateTime dropoffTime = readDateTime("Drop-off date/time (MM/DD/YYYY HH:MM): ");
		if (pickupTime == null || dropoffTime == null) {
			System.out.println("Invalid date/time format.");
			return;
		}

		ITimeSlot slot;
		try {
			slot = new TimeSlot(pickupTime, dropoffTime);
		} catch (IllegalArgumentException e) {
			System.out.println("The pickup time must be before the drop-off time.");
			return;
		}

		int driverId = readInt("Driver ID: ");

		int rideId;
		if (type.equals("P")) {
			int riderId = readInt("Rider ID: ");
			rideId = system.schedulePrivateRide(pickupLocation, dropoffLocation, slot, riderId, driverId);
		} else {
			int count = readInt("Number of riders: ");
			if (count < 2) {
				System.out.println("A shared ride needs at least two riders.");
				return;
			}
			int[] riderIds = new int[count];
			for (int i = 0; i < count; i++)
				riderIds[i] = readInt("Rider ID #" + (i + 1) + ": ");
			rideId = system.scheduleSharedRide(pickupLocation, dropoffLocation, slot, riderIds, driverId);
		}

		if (rideId != -1)
			System.out.println("Ride scheduled successfully. Ride ID: " + rideId);
		else
			System.out.println("Failed to schedule the ride (check the IDs and schedule conflicts).");
	}

	// Option 11
	private static void cancelRide() {
		int rideId = readInt("Ride ID: ");
		if (system.cancelRide(rideId))
			System.out.println("Ride #" + rideId + " cancelled successfully.");
		else
			System.out.println("No ride with this ID.");
	}

	// ===================== Options 5, 6, 9 =====================

	private static void showSchedule() {
    String who = readLine("Rider or driver? (R/D): ").toUpperCase();
    int id = readInt("ID: ");
    IPerson p;
    if (who.equals("R"))
        p = system.searchRiderById(id);
    else if (who.equals("D"))
        p = system.searchDriverById(id);
    else {
        System.out.println("Invalid choice.");
        return;
    }
    if (p == null) {
        System.out.println("Not found.");
        return;
    }
    printList(p.getSchedule().inOrder());
}

private static void showIndexStats() {
    for (IndexName idx : IndexName.values())
        System.out.println(idx + " -> size = " + system.indexSize(idx)
                               + ", height = " + system.indexHeight(idx));
}

private static void findAvailableDrivers() {
    IDateTime from = readDateTime("From (MM/DD/YYYY HH:MM): ");
    IDateTime to = readDateTime("To (MM/DD/YYYY HH:MM): ");
    if (from == null || to == null) {
        System.out.println("Invalid date/time format.");
        return;
    }
    ITimeSlot slot;
    try {
        slot = new TimeSlot(from, to);
    } catch (IllegalArgumentException e) {
        System.out.println("The start must be before the end.");
        return;
    }
    String typeStr = readLine("Vehicle type (SEDAN / LUXURY_SEDAN / SUV / VAN): ").toUpperCase();
    try {
        VehicleType type = VehicleType.valueOf(typeStr);
        printList(system.findAvailableDrivers(slot, type));
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid vehicle type.");
    }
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
