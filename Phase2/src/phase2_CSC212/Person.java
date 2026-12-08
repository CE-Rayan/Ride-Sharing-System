package phase2_CSC212;
// all the methods big O(1)
public abstract class Person implements IPerson{
	private final int id;
	private String name;
	private String phoneNum;

	private IBST<ITimeSlot, IRide> schedule;
	public Person(int id, String name, String phoneNum) {
		this.id = id;
		this.name = name;
		 this.setPhoneNumber(phoneNum);
		
		this.schedule = new BST<ITimeSlot, IRide>();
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

	
	public int getId() {
		return id;
	}
	public String getName() {
		return name;
	}
	public String getPhoneNumber() {
		return phoneNum;
	}


    public void setSchedule(IBST<ITimeSlot, IRide> schedule) {
        this.schedule = schedule;
    }
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

	public   String toString() {
		return "Id: " + id + " -- Name: " +name+ " -- Phone Numeber: " + phoneNum;
	}
	
}
