package proj;

public class  DriverList implements IDriverList {

private LinkedList<IDriver> list;

public DriverList() {
    list = new LinkedList<IDriver>();
}

public boolean add(IDriver driver) {
    if (list.empty()) {
        list.insert(driver);
        return true;
    }

    int newId = driver.getId();
    list.findFirst();

    while (true) {
        int curId = list.retrieve().getId();

        if (curId == newId)                  
            return false;

        if (curId > newId) {                 
            IDriver bigger = list.retrieve();
            list.update(driver);           
            list.insert(bigger);           
            return true;
        }

        if (list.last())                 
            break;

        list.findNext();
    }
    list.insert(driver);
    return true;
}

public IDriver findById(int driverId){

  if(list.empty())
    return null;
        list.findFirst();
      while(true){
        if(list.retrieve().getId()==driverId)
          return list.retrieve();

        if(list.last())
          break;
        list.findNext();
      }
  return null;
}

    public  LinkedList<IDriver> findByName(String fullName) {
        
      LinkedList<IDriver> result = new LinkedList<IDriver>();
        
        if(list.empty())
    return result;
        list.findFirst();
      while(true){
        if(list.retrieve().getName().equals(fullName))
        result.insert(list.retrieve());

        if(list.last())
          break;
        list.findNext();
      }
  return result;

      }
public IDriver findByVehiclePlate(String vehiclePlate){

  if(list.empty())
    return null;
        list.findFirst();
      while(true){
        if(list.retrieve().getVehiclePlate().equals(vehiclePlate))
          return list.retrieve();

        if(list.last())
          break;
        list.findNext();
      }
  return null;
}

 public LinkedList<IDriver> findByVehicleType(VehicleType vehicleType){
         LinkedList<IDriver> result = new LinkedList<IDriver>();
        
        if(list.empty())
    return result;
        list.findFirst();
      while(true){
        if (list.retrieve().getVehicleType() == vehicleType)
    result.insert(list.retrieve());

        if(list.last())
          break;
        list.findNext();
      }
  return result;

 }

  public  LinkedList<IDriver> getAll() {
         LinkedList<IDriver> result = new LinkedList<IDriver>();
        
        if(list.empty())
    return result;
        list.findFirst();
      while(true){
        result.insert(list.retrieve());

        if(list.last())
          break;
        list.findNext();
      }
  return result;

  }

   public boolean removeById(int driverId) {
    if (list.empty())
        return false;
    list.findFirst();
    while (true) {
        if (list.retrieve().getId() == driverId) {
            list.remove();
            return true;       
        }
        if (list.last())
            break;
        list.findNext();
    }
    return false;    
}

    
      public boolean removeByVehiclePlate(String vehiclePlate) {

            if (list.empty())
        return false;
    list.findFirst();
    while (true) {
        if (list.retrieve().getVehiclePlate().equals(vehiclePlate)) {
            list.remove();
            return true;       
        }
        if (list.last())
            break;
        list.findNext();
    }
    return false;    

          
      }
        public int removeByName(String fullName) {
         int count = 0;
       if (list.empty())
        return count;

    list.findFirst();
    while (true) {
        if (list.retrieve().getName().equals(fullName)) {
            boolean wasLast = list.last();  
            list.remove();                   
            count++;
            if (wasLast)
                break;                        
            
        } else {
            if (list.last())
                break;
            list.findNext();
        }
    }
    return count;
}



       public int removeByVehicleType(VehicleType vehicleType){
            int count = 0;
    if (list.empty())
        return 0;

    list.findFirst();
    while (true) {
        if (list.retrieve().getVehicleType() == vehicleType) {   
            boolean wasLast = list.last();
            list.remove();
            count++;
            if (wasLast)
                break;
        } else {
            if (list.last())
                break;
            list.findNext();
        }
    }
    return count;
}

    public int size() { 
        
     int count=0;
        
         if (list.empty())
             
        return count;
        
        list.findFirst(); 
      while (true) {
       count++;
     
  if (list.last())
            break;
        list.findNext();
    }
    return count;    
        
    }


  
}

  

