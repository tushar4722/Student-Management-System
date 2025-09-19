import java.util.*;

/**
 * Main class for Student Management System
 * Provides console-based menu interface for all CRUD operations
 */
public class Main {
    private static StudentManager studentManager;
    private static Scanner scanner;
    
    public static void main(String[] args) {
        studentManager = new StudentManager();
        scanner = new Scanner(System.in);
        
        System.out.println("==========================================");
        System.out.println("    Welcome to Student Management System");
        System.out.println("==========================================");
        
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice (1-11): ");
            
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudent();
                    break;
                case 5:
                    deleteStudent();
                    break;
                case 6:
                    saveToFile();
                    break;
                case 7:
                    loadFromFile();
                    break;
                case 8:
                    running = false;
                    System.out.println("Thank you for using Student Management System!");
                    break;
                case 9:
                    exportCsv();
                    break;
                case 10:
                    importCsv();
                    break;
                case 11:
                    sortMenu();
                    break;
                default:
                    System.out.println("Invalid choice! Please enter a number between 1-11.");
            }
            
            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        
        scanner.close();
    }
    
    /**
     * Display the main menu
     */
    private static void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("                MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Student");
        System.out.println("5. Delete Student");
        System.out.println("6. Save to File");
        System.out.println("7. Load from File");
        System.out.println("8. Exit");
        System.out.println("9. Export to CSV");
        System.out.println("10. Import from CSV");
        System.out.println("11. View Sorted");
        System.out.println("=".repeat(50));
        System.out.println("Total Students: " + studentManager.getStudentCount());
    }
    
    /**
     * Add a new student
     */
    private static void addStudent() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        ADD NEW STUDENT");
        System.out.println("=".repeat(30));
        
        String name = getStringInput("Enter student name: ");
        String course = getStringInput("Enter course: ");
        double marks = getDoubleInput("Enter marks (0-100): ");
        
        if (studentManager.addStudent(name, course, marks)) {
            System.out.println("SUCCESS: Student added successfully!");
        } else {
            System.out.println("ERROR: Failed to add student. Please check your input.");
        }
    }
    
    /**
     * View all students
     */
    private static void viewStudents() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                    ALL STUDENTS");
        System.out.println("=".repeat(80));
        
        List<Student> students = studentManager.viewStudents();
        
        if (students.isEmpty()) {
            System.out.println("No students found in the system.");
        } else {
            System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Name", "Course", "Marks");
            System.out.println("-".repeat(80));
            
            for (Student student : students) {
                System.out.printf("%-5d %-20s %-15s %-10.2f%n", 
                    student.getId(), student.getName(), student.getCourse(), student.getMarks());
            }
        }
    }
    
    /**
     * Search for students
     */
    private static void searchStudent() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        SEARCH STUDENT");
        System.out.println("=".repeat(30));
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        
        int choice = getIntInput("Enter search option (1-2): ");
        
        switch (choice) {
            case 1:
                searchById();
                break;
            case 2:
                searchByName();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }
    
    /**
     * Search student by ID
     */
    private static void searchById() {
        int id = getIntInput("Enter student ID: ");
        Student student = studentManager.searchStudentById(id);
        
        if (student != null) {
            System.out.println("\nSUCCESS: Student found:");
            System.out.println(student);
        } else {
            System.out.println("ERROR: Student with ID " + id + " not found.");
        }
    }
    
    /**
     * Search students by name
     */
    private static void searchByName() {
        String name = getStringInput("Enter student name (partial match): ");
        List<Student> students = studentManager.searchStudentByName(name);
        
        if (students.isEmpty()) {
            System.out.println("ERROR: No students found with name containing: " + name);
        } else {
            System.out.println("\nSUCCESS: Found " + students.size() + " student(s):");
            System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Name", "Course", "Marks");
            System.out.println("-".repeat(80));
            
            for (Student student : students) {
                System.out.printf("%-5d %-20s %-15s %-10.2f%n", 
                    student.getId(), student.getName(), student.getCourse(), student.getMarks());
            }
        }
    }
    
    /**
     * Update student information
     */
    private static void updateStudent() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        UPDATE STUDENT");
        System.out.println("=".repeat(30));
        
        int id = getIntInput("Enter student ID to update: ");
        
        if (!studentManager.studentExists(id)) {
            System.out.println("ERROR: Student with ID " + id + " not found.");
            return;
        }
        
        Student currentStudent = studentManager.searchStudentById(id);
        System.out.println("Current student information:");
        System.out.println(currentStudent);
        
        System.out.println("\nEnter new information (press Enter to keep current value):");
        
        String name = getStringInput("Enter new name [" + currentStudent.getName() + "]: ");
        if (name.trim().isEmpty()) {
            name = currentStudent.getName();
        }
        
        String course = getStringInput("Enter new course [" + currentStudent.getCourse() + "]: ");
        if (course.trim().isEmpty()) {
            course = currentStudent.getCourse();
        }
        
        String marksInput = getStringInput("Enter new marks [" + currentStudent.getMarks() + "]: ");
        double marks;
        if (marksInput.trim().isEmpty()) {
            marks = currentStudent.getMarks();
        } else {
            try {
                marks = Double.parseDouble(marksInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid marks format. Keeping current value.");
                marks = currentStudent.getMarks();
            }
        }
        
        if (studentManager.updateStudent(id, name, course, marks)) {
            System.out.println("SUCCESS: Student updated successfully!");
        } else {
            System.out.println("ERROR: Failed to update student. Please check your input.");
        }
    }
    
    /**
     * Delete a student
     */
    private static void deleteStudent() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        DELETE STUDENT");
        System.out.println("=".repeat(30));
        
        int id = getIntInput("Enter student ID to delete: ");
        
        if (!studentManager.studentExists(id)) {
            System.out.println("ERROR: Student with ID " + id + " not found.");
            return;
        }
        
        Student student = studentManager.searchStudentById(id);
        System.out.println("Student to delete:");
        System.out.println(student);
        
        String confirm = getStringInput("Are you sure you want to delete this student? (yes/no): ");
        
        if (confirm.toLowerCase().equals("yes") || confirm.toLowerCase().equals("y")) {
            if (studentManager.deleteStudent(id)) {
                System.out.println("SUCCESS: Student deleted successfully!");
            } else {
                System.out.println("ERROR: Failed to delete student.");
            }
        } else {
            System.out.println("ERROR: Deletion cancelled.");
        }
    }
    
    /**
     * Save students to file
     */
    private static void saveToFile() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        SAVE TO FILE");
        System.out.println("=".repeat(30));
        
        if (studentManager.saveToFile()) {
            System.out.println("SUCCESS: Students saved to file successfully!");
        } else {
            System.out.println("ERROR: Failed to save students to file.");
        }
    }
    
    /**
     * Load students from file
     */
    private static void loadFromFile() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        LOAD FROM FILE");
        System.out.println("=".repeat(30));
        
        if (studentManager.loadFromFile()) {
            System.out.println("SUCCESS: Students loaded from file successfully!");
            System.out.println("Total students loaded: " + studentManager.getStudentCount());
        } else {
            System.out.println("ERROR: Failed to load students from file.");
        }
    }
    
    /**
     * Export to CSV
     */
    private static void exportCsv() {
        String path = getStringInput("Enter CSV path to export to (e.g., students.csv): ");
        if (path.trim().isEmpty()) {
            System.out.println("ERROR: Path cannot be empty.");
            return;
        }
        if (studentManager.exportToCsv(path.trim())) {
            System.out.println("SUCCESS: Exported to " + path);
        } else {
            System.out.println("ERROR: Export failed.");
        }
    }

    /**
     * Import from CSV
     */
    private static void importCsv() {
        String path = getStringInput("Enter CSV path to import from: ");
        if (path.trim().isEmpty()) {
            System.out.println("ERROR: Path cannot be empty.");
            return;
        }
        String clear = getStringInput("Clear existing data first? (yes/no): ");
        boolean clearExisting = clear.toLowerCase().startsWith("y");
        if (studentManager.importFromCsv(path.trim(), clearExisting)) {
            System.out.println("SUCCESS: Imported from " + path);
            System.out.println("Total students: " + studentManager.getStudentCount());
        } else {
            System.out.println("ERROR: Import failed.");
        }
    }

    /**
     * Sorting menu
     */
    private static void sortMenu() {
        System.out.println("\n" + "=".repeat(30));
        System.out.println("        VIEW SORTED");
        System.out.println("=".repeat(30));
        System.out.println("1. By ID (asc)");
        System.out.println("2. By ID (desc)");
        System.out.println("3. By Name (asc)");
        System.out.println("4. By Name (desc)");
        System.out.println("5. By Marks (asc)");
        System.out.println("6. By Marks (desc)");
        int choice = getIntInput("Choose option (1-6): ");

        String field;
        boolean asc;
        switch (choice) {
            case 2: field = "id"; asc = false; break;
            case 3: field = "name"; asc = true; break;
            case 4: field = "name"; asc = false; break;
            case 5: field = "marks"; asc = true; break;
            case 6: field = "marks"; asc = false; break;
            case 1:
            default: field = "id"; asc = true; break;
        }

        List<Student> sorted = studentManager.getStudentsSortedBy(field, asc);
        if (sorted.isEmpty()) {
            System.out.println("No students found in the system.");
        } else {
            System.out.printf("%-5s %-20s %-15s %-10s%n", "ID", "Name", "Course", "Marks");
            System.out.println("-".repeat(80));
            for (Student student : sorted) {
                System.out.printf("%-5d %-20s %-15s %-10.2f%n",
                    student.getId(), student.getName(), student.getCourse(), student.getMarks());
            }
        }
    }
    
    /**
     * Get integer input from user
     */
    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Invalid input! Please enter a valid number.");
            }
        }
    }
    
    /**
     * Get double input from user
     */
    private static double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value < 0 || value > 100) {
                    System.out.println("ERROR: Marks must be between 0 and 100!");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Invalid input! Please enter a valid number.");
            }
        }
    }
    
    /**
     * Get string input from user
     */
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
