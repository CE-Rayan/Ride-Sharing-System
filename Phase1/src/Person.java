package proj;

public abstract class Person implements IPerson{
	private final int id;
	private String name;
	private String phoneNum;
	private LinkedList<IRide> rideHistory;
	public Person(int id, String name, String phoneNum) {
		this.id = id;
		this.name = name;
		 this.setPhoneNumber(phoneNum);
		this.rideHistory = new LinkedList<IRide>() ;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setPhoneNumber(String phoneNum) {                 
		if (phoneNum == null || phoneNum.length() != 10)
            throw new IllegalArgumentException("the phone must have exactly 10 digits");
        for (int i = 0; i < 10; i++) {
            char c = phoneNum.charAt(i);
            if (c < '0' || c > '9')
                throw new IllegalArgumentException("the phone must have digits only");
        }
        this.phoneNum = phoneNum;
	}

	public void setRideHistory(LinkedList<IRide> rideHistory) {
		this.rideHistory = rideHistory;
	}
	public int getId() {
		return id;
	}
	public String getName() {
		return name;
	}
	public String getPhoneNumber() {
		return phoneNum;
	}
	public LinkedList<IRide> getRideHistory() {
		return rideHistory;
	}

	public  abstract String toString();
	
	
	
	

}
