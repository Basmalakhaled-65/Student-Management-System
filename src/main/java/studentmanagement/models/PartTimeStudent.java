package studentmanagement.models;

/** Part-time student: up to 9 credit hours. */
public class PartTimeStudent extends Student {
    @Override public String getStudentType() { return "Part-time"; }
    @Override public int getMaxCreditHours() { return 9; }
}
