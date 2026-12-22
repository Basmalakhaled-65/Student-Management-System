package studentmanagement.models;

/**
 * Base class for every course. Each course has a weekly time slot (day, from-hour, to-hour, room).
 *
 * PROTOTYPE PATTERN: a course can copy itself with copy(). The copy has the same concrete type
 * (Core / Elective / Lab) and the same data, so a new course is created from an existing one
 * without calling a constructor or a factory.
 */
public abstract class Course implements java.io.Serializable, Cloneable {
    /** Teaching days shown in the GUI and in the timetable. */
    public static final String[] DAYS = {"Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"};

    private String code;
    private String title;
    private int creditHours;
    private String day = DAYS[0];
    private int startHour = 8;     // 24-hour clock, e.g. 8 = 08:00
    private int endHour = 10;
    private String room = "";

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }
    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }
    public int getStartHour() { return startHour; }
    public void setStartHour(int startHour) { this.startHour = startHour; }
    public int getEndHour() { return endHour; }
    public void setEndHour(int endHour) { this.endHour = endHour; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    /** PROTOTYPE PATTERN: returns an independent copy of this course (same type, same data). */
    public Course copy() {
        try {
            return (Course) super.clone();   // all fields are Strings/ints, so a shallow copy is a full copy
        } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);    // cannot happen: this class implements Cloneable
        }
    }

    /** Core / Elective / Lab. */
    public abstract String getCourseType();

    /** Text such as "Saturday 10:00-12:00 @ A101". */
    public String getSchedule() {
        return day + " " + String.format("%02d:00-%02d:00", startHour, endHour)
                + (room == null || room.isEmpty() ? "" : " @ " + room);
    }

    /** True if both courses are on the same day and their hours overlap. */
    public boolean conflictsWith(Course other) {
        return day.equals(other.day) && startHour < other.endHour && other.startHour < endHour;
    }

    @Override
    public String toString() {
        return code + " - " + title + " [" + getCourseType() + ", " + creditHours + " hrs] " + getSchedule();
    }
}
