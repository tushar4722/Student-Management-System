import java.io.*;
import java.util.*;

/**
 * StudentManager class handles all CRUD operations and file persistence
 * Uses ArrayList for storing students and HashMap for fast searching
 */
public class StudentManager {
    private List<Student> students;
    private Map<Integer, Student> studentMap;
    private Map<String, List<Student>> nameMap;
    private static final String FILE_NAME = "students.dat";
    private int nextId;
    
    // Constructor
    public StudentManager() {
        students = new ArrayList<>();
        studentMap = new HashMap<>();
        nameMap = new HashMap<>();
        nextId = 1;
        loadFromFile();
    }
    
    /**
     * Add a new student to the system
     */
    public boolean addStudent(String name, String course, double marks) {
        if (name == null || name.trim().isEmpty() || 
            course == null || course.trim().isEmpty() || 
            marks < 0 || marks > 100) {
            return false;
        }
        
        Student student = new Student(nextId++, name.trim(), course.trim(), marks);
        students.add(student);
        studentMap.put(student.getId(), student);
        
        // Add to name map for searching by name
        String lowerName = name.toLowerCase().trim();
        nameMap.computeIfAbsent(lowerName, k -> new ArrayList<>()).add(student);
        
        return true;
    }
    
    /**
     * View all students
     */
    public List<Student> viewStudents() {
        return new ArrayList<>(students);
    }
    
    /**
     * Search student by ID
     */
    public Student searchStudentById(int id) {
        return studentMap.get(id);
    }
    
    /**
     * Search students by name (partial match)
     */
    public List<Student> searchStudentByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String searchName = name.toLowerCase().trim();
        List<Student> results = new ArrayList<>();
        
        for (Student student : students) {
            if (student.getName().toLowerCase().contains(searchName)) {
                results.add(student);
            }
        }
        
        return results;
    }
    
    /**
     * Update student information
     */
    public boolean updateStudent(int id, String name, String course, double marks) {
        Student student = studentMap.get(id);
        if (student == null) {
            return false;
        }
        
        if (name == null || name.trim().isEmpty() || 
            course == null || course.trim().isEmpty() || 
            marks < 0 || marks > 100) {
            return false;
        }
        
        // Remove from name map
        String oldName = student.getName().toLowerCase();
        List<Student> nameList = nameMap.get(oldName);
        if (nameList != null) {
            nameList.remove(student);
            if (nameList.isEmpty()) {
                nameMap.remove(oldName);
            }
        }
        
        // Update student information
        student.setName(name.trim());
        student.setCourse(course.trim());
        student.setMarks(marks);
        
        // Add to name map with new name
        String newName = name.toLowerCase().trim();
        nameMap.computeIfAbsent(newName, k -> new ArrayList<>()).add(student);
        
        return true;
    }
    
    /**
     * Delete student by ID
     */
    public boolean deleteStudent(int id) {
        Student student = studentMap.remove(id);
        if (student == null) {
            return false;
        }
        
        students.remove(student);
        
        // Remove from name map
        String name = student.getName().toLowerCase();
        List<Student> nameList = nameMap.get(name);
        if (nameList != null) {
            nameList.remove(student);
            if (nameList.isEmpty()) {
                nameMap.remove(name);
            }
        }
        
        return true;
    }
    
    /**
     * Save students to file using ObjectOutputStream
     */
    public boolean saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(students);
            oos.writeObject(nextId);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving to file: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load students from file using ObjectInputStream
     */
    @SuppressWarnings("unchecked")
    public boolean loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return true; // No file to load, that's okay
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            students = (List<Student>) ois.readObject();
            nextId = (Integer) ois.readObject();
            
            // Rebuild maps
            studentMap.clear();
            nameMap.clear();
            
            for (Student student : students) {
                studentMap.put(student.getId(), student);
                String name = student.getName().toLowerCase();
                nameMap.computeIfAbsent(name, k -> new ArrayList<>()).add(student);
            }
            
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading from file: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get total number of students
     */
    public int getStudentCount() {
        return students.size();
    }
    
    /**
     * Check if student exists by ID
     */
    public boolean studentExists(int id) {
        return studentMap.containsKey(id);
    }
    
    /**
     * Get all student IDs
     */
    public Set<Integer> getAllStudentIds() {
        return new HashSet<>(studentMap.keySet());
    }

    /**
     * Export students to a CSV file with header: id,name,course,marks
     */
    public boolean exportToCsv(String csvPath) {
        File file = new File(csvPath);
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            writer.println("id,name,course,marks");
            for (Student s : students) {
                String safeName = s.getName().replace("\"", "\"\"");
                String safeCourse = s.getCourse().replace("\"", "\"\"");
                // Quote fields to be safe; commas/newlines are uncommon but handled
                writer.printf("%d,\"%s\",\"%s\",%.2f%n", s.getId(), safeName, safeCourse, s.getMarks());
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Import students from a CSV file. Supports header either with or without id.
     * If clearExisting is true, current data is cleared before import.
     * For rows lacking id, new IDs are assigned. Marks must be numeric.
     */
    public boolean importFromCsv(String csvPath, boolean clearExisting) {
        File file = new File(csvPath);
        if (!file.exists()) {
            System.err.println("CSV file does not exist: " + csvPath);
            return false;
        }

        if (clearExisting) {
            students.clear();
            studentMap.clear();
            nameMap.clear();
            nextId = 1;
        }

        int imported = 0;
        int skipped = 0;
        int total = 0;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String header = br.readLine();
            boolean hasHeader = false;
            int idIdx = -1, nameIdx = -1, courseIdx = -1, marksIdx = -1;
            if (header != null) {
                String lower = header.toLowerCase(Locale.ROOT);
                if (lower.contains("name") && lower.contains("course")) {
                    hasHeader = true;
                    String[] cols = splitCsvLine(header);
                    for (int i = 0; i < cols.length; i++) {
                        String c = cols[i].trim().toLowerCase(Locale.ROOT);
                        if (c.equals("id")) idIdx = i;
                        if (c.equals("name")) nameIdx = i;
                        if (c.equals("course")) courseIdx = i;
                        if (c.equals("marks") || c.equals("score") || c.equals("grade")) marksIdx = i;
                    }
                } else {
                    // No header; treat this as first data row
                    // Push back by processing after loop initialization
                    br.reset();
                }
            }

            // If we used readLine, mark/reset won't work unless marked; restart stream if needed
        } catch (IOException e) {
            // Fallback read without attempting to reset; read entire file lines
        }

        // Re-open and read all lines robustly
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
            if (lines.isEmpty()) return true;

            // Detect header again
            String first = lines.get(0);
            int idIdx = -1, nameIdx = -1, courseIdx = -1, marksIdx = -1;
            int start = 0;
            String low = first.toLowerCase(Locale.ROOT);
            if (low.contains("name") && low.contains("course")) {
                String[] cols = splitCsvLine(first);
                for (int i = 0; i < cols.length; i++) {
                    String c = cols[i].trim().toLowerCase(Locale.ROOT);
                    if (c.equals("id")) idIdx = i;
                    if (c.equals("name")) nameIdx = i;
                    if (c.equals("course")) courseIdx = i;
                    if (c.equals("marks") || c.equals("score") || c.equals("grade")) marksIdx = i;
                }
                start = 1;
            } else {
                // Assume default order without header: name,course,marks OR id,name,course,marks
                // We'll autodetect by number of columns in first row
            }

            for (int i = start; i < lines.size(); i++) {
                String row = lines.get(i);
                String[] cols = splitCsvLine(row);
                total++;
                if (cols.length < 3) { skipped++; continue; }

                Integer parsedId = null;
                String name;
                String course;
                Double marks;

                if (nameIdx >= 0) {
                    name = cols[nameIdx];
                    course = courseIdx >= 0 && courseIdx < cols.length ? cols[courseIdx] : "";
                    String marksStr = marksIdx >= 0 && marksIdx < cols.length ? cols[marksIdx] : "0";
                    try { marks = Double.parseDouble(marksStr); } catch (NumberFormatException ex) { skipped++; continue; }
                    if (idIdx >= 0 && idIdx < cols.length) {
                        try { parsedId = Integer.parseInt(cols[idIdx]); } catch (NumberFormatException ignored) {}
                    }
                } else {
                    // No header; try patterns
                    if (cols.length == 3) {
                        name = cols[0];
                        course = cols[1];
                        try { marks = Double.parseDouble(cols[2]); } catch (NumberFormatException ex) { skipped++; continue; }
                    } else {
                        // 4+ columns, assume id,name,course,marks
                        try { parsedId = Integer.parseInt(cols[0]); } catch (NumberFormatException ignored) {}
                        name = cols[1];
                        course = cols[2];
                        try { marks = Double.parseDouble(cols[3]); } catch (NumberFormatException ex) { skipped++; continue; }
                    }
                }

                // Validate fields
                if (name == null || name.trim().isEmpty() || course == null || course.trim().isEmpty()) {
                    skipped++;
                    continue;
                }
                if (marks < 0 || marks > 100) {
                    skipped++;
                    continue;
                }

                // When importing, prefer creating via addStudent to maintain maps and nextId
                if (parsedId != null && parsedId > 0) {
                    // Try to preserve ID only if there is no collision
                    if (!studentMap.containsKey(parsedId)) {
                        Student s = new Student(parsedId, name, course, marks);
                        students.add(s);
                        studentMap.put(parsedId, s);
                        String lowerName = name.toLowerCase().trim();
                        nameMap.computeIfAbsent(lowerName, k -> new ArrayList<>()).add(s);
                        if (parsedId >= nextId) nextId = parsedId + 1;
                    } else {
                        // Collision: fall back to auto-assign
                        addStudent(name, course, marks);
                    }
                } else {
                    addStudent(name, course, marks);
                }
                imported++;
            }

            System.out.println("Import summary: total=" + total + ", imported=" + imported + ", skipped=" + skipped);
            return true;
        } catch (IOException e) {
            System.err.println("Error importing CSV: " + e.getMessage());
            return false;
        }
    }

    // Basic CSV splitter handling quotes and commas
    private String[] splitCsvLine(String line) {
        List<String> cols = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    // Check for escaped quote
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    cols.add(cur.toString());
                    cur.setLength(0);
                } else {
                    cur.append(ch);
                }
            }
        }
        cols.add(cur.toString());
        return cols.toArray(new String[0]);
    }

    /**
     * Return students sorted by a field.
     */
    public List<Student> getStudentsSortedBy(String field, boolean ascending) {
        List<Student> copy = new ArrayList<>(students);
        Comparator<Student> comparator;
        String f = field.toLowerCase(Locale.ROOT);
        switch (f) {
            case "name":
                comparator = Comparator.comparing(s -> s.getName().toLowerCase(Locale.ROOT));
                break;
            case "marks":
                comparator = Comparator.comparingDouble(Student::getMarks);
                break;
            case "id":
            default:
                comparator = Comparator.comparingInt(Student::getId);
                break;
        }
        if (!ascending) comparator = comparator.reversed();
        copy.sort(comparator);
        return copy;
    }
}
