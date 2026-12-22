package studentmanagement.models;

/** Links a student to a course and stores the student's marks in it. */
public class Enrollment implements java.io.Serializable {
    private final Student student;
    private final Course course;
    private double midterm;      // out of 100
    private double assignments;  // out of 100
    private double finalExam;    // out of 100
    private double totalGrade;   // computed by a grading Strategy
    private String letterGrade = "-";

    public Enrollment(Student student, Course course) { this.student = student; this.course = course; }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public double getMidterm() { return midterm; }
    public void setMidterm(double v) { midterm = v; }
    public double getAssignments() { return assignments; }
    public void setAssignments(double v) { assignments = v; }
    public double getFinalExam() { return finalExam; }
    public void setFinalExam(double v) { finalExam = v; }
    public double getTotalGrade() { return totalGrade; }
    public void setTotalGrade(double v) { totalGrade = v; }
    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String v) { letterGrade = v; }

    @Override
    public String toString() {
        return student.getName() + " -> " + course.getCode()
                + " | Total: " + String.format("%.1f", totalGrade) + " (" + letterGrade + ")";
    }
}
