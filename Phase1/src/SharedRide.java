package proj;

public class SharedRide extends Ride implements ISharedRide {

	private LinkedList<IRider> participants;

	public SharedRide(String pickupLocation, IDateTime pickupTime, IDateTime dropoffTime,
			String dropoffLocation, IDriver driver) {
		super(pickupLocation, pickupTime, dropoffTime, dropoffLocation, driver);
		participants = new LinkedList<IRider>();
	}

	@Override
	public LinkedList<IRider> getParticipants() {
		return participants;
	}

	@Override
	public boolean isEmpty() {
		return participants.empty();
	}

	@Override
	public boolean hasRider(int riderId) {
		if (participants.empty())
			return false;

		participants.findFirst();
		while (!participants.last()) {
			if (participants.retrieve().getId() == riderId)
				return true;
			participants.findNext();
		}
		// last participant
		return participants.retrieve().getId() == riderId;
	}

	@Override
	public boolean addParticipant(IRider rider) {
		if (rider == null || hasRider(rider.getId()))
			return false;

		participants.insert(rider);
		return true;
	}

	@Override
	public boolean removeParticipantById(int riderId) {
		if (participants.empty())
			return false;

		participants.findFirst();
		while (!participants.last()) {
			if (participants.retrieve().getId() == riderId) {
				participants.remove();
				return true;
			}
			participants.findNext();
		}
		// last participant
		if (participants.retrieve().getId() == riderId) {
			participants.remove();
			return true;
		}
		return false;
	}

	@Override
	public String toString() {
		String names = "";

		if (!participants.empty()) {
			participants.findFirst();
			while (!participants.last()) {
				names += participants.retrieve().getName() + ", ";
				participants.findNext();
			}
			names += participants.retrieve().getName(); // last participant
		}

		return "[SHARED] " + super.toString() + " | Riders: " + names;
	}
}
