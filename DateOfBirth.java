import java.time.LocalDate;
import java.time.Period;

public class DateOfBirth {

    private final int month;
    private final int day;
    private final int year;

    public DateOfBirth(int month, int day, int year) {
        // LocalDate throws an exception for impossible dates such as 2/30
        LocalDate.of(year, month, day);
        this.month = month;
        this.day = day;
        this.year = year;
    }

    public int getMonth() { return month; }
    public int getDay()   { return day; }
    public int getYear()  { return year; }

    // Works out the current age from the stored birth date
    public int getAge() {
        return Period.between(LocalDate.of(year, month, day), LocalDate.now()).getYears();
    }

    // Formats the date as MM/DD/YYYY
    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", month, day, year);
    }
}
