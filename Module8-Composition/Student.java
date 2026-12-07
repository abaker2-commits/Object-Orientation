public class Student {

    public static final int MAX_COURSES = 6;

    // NEW: static counter shared by all Student objects
    private static int studentCount = 0;

    private final String name;
    private final DateOfBirth dateOfBirth;   // NEW: replaces int age
    private final String email;
    private final String phoneNumber;
    private final String stage;
    private final String[] courses;

    // NEW: constructor receives a DateOfBirth object
    public Student(String name, DateOfBirth dateOfBirth, String email,
                   String phoneNumber, String stage, String[] courses) {

        if (courses.length > MAX_COURSES) {
            throw new IllegalArgumentException(
                "A student can register for at most " + MAX_COURSES + " courses.");
        }

        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.stage = stage;

        this.courses = new String[MAX_COURSES];
        for (int i = 0; i < courses.length; i++) {
            this.courses[i] = courses[i];
        }

        // NEW: count this student once it is fully built
        studentCount++;
    }

    // NEW: static method that returns the total
    public static int getStudentCount() {
        return studentCount;
    }

    // NEW: static method that displays the total
    public static void displayStudentCount() {
        System.out.println("Total students created: " + studentCount);
    }

    public int getCourseCount() {
        int count = 0;
        for (String course : courses) {
            if (course != null) {
                count++;
            }
        }
        return count;
    }

    public void printMe() {
        System.out.println("==========================================");
        System.out.printf("%-14s %s%n", "Name:", name);
        System.out.printf("%-14s %s (Age %d)%n", "Date of Birth:", dateOfBirth, dateOfBirth.getAge());
        System.out.printf("%-14s %s%n", "Email:", email);
        System.out.printf("%-14s %s%n", "Phone:", phoneNumber);
        System.out.printf("%-14s %s%n", "Stage:", stage);
        System.out.printf("%-14s %d of %d%n", "Courses:", getCourseCount(), MAX_COURSES);

        int number = 1;
        for (String course : courses) {
            if (course != null) {
                System.out.printf("  %d. %s%n", number, course);
                number++;
            }
        }
        System.out.println("==========================================");
        System.out.println();
    }
}
