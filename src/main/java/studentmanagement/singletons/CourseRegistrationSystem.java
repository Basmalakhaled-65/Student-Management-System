package studentmanagement.singletons;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import studentmanagement.models.*;
import studentmanagement.observers.Subject;

/**
 * SINGLETON PATTERN: single point that tracks students, courses and enrollments.
 * Also a Subject (OBSERVER PATTERN): notifies observers when something changes.
 * Data is saved to / loaded from the file data.ser so it survives closing the program.
 */
public final class CourseRegistrationSystem extends Subject {
    private static final CourseRegistrationSystem INSTANCE = new CourseRegistrationSystem();
    private static final String DATA_FILE = "data.ser";

    private final List<Student> students = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private int nextId = 1;

    private CourseRegistrationSystem() { }
    public static CourseRegistrationSystem getInstance() { return INSTANCE; }

    public List<Student> getStudents() { return students; }
    public List<Course> getCourses() { return courses; }
    public List<Enrollment> getEnrollments() { return enrollments; }
    public int nextStudentId() { return nextId++; }

    /** True if another student (not "ignore") already uses this e-mail. */
    public boolean isEmailTaken(String email, Student ignore) {
        for (Student s : students)
            if (s != ignore && s.getEmail().equalsIgnoreCase(email)) return true;
        return false;
    }

    // ---------------- students ----------------
    public void addStudent(Student s) {
        students.add(s);
        notifyObservers("Student added: " + s);
    }

    public void updateStudent(Student s, String name, String email) {
        s.setName(name); s.setEmail(email);
        notifyObservers("Student updated: " + s);
    }

    /** Removes a student together with all of his/her enrollments. */
    public void removeStudent(Student s) {
        enrollments.removeIf(e -> e.getStudent() == s);
        students.remove(s);
        notifyObservers("Student removed: " + s);
    }

    // ---------------- courses ----------------
    /** Returns an error message, or null if the course was added. */
    public String addCourse(Course c) {
        for (Course x : courses)
            if (x.getCode().equalsIgnoreCase(c.getCode())) return "A course with this code already exists.";
        courses.add(c);
        notifyObservers("Course added: " + c);
        return null;
    }

    public void updateCourse(Course c, String title, int hours, String day, int start, int end, String room) {
        c.setTitle(title); c.setCreditHours(hours);
        c.setDay(day); c.setStartHour(start); c.setEndHour(end); c.setRoom(room);
        notifyObservers("Course updated: " + c);
    }

    /** Removes a course together with all enrollments in it. */
    public void removeCourse(Course c) {
        enrollments.removeIf(e -> e.getCourse() == c);
        courses.remove(c);
        notifyObservers("Course removed: " + c);
    }

    // ---------------- registration ----------------
    /** Registers a student in a course. Returns an error message, or null on success. */
    public String register(Student s, Course c) {
        int used = 0;
        for (Enrollment e : enrollments) {
            if (e.getStudent() == s && e.getCourse() == c) return "Student is already registered in this course.";
            if (e.getStudent() == s) used += e.getCourse().getCreditHours();
        }
        // Timetable rule: a student cannot attend two courses at the same time.
        for (Enrollment e : enrollments)
            if (e.getStudent() == s && e.getCourse().conflictsWith(c))
                return "Schedule conflict with " + e.getCourse().getCode()
                        + " (" + e.getCourse().getSchedule() + ").";
        if (used + c.getCreditHours() > s.getMaxCreditHours())
            return "Credit limit exceeded (" + used + "+" + c.getCreditHours() + " > "
                    + s.getMaxCreditHours() + ") for a " + s.getStudentType() + " student.";
        enrollments.add(new Enrollment(s, c));
        notifyObservers(s.getName() + " registered in " + c.getCode());
        return null;
    }

    /** Cancels one registration (a student leaving a course). */
    public void unregister(Enrollment e) {
        enrollments.remove(e);
        notifyObservers(e.getStudent().getName() + " unregistered from " + e.getCourse().getCode());
    }

    // ---------------- persistence ----------------
    /** Writes all data to data.ser (Java serialization keeps object links intact). */
    public void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(new ArrayList<>(students));
            out.writeObject(new ArrayList<>(courses));
            out.writeObject(new ArrayList<>(enrollments));
            out.writeInt(nextId);
        } catch (IOException ex) {
            notifyObservers("Could not save data: " + ex.getMessage());
        }
    }

    /** Loads data from data.ser. Returns false if there is no saved file. */
    @SuppressWarnings("unchecked")
    public boolean load() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return false;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            List<Student> s = (List<Student>) in.readObject();
            List<Course> c = (List<Course>) in.readObject();
            List<Enrollment> e = (List<Enrollment>) in.readObject();
            int id = in.readInt();
            students.clear(); students.addAll(s);
            courses.clear(); courses.addAll(c);
            enrollments.clear(); enrollments.addAll(e);
            nextId = id;
            notifyObservers("Saved data loaded (" + students.size() + " students, " + courses.size() + " courses)");
            return true;
        } catch (IOException | ClassNotFoundException ex) {
            notifyObservers("Could not load saved data: " + ex.getMessage());
            return false;
        }
    }
}
