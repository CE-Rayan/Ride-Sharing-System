package proj;

public class RiderList  implements IRiderList{
	Node<IRider> head;
	int size;
	public RiderList() {
		this.head =null;
		size = 0;
	}
	
	// sorting by ID from the lowest 0,1,2,3
	public boolean add(IRider rider) {
		if(rider == null) {
			return false;
			
		}
		if(findById(rider.getId())!= null) {// O(n)
			return false;
		}
		Node<IRider> newRider = new Node<>(rider);
		if(head == null || rider.compareTo(head.data)<0) {   
			newRider.next = head;
			head = newRider;
			size++;
			return true;
			
		}
		Node<IRider> p = head;
		while(p.next!= null && (rider.compareTo(p.next.data))>0) {  
			p=p.next;
		}
		newRider.next = p.next;
		p.next = newRider;
		size++;
		return true;
		
		
		
	}
	
	
	private boolean isMatch(IRider rider, String field, String searchTerm) { // O(1)
	    if (rider == null) return false;
	    
	    if (field.equalsIgnoreCase("name")) {
	        return rider.getName() != null && rider.getName().equalsIgnoreCase(searchTerm);
	    } else if (field.equalsIgnoreCase("email")) {
	        return rider.getEmail() != null && rider.getEmail().equalsIgnoreCase(searchTerm);
	    } else if (field.equalsIgnoreCase("homecity")) {
	        return rider.getHomeCity() != null && rider.getHomeCity().equalsIgnoreCase(searchTerm);
	    }
	    return false;
	}
	
	
   public IRider findById(int riderId) { // O(n)
	   Node<IRider> q = head;
	   while(q != null) {
		   if(q.data.getId() == riderId && q.data!= null ) {
			   return q.data;
		   }
		   q = q.next;
	   }
    	
	   return null;
    }

	

	public LinkedList<IRider> findByName(String fullName) { // O(n)
		LinkedList<IRider> result = new LinkedList<>();
		Node<IRider> p = head;
		while (p!= null) {
			if(isMatch(p.data,"name", fullName)) {
				result.insert(p.data);
				
			}
			p = p.next;
			
		}
		return result;
		
	 
	}

	public IRider findByEmail(String email) { // O(n)
		Node<IRider> p = head;
		while (p!= null) {
			if(isMatch(p.data,"email",email)) {
				return p.data;
				
			}
			p = p.next;
			
		}
		return null;
		
	}

	public LinkedList<IRider> findByHomeCity(String city) { // O(n)
		LinkedList<IRider> result = new LinkedList<>();
		Node<IRider> p = head;
		while (p!= null) {
			if(isMatch(p.data, "homecity", city)) {
				result.insert(p.data);
				
			}
			p = p.next;
			
		}
		return result;
		
	}
    public boolean removeById(int riderId) { // O(n)
    	if(head == null) {
    		return false;
    	}
    	if(head.data!= null&& head.data.getId() == riderId) {
    		head=head.next;
    		size--;
    		return true;
    	}
    	Node<IRider> p = head;
    	Node<IRider> after = p.next;
    	while (after!= null) {
    		if(after.data.getId() == riderId) {
    			p.next = after.next;
    			size--;
    			return true;
    			
    		}
    		p = after;
    		after= after.next;
    	}
    	return false;
    	
    }
    
    
    public boolean removeByEmail(String email) { // O(n)
    	if(head == null) {
    		return false;
    	}
    	if(head.data!= null&& isMatch(head.data, "email", email)) {
    		head=head.next;
    		size--;
    		return true;
    	}
    	Node<IRider> p = head;
    	Node<IRider> after = p.next;
    	while (after!= null) {
    		if(after.data!= null &&isMatch(after.data, "email", email)) {
    			p.next = after.next;
    			size--;
    			return true;
    		}
    		p = after;
    		after= after.next;
    	}
    	return false;
    }
    
    
   public int removeByName(String fullName) { // O(n)
	   int count = 0;
    	while(head!= null&&head.data!= null&& isMatch(head.data, "name", fullName)) {
    		head=head.next;
    		count++;
   
    	}
    	if(head != null) {
    	Node<IRider> p = head;
    	Node<IRider> after = p.next;
    	while (after!= null) {
    		if(after.data!= null &&isMatch(after.data, "name", fullName)) {
    			p.next = after.next;
    			after = p.next;
    			count++;
    			
    		}
    		else {
       			p = after;
       	   		after= after.next;
       		}
    	
    	}
    	}
    	size = size-count;
    	return count;
    
    }
   
   
   
   public int removeByHomeCity(String homeCity) { // O(n)
	   int count = 0;
   
   	while(head!= null&&head.data!= null&& isMatch(head.data, "homecity", homeCity)) {
   		head=head.next;
   		count++;
  
   	}
   	if(head != null) {
   	Node<IRider> p = head;
   	Node<IRider> after = p.next;
   	while (after!= null) {
   		if(after.data!= null &&isMatch(after.data, "homecity", homeCity)) {
   			p.next = after.next;
   			after = p.next;
   			count++;
   			
   		}
   		else {
   			p = after;
   	   		after= after.next;
   		}
   	}
   	}
   	size = size-count;
   	return count;
   
	   
   }
   
   public LinkedList<IRider> getAll(){ // O(n)
	   LinkedList<IRider> all = new LinkedList<IRider>();
	   Node<IRider> p = head;
	   while (p!= null) {
			   all.insert(p.data);
		   
		   p = p.next;
	   }
	   return all;
   }
   
   
   public int size() { // O(1)
	  return size;
   }
   

   
	
	

    
  
    }

