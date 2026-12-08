package phase2_CSC212;
//all the methods big O(1)
public class Rider extends Person implements IRider{
private String email;
private String homeCity;
public Rider(int id, String name, String email, String phoneNum, String homeCity) {
	super(id, name, phoneNum);
	this.email = email;
	this.homeCity = homeCity;
}
@Override
public String getEmail() {
	return email;
}


@Override
public String getHomeCity() {
	return homeCity;
}


public int compareTo(IRider other) {
	
	if(this.getId() < other.getId()) {
		return -1;
	}
	if (this.getId() > other.getId()) {
		return 1;
	}
	else 
	 return 0;
	
}
@Override
public String toString() {
	return "Rider information:  Name: " + getName()+
			",  ID: "+getId()+
			",  Phone Number: "+getPhoneNumber()+
			", Email: "+ getEmail() + 
			", homeCity: " + getHomeCity() ;
}


}
