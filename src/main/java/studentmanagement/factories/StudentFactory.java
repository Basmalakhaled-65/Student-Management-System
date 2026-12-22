package studentmanagement.factories;

import studentmanagement.models.*;

/** FACTORY PATTERN: creates the right Student subclass from a type name. */
public final class StudentFactory {
    public static final String[] TYPES = {"Undergraduate", "Graduate", "Part-time"};

    private StudentFactory() { }

    public static Student create(String type, int id, String name, String email) {
        Student s;
        switch (type) {
            case "Undergraduate": s = new UndergraduateStudent(); break;
            case "Graduate":      s = new GraduateStudent(); break;
            case "Part-time":     s = new PartTimeStudent(); break;
            default: throw new IllegalArgumentException("Unknown student type: " + type);
        }
        s.setId(id); s.setName(name); s.setEmail(email);
        return s;
    }
}
