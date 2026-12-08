package phase2_CSC212;
/**
 * A shared ride. Its participants are stored in a BST keyed by rider ID.
 */
public class SharedRide extends Ride implements ISharedRide {

	private IBST<Integer, IRider> participants;

	public SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
			IDriver driver) {
		super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
		participants = new BST<Integer, IRider>();
	}

	// Sorted by rider ID (in-order traversal)
	@Override
	public LinkedList<IRider> getParticipants() {
		return participants.inOrder();
	}

	@Override
	public boolean addParticipant(IRider rider) {
		if (rider == null)
			return false;
		return participants.insert(rider.getId(), rider);
	}

	@Override
	public boolean removeParticipantById(int riderId) {
		return participants.removeKey(riderId);
	}

	@Override
	public boolean isEmpty() {
		return participants.empty();
	}

	@Override
	public boolean hasRider(int riderId) {
		return participants.findKey(riderId);
	}

	@Override
	public String toString() {
		String names = "";
		LinkedList<IRider> list = participants.inOrder();

		if (!list.empty()) {
			list.findFirst();
			while (!list.last()) {
				names += list.retrieve().getName() + ", ";
				list.findNext();
			}
			names += list.retrieve().getName(); // last participant
		}

		return "[SHARED] " + super.toString() + " | Riders: " + names;
	}
}
