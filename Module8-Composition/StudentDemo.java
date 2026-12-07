/**
 * Module 8 Assignment: Composition, Static Variables, and Static Methods
 * CS 3700 Object Orientation
 *
 * Creates three Student objects with different course counts, prints each
 * with printMe, then shows the static student count.
 */
public class StudentDemo {

    public static void main(String[] args) {

        // Before any students exist, the count is 0
        Student.displayStudentCount();
        System.out.println();

        Student student1 = new Student(
            "Maria Lopez", new DateOfBirth(3, 14, 2007),
            "mlopez@my.campus.edu", "(213) 555-0142", "Freshman",
            new String[] {"CS 1100 Intro to Programming", "MATH 1200 College Algebra"});

        Student student2 = new Student(
            "James Carter", new DateOfBirth(9, 2, 2002),
            "jcarter@my.campus.edu", "(310) 555-0187", "Junior",
            new String[] {"CS 3700 Object Orientation", "CS 3100 Data Structures",
                          "MATH 2300 Discrete Math", "ENG 2100 Technical Writing"});

        Student student3 = new Student(
            "Aisha Thompson", new DateOfBirth(11, 21, 1995),
            "athompson@my.campus.edu", "(818) 555-0123", "Senior",
            new String[] {"CS 4500 Software Engineering", "CS 4200 Databases",
                          "CS 4300 Operating Systems", "CS 4800 Capstone",
                          "BUS 3300 Project Management", "PHIL 3100 Ethics in Computing"});

        student1.printMe();
        student2.printMe();
        student3.printMe();

        // Static method call through the class name, not an object
        Student.displayStudentCount();
    }
}
