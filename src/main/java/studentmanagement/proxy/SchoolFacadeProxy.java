package studentmanagement.proxy;

import java.util.List;
import java.util.function.Consumer;
import studentmanagement.facade.SchoolFacade;
import studentmanagement.facade.SchoolService;
import studentmanagement.models.*;
import studentmanagement.singletons.Logger;

/**
 * PROXY PATTERN: stands in front of the real SchoolFacade and has the same interface.
 *  - Virtual proxy: the real SchoolFacade is only created the first time it is needed.
 *  - Logging proxy: every change request (add / edit / delete / register / marks) is written to the
 *    Logger, and so is every request that the real facade rejects (with the reason).
 * The GUI talks to this class and never creates SchoolFacade itself.
 */
public class SchoolFacadeProxy implements SchoolService {
    private final Consumer<String> uiNotify;
    private SchoolFacade real;                       // created lazily

    public SchoolFacadeProxy(Consumer<String> uiNotify) { this.uiNotify = uiNotify; }

    private SchoolFacade real() {
        if (real == null) {
            real = new SchoolFacade(uiNotify);
            Logger.getInstance().log("[Proxy] Real SchoolFacade created on first use");
        }
        return real;
    }

    /** Logs a request; if the real facade answered with an error text, logs that it was rejected. */
    private String audit(String operation, String error) {
        Logger.getInstance().log("[Proxy] " + operation + (error == null ? "" : " REJECTED: " + error));
        return error;
    }

    // ---------------- read-only calls: just pass through ----------------
    @Override public List<Student> getStudents() { return real().getStudents(); }
    @Override public List<Course> getCourses() { return real().getCourses(); }
    @Override public List<Enrollment> getEnrollments() { return real().getEnrollments(); }
    @Override public boolean load() { return real().load(); }
    @Override public List<Enrollment> getEnrollmentsFor(Student s) { return real().getEnrollmentsFor(s); }
    @Override public double getGpa(Student s) { return real().getGpa(s); }
    @Override public int getRegisteredHours(Student s) { return real().getRegisteredHours(s); }

    // ---------------- change requests: logged ----------------
    @Override public String addStudent(String type, String name, String email) {
        return audit("addStudent(" + type + ", " + name + ")", real().addStudent(type, name, email));
    }
    @Override public String updateStudent(Student s, String name, String email) {
        return audit("updateStudent(" + s.getId() + ")", real().updateStudent(s, name, email));
    }
    @Override public void removeStudent(Student s) {
        audit("removeStudent(" + s.getId() + ")", null);
        real().removeStudent(s);
    }
    @Override public String addCourse(String type, String code, String title, int hours,
                                      String day, int start, int end, String room) {
        return audit("addCourse(" + type + ", " + code + ")",
                real().addCourse(type, code, title, hours, day, start, end, room));
    }
    @Override public String updateCourse(Course c, String title, int hours, String day, int start, int end, String room) {
        return audit("updateCourse(" + c.getCode() + ")", real().updateCourse(c, title, hours, day, start, end, room));
    }
    @Override public void removeCourse(Course c) {
        audit("removeCourse(" + c.getCode() + ")", null);
        real().removeCourse(c);
    }
    @Override public String duplicateCourse(Course source, String newCode) {
        return audit("duplicateCourse(" + source.getCode() + " -> " + newCode + ")",
                real().duplicateCourse(source, newCode));
    }
    @Override public String register(Student s, Course c) {
        return audit("register(" + s.getId() + ", " + c.getCode() + ")", real().register(s, c));
    }
    @Override public void unregister(Enrollment e) {
        audit("unregister(" + e.getStudent().getId() + ", " + e.getCourse().getCode() + ")", null);
        real().unregister(e);
    }
    @Override public void setMarks(Enrollment e, double mid, double assign, double fin) {
        audit("setMarks(" + e.getStudent().getId() + ", " + e.getCourse().getCode() + ")", null);
        real().setMarks(e, mid, assign, fin);
    }
}
