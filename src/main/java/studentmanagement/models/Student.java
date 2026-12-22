package studentmanagement.models;

/** Base class for every student. Abstract: a concrete type is created by StudentFactory. */
public abstract class Student implements java.io.Serializable {
    private int id;
    private String name;
    private String email;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /** Student type shown in the GUI. */
    public abstract String getStudentType();
    /** Maximum credit hours the student may register per semester. */
    public abstract int getMaxCreditHours();

    @Override
    public String toString() { return id + " - " + name + " (" + getStudentType() + ")"; }
}
