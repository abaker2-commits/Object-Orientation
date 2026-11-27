/**
 * Module 7 Assignment: Objects, Final Variables, and Constructors
 * Andrea Baker | CS 3700 Object Orientation | Dr. Femi Ojo
 *
 * The Student class models one student. It stores the student's name, age,
 * email, phone number, stage, and up to six registered courses.
 */
public class Student {

    // ===== Constant (final variable) =====
    // A static final value is shared by every Student and can never change.
    // It sets the size limit for the courses array.
    public static final int MAX_COURSES = 6;

    // ===== Properties (instance variables) =====
    // Each field is private so outside code cannot change it directly (encapsulation).
    // They are final because the constructor sets them once and they never change after that.
    private final String name;
    private final int age;
    private final String email;
    private final String phoneNumber;
    private final String stage;        // e.g. Freshman, Sophomore, Junior, Senior
    private final String[] courses;    // array that holds up to six courses

    // ===== Constructor =====
    // Accepts every property as a parameter and initializes the new object.
    // Courses are passed as a String array, which may hold zero to six courses.
    public Student(String name, int age, String email, String phoneNumber,
                   String stage, String[] courses) {

        // Guard check: stop the program early if more than six courses are given.
        if (courses.length > MAX_COURSES) {
            throw new IllegalArgumentException(
                "A student can register for at most " + MAX_COURSES + " courses.");
        }

        // "this" refers to the object being built, so this.name is the field
        // and name is the parameter passed in.
        this.name = name;
        this.age = age;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.stage = stage;

        // Create the courses array at its full size of six, then copy in the
        // courses that were given. Unused slots stay null (empty).
        this.courses = new String[MAX_COURSES];
        for (int i = 0; i < courses.length; i++) {
            this.courses[i] = courses[i];
        }
    }

    // ===== Helper method =====
    // Counts how many of the six course slots are actually filled.
    public int getCourseCount() {
        int count = 0;
        for (String course : courses) {
            if (course != null) {
                count++;
            }
        }
        return count;
    }

    // ===== printMe method =====
    // Neatly prints all of the student's information, including registered courses.
    // printf with %-14s left-aligns each label in a 14-character column so values line up.
    public void printMe() {
        System.out.println("==========================================");
        System.out.printf("%-14s %s%n", "Name:", name);
        System.out.printf("%-14s %d%n", "Age:", age);
        System.out.printf("%-14s %s%n", "Email:", email);
        System.out.printf("%-14s %s%n", "Phone:", phoneNumber);
        System.out.printf("%-14s %s%n", "Stage:", stage);
        System.out.printf("%-14s %d of %d%n", "Courses:", getCourseCount(), MAX_COURSES);

        // Loop through the array and print only the filled course slots, numbered 1, 2, 3...
        int number = 1;
        for (String course : courses) {
            if (course != null) {
                System.out.printf("   %d. %s%n", number, course);
                number++;
            }
        }
        System.out.println("==========================================");
        System.out.println();
    }
}
