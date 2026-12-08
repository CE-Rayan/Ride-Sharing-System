package proj;

public class Driver extends Person implements IDriver   {

	   private String vehiclePlate;
	private VehicleType vehicleType;

	   public Driver(int id, String name, String phoneNumber, String vehiclePlate, VehicleType vehicleType) {
	        super(id, name, phoneNumber);
	        this.setVehiclePlate(vehiclePlate);
	        this.setVehicleType(vehicleType);
	    }

	    public String getVehiclePlate() { return vehiclePlate; }

	    public VehicleType getVehicleType() { return vehicleType; }

	    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

	    public void setVehiclePlate(String vehiclePlate) {
	        if (vehiclePlate == null || vehiclePlate.length() != 7)
	            throw new IllegalArgumentException("The plate must follow the format of exactly 3 uppercase letters followed by 4 digits (e.g., ABC1234)");
	        for (int i = 0; i < 3; i++) {
	            char letters = vehiclePlate.charAt(i);
	            if (letters < 'A' || letters > 'Z')
	                throw new IllegalArgumentException("the first 3 must be uppercase letters");
	        }
	        for (int i = 3; i < 7; i++) {
	           char numbers = vehiclePlate.charAt(i);
	           if (  numbers<'0' ||  numbers>'9')
	               throw new IllegalArgumentException("The Plate must consist of only 4 digits");
	        }
	           this.vehiclePlate=vehiclePlate;
	        }

	       public int compareTo(IDriver other) {
	         int d1=this.getId();
	         int d2= other.getId();

	             if (d1<d2) {
	             return -1;
	                }
	        if (d1>d2) {
	             return 1;
	                }

	       return 0; 
	    }


	   public String toString() {
	return "Driver# | " + getId() + " | " +getName() + " | " + getPhoneNumber() + " | " + vehiclePlate + " | " + vehicleType;
	   }

	   

	   
	}
