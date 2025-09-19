Student Management System (Java Console)

A simple console-based app demonstrating OOP, Collections, CRUD, and File Handling in core Java.

Features
- Add, View, Search (ID/Name), Update, Delete students
- In-memory storage with ArrayList/HashMap
- Save/Load using ObjectOutputStream/ObjectInputStream (students.dat)

Files
- Student.java: model (Serializable)
- StudentManager.java: CRUD + search + persistence
- Main.java: console menu (Scanner)

Build
- javac *.java

Run
- java Main

Notes
- Marks validated 0–100
- Plain ASCII console messages for Windows compatibility

CSV
- Export: menu option 9 → provide path, e.g. `students.csv`
- Import: menu option 10 → provide path; choose to clear existing data or append
  - Accepts header (id,name,course,marks) or rows without id
  - Sample files in `samples/`:
    - `samples/students_with_id.csv`
    - `samples/students_no_id.csv`
    - `samples/students_invalid_rows.csv` (demonstrates validation)
  - Import prints a summary: `total`, `imported`, `skipped`

Sorting
- Menu option 11 → choose sort by ID/Name/Marks (asc/desc)


