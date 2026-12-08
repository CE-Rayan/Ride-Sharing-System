package phase2_CSC212;
public class TimeSlot implements ITimeSlot {

  private final IDateTime Start ;
  private final IDateTime End ;


public TimeSlot (IDateTime Start, IDateTime End){
  if ( Start== null || End==null || Start.compareTo(End) >=0)
   throw new IllegalArgumentException("The End cannot come before the Start!");
  this.Start=Start;
  this.End=End;

}

public IDateTime getStart() {
return Start;
}

public IDateTime getEnd() {
return End;
}
  
public int compareTo(ITimeSlot other) {
  if(getEnd().compareTo(other.getStart()) <=0 )
    return -1;

  if(getStart().compareTo(other.getEnd()) >= 0 )
    return 1;

  return 0;
      
}
  @Override
public String toString() {
    return Start.format() + " -> " + End.format();
}
  
}
