package studentmanagement.strategies;

import studentmanagement.models.Enrollment;

/** Midterm 30%, Assignments 20%, Final 50%. */
public class StandardGradingStrategy implements GradingStrategy {
    @Override public String getName() { return "Standard (30/20/50)"; }
    @Override public double calculate(Enrollment e) {
        return e.getMidterm() * 0.30 + e.getAssignments() * 0.20 + e.getFinalExam() * 0.50;
    }
}
