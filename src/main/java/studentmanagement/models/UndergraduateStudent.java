package studentmanagement.models;

/** Undergraduate student: up to 18 credit hours. */
public class UndergraduateStudent extends Student {
    @Override public String getStudentType() { return "Undergraduate"; }
    @Override public int getMaxCreditHours() { return 18; }
}
