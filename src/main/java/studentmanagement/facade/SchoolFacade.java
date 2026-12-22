package studentmanagement.facade;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import studentmanagement.factories.*;
import studentmanagement.models.*;
import studentmanagement.observers.*;
import studentmanagement.singletons.*;

/**
 * FACADE PATTERN: the only class the GUI talks to. Hides factories, singletons,
 * strategies and observers behind a few simple methods. Also validates input and
 * saves the data after every change. The GUI reaches it through SchoolFacadeProxy (PROXY PATTERN).
 */
public class SchoolFacade implements SchoolService {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final CourseRegistrationSystem reg = CourseRegistrationSystem.getInstance();
    private final GradeProcessingSystem grades = GradeProcessingSystem.getInstance();

    public SchoolFacade(Consumer<String> uiNotify) {
        // Attach observers to both subjects: one writes the log file, one updates the screen.
        EventObserver log = new LogObserver();
        EventObserver ui = new UiObserver(uiNotify);
        reg.attach(log); reg.attach(ui);
        grades.attach(log); grades.attach(ui);
    }

    @Override public List<Student> getStudents() { return reg.getStudents(); }
    @Override public List<Course> getCourses() { return reg.getCourses(); }
    @Override public List<Enrollment> getEnrollments() { return reg.getEnrollments(); }

    /** Loads saved data. Returns false if nothing was saved before. */
    @Override public boolean load() { return reg.load(); }

    // ---------------- students ----------------
    private String validateStudent(String name, String email, Student ignore) {
        if (name == null || name.trim().isEmpty()) return "Please enter a name.";
        if (email == null || !EMAIL.matcher(email.trim()).matches()) return "Please enter a valid e-mail (name@example.com).";
        if (reg.isEmailTaken(email.trim(), ignore)) return "Another student already uses this e-mail.";
        return null;
    }

    /** Returns an error message, or null on success. */
    @Override public String addStudent(String type, String name, String email) {
        String err = validateStudent(name, email, null);
        if (err != null) return err;
        reg.addStudent(StudentFactory.create(type, reg.nextStudentId(), name.trim(), email.trim()));
        reg.save();
        return null;
    }

    @Override public String updateStudent(Student s, String name, String email) {
        String err = validateStudent(name, email, s);
        if (err != null) return err;
        reg.updateStudent(s, name.trim(), email.trim());
        reg.save();
        return null;
    }

    @Override public void removeStudent(Student s) { reg.removeStudent(s); reg.save(); }

    // ---------------- courses ----------------
    @Override public String addCourse(String type, String code, String title, int hours,
                            String day, int start, int end, String room) {
        if (code == null || code.trim().isEmpty() || title == null || title.trim().isEmpty())
            return "Please enter code and title.";
        if (end <= start) return "The end time must be after the start time.";
        String err = reg.addCourse(CourseFactory.create(type, code.trim(), title.trim(), hours,
                day, start, end, room == null ? "" : room.trim()));
        if (err == null) reg.save();
        return err;
    }

    @Override public String updateCourse(Course c, String title, int hours, String day, int start, int end, String room) {
        if (title == null || title.trim().isEmpty()) return "Please enter a title.";
        if (end <= start) return "The end time must be after the start time.";
        reg.updateCourse(c, title.trim(), hours, day, start, end, room == null ? "" : room.trim());
        reg.save();
        return null;
    }

    @Override public void removeCourse(Course c) { reg.removeCourse(c); reg.save(); }

    /** PROTOTYPE PATTERN in use: the new course is a copy of "source" with a different code. */
    @Override
    public String duplicateCourse(Course source, String newCode) {
        if (newCode == null || newCode.trim().isEmpty()) return "Please enter a code for the new course.";
        Course copy = source.copy();
        copy.setCode(newCode.trim());
        String err = reg.addCourse(copy);
        if (err == null) reg.save();
        return err;
    }

    // ---------------- registration & grades ----------------
    @Override public String register(Student s, Course c) {
        String err = reg.register(s, c);
        if (err == null) reg.save();
        return err;
    }

    @Override public void unregister(Enrollment e) { reg.unregister(e); reg.save(); }

    @Override public void setMarks(Enrollment e, double mid, double assign, double fin) {
        e.setMidterm(mid); e.setAssignments(assign); e.setFinalExam(fin);
        grades.process(e);
        reg.save();
    }

    // ---------------- transcript ----------------
    @Override public List<Enrollment> getEnrollmentsFor(Student s) {
        List<Enrollment> list = new ArrayList<>();
        for (Enrollment e : reg.getEnrollments()) if (e.getStudent() == s) list.add(e);
        return list;
    }

    @Override public double getGpa(Student s) { return grades.calculateGpa(getEnrollmentsFor(s)); }

    @Override public int getRegisteredHours(Student s) {
        int h = 0;
        for (Enrollment e : getEnrollmentsFor(s)) h += e.getCourse().getCreditHours();
        return h;
    }
}
