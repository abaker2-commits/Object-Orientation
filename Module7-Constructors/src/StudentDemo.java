/**
 * Module 7 Assignment: Objects, Final Variables, and Constructors
 * CS 3700 Object Orientation
 *
 * StudentDemo holds the main method. It uses the Student constructor to create
 * three Student objects, each with a different number of courses, and then
 * calls printMe on each one.
 */
public class StudentDemo {

    public static void main(String[] args) {

        // ===== Object creation =====
        // Each "new Student(...)" call runs the constructor and returns a new object.

        // Student 1: two courses
        Student student1 = new Student(
            "Maria Lopez", 19, "mlopez@my.campus.edu", "(213) 555-0142", "Freshman",
            new String[] {"CS 1100 Intro to Programming", "MATH 1200 College Algebra"});

        // Student 2: four courses
        Student student2 = new Student(
            "James Carter", 24, "jcarter@my.campus.edu", "(310) 555-0187", "Junior",
            new String[] {"CS 3700 Object Orientation", "CS 3100 Data Structures",
                          "MATH 2300 Discrete Math", "ENG 2100 Technical Writing"});

        // Student 3: six courses (the maximum)
        Student student3 = new Student(
            "Aisha Thompson", 31, "athompson@my.campus.edu", "(818) 555-0123", "Senior",
            new String[] {"CS 4500 Software Engineering", "CS 4200 Databases",
                          "CS 4300 Operating Systems", "CS 4800 Capstone",
                          "BUS 3300 Project Management", "PHIL 3100 Ethics in Computing"});

        // ===== Print each student =====
        student1.printMe();
        student2.printMe();
        student3.printMe();
    }
}
