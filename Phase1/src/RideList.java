package proj;

public class RideList implements IRideList {

	private LinkedList<IRide> rides;
	private int count;

	public RideList() {
		rides = new LinkedList<IRide>();
		count = 0;
	}

	@Override
	public int size() {
		return count;
	}

	@Override
	public LinkedList<IRide> getAllAlphabetically() {
		return rides;
	}

	@Override
	public boolean addRide(IRide ride) {
		if (ride == null)
			return false;

		if (rides.empty()) {
			rides.insert(ride);
			count++;
			return true;
		}

		rides.findFirst();
		while (true) {
			if (ride.compareTo(rides.retrieve()) < 0) {
				// new ride belongs before current: swap data, then re-insert the old one after it
				IRide old = rides.retrieve();
				rides.update(ride);
				rides.insert(old);
				count++;
				return true;
			}
			if (rides.last())
				break;
			rides.findNext();
		}

		rides.insert(ride);
		count++;
		return true;
	}

	@Override
	public boolean removeRideById(int rideId) {
		if (rides.empty())
			return false;

		rides.findFirst();
		while (true) {
			if (rides.retrieve().getRideId() == rideId) {
				rides.remove();
				count--;
				return true;
			}
			if (rides.last())
				return false;
			rides.findNext();
		}
	}

	@Override
	public LinkedList<IRide> findByPickupLocation(String pickupLocation) {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (rides.empty())
			return result;

		rides.findFirst();
		while (true) {
			IRide ride = rides.retrieve();
			if (ride.getPickupLocation().equals(pickupLocation))
				result.insert(ride);
			if (rides.last())
				break;
			rides.findNext();
		}
		return result;
	}

	@Override
	public LinkedList<IRide> findByRiderName(String riderFullName) {
		LinkedList<IRide> result = new LinkedList<IRide>();
		if (rides.empty())
			return result;

		rides.findFirst();
		while (true) {
			IRide ride = rides.retrieve();
			if (hasRiderNamed(ride, riderFullName))
				result.insert(ride);
			if (rides.last())
				break;
			rides.findNext();
		}
		return result;
	}

	private boolean hasRiderNamed(IRide ride, String fullName) {
		if (ride instanceof IPrivateRide) {
			IRider rider = ((IPrivateRide) ride).getRider();
			return rider != null && rider.getName().equals(fullName);
		}

		if (ride instanceof ISharedRide) {
			LinkedList<IRider> participants = ((ISharedRide) ride).getParticipants();
			if (participants.empty())
				return false;

			participants.findFirst();
			while (true) {
				if (participants.retrieve().getName().equals(fullName))
					return true;
				if (participants.last())
					return false;
				participants.findNext();
			}
		}

		return false;
	}
}
