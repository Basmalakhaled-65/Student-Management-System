package studentmanagement.facade;

import java.util.List;
import studentmanagement.models.*;

/**
 * The operations the GUI needs. Implemented by the real SchoolFacade and by SchoolFacadeProxy
 * (PROXY PATTERN), so the GUI does not care which one it is talking to.
 */
public interface SchoolService {
    List<Student> getStudents();
    List<Course> getCourses();
    List<Enrollment> getEnrollments();
    boolean load();

    String addStudent(String type, String name, String email);
    String updateStudent(Student s, String name, String email);
    void removeStudent(Student s);

    String addCourse(String type, String code, String title, int hours,
                     String day, int start, int end, String room);
    String updateCourse(Course c, String title, int hours, String day, int start, int end, String room);
    void removeCourse(Course c);
    /** Creates a new course as a copy (Prototype) of an existing one. Returns an error message or null. */
    String duplicateCourse(Course source, String newCode);

    String register(Student s, Course c);
    void unregister(Enrollment e);
    void setMarks(Enrollment e, double mid, double assign, double fin);

    List<Enrollment> getEnrollmentsFor(Student s);
    double getGpa(Student s);
    int getRegisteredHours(Student s);
}
