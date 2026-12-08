package proj;

public class DateTime implements IDateTime {

    private final int year;
    private final int month;
    private final int day;
    private final int hour;
    private final int minute;

    public DateTime(int year, int month, int day, int hour, int minute) {

        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;

    }

    public int getYear() {
        return year;

    }

    public int getMonth() {
        return month;

    }

    public int getDay() {
        return day;
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    private String digits(int x) {

        if (x < 10)
            return "0" + x;
        return "" + x;
    }

    public String format() {
        return digits(month) + "/" + digits(day) + "/" + year + " " + digits(hour) + ":" + digits(minute);
    }

    private int comp(int a, int b) {
        if (a > b)
            return 1;
        else if (a < b) {
            return -1;
        }
        return 0;

    }

    public int compareTo(IDateTime other) {

        int r = comp(this.year, other.getYear());
        if (r != 0)
            return r;
        r= comp(this.month,  other.getMonth());
       if (r != 0)
            return r;

        r= comp(this.day,other.getDay());
       if (r != 0)
            return r;

      r= comp(this.hour , other.getHour());
       if (r != 0)
            return r;

        r= comp(this.minute , other.getMinute());
       if (r != 0)
            return r;

       return 0;
    }
    
}
