package proj;

public class Rider extends Person implements IRider{
private String email;
private String homeCity;
public Rider(int id, String name, String email, String phoneNum , String homeCity) {
	super(id, name, phoneNum);
	this.email = email;
	this.homeCity = homeCity;
}
@Override
public String getEmail() {
	return email;
}
@Override
public void setEmail(String email) {
	this.email = email;
}
@Override
public String getHomeCity() {
	return homeCity;
}
@Override
public void setHomeCity(String homeCity) {
	this.homeCity = homeCity;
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
