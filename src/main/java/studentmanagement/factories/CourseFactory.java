package studentmanagement.factories;

import studentmanagement.models.*;

/** FACTORY PATTERN: creates the right Course subclass from a type name. */
public final class CourseFactory {
    public static final String[] TYPES = {"Core", "Elective", "Lab"};

    private CourseFactory() { }

    public static Course create(String type, String code, String title, int hours,
                                String day, int startHour, int endHour, String room) {
        Course c;
        switch (type) {
            case "Core":     c = new CoreCourse(); break;
            case "Elective": c = new ElectiveCourse(); break;
            case "Lab":      c = new LabCourse(); break;
            default: throw new IllegalArgumentException("Unknown course type: " + type);
        }
        c.setCode(code); c.setTitle(title); c.setCreditHours(hours);
        c.setDay(day); c.setStartHour(startHour); c.setEndHour(endHour); c.setRoom(room);
        return c;
    }
}
