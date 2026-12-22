package studentmanagement.models;

/** Graduate student: up to 12 credit hours. */
public class GraduateStudent extends Student {
    @Override public String getStudentType() { return "Graduate"; }
    @Override public int getMaxCreditHours() { return 12; }
}
