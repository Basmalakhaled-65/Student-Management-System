package studentmanagement.strategies;

import studentmanagement.models.Enrollment;

/** Graduate students: Midterm 25%, Assignments 25%, Final 50%. */
public class GraduateGradingStrategy implements GradingStrategy {
    @Override public String getName() { return "Graduate (25/25/50)"; }
    @Override public double calculate(Enrollment e) {
        return e.getMidterm() * 0.25 + e.getAssignments() * 0.25 + e.getFinalExam() * 0.50;
    }
}
