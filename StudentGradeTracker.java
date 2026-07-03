import java.util.ArrayList;
import java.util.Scanner;

class Student {
    String name;
    double grade;

    Student(String name, double grade) {
        this.name = name;
        this.grade = grade;
    }
}

public class StudentGradeTracker {

    static ArrayList<Student> students = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            System.out.println("\n===== STUDENT GRADE TRACKER =====");
            System.out.println("1. Add Student Grade");
            System.out.println("2. View Summary Report");
            System.out.println("3. View Average, Highest, Lowest");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    showSummary();
                    break;
                case 3:
                    showStatistics();
                    break;
                case 4:
                    System.out.println("Exiting program. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 4);

        sc.close();
    }

    // Add a new student record
    static void addStudent() {
        sc.nextLine(); // clear buffer
        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        System.out.print("Enter grade (0-100): ");
        double grade = sc.nextDouble();

        // Basic validation
        if (grade < 0 || grade > 100) {
            System.out.println("Invalid grade! Must be between 0 and 100.");
            return;
        }

        students.add(new Student(name, grade));
        System.out.println("Student added successfully!");
    }

    // Display all students with their grades
    static void showSummary() {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.println("\n----- SUMMARY REPORT -----");
        System.out.printf("%-20s %-10s%n", "Name", "Grade");
        System.out.println("---------------------------");

        for (Student s : students) {
            System.out.printf("%-20s %-10.2f%n", s.name, s.grade);
        }
    }

    // Calculate and display average, highest, lowest
    static void showStatistics() {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        double sum = 0;
        double highest = students.get(0).grade;
        double lowest = students.get(0).grade;
        String topStudent = students.get(0).name;
        String bottomStudent = students.get(0).name;

        for (Student s : students) {
            sum += s.grade;

            if (s.grade > highest) {
                highest = s.grade;
                topStudent = s.name;
            }

            if (s.grade < lowest) {
                lowest = s.grade;
                bottomStudent = s.name;
            }
        }

        double average = sum / students.size();

        System.out.println("\n----- STATISTICS -----");
        System.out.printf("Average Grade : %.2f%n", average);
        System.out.printf("Highest Grade : %.2f (%s)%n", highest, topStudent);
        System.out.printf("Lowest Grade  : %.2f (%s)%n", lowest, bottomStudent);
    }
}
