package studentmanagement.strategies;

import studentmanagement.models.Enrollment;

/** Lab courses focus on practical work: Midterm 15%, Assignments 60%, Final 25%. */
public class LabGradingStrategy implements GradingStrategy {
    @Override public String getName() { return "Lab (15/60/25)"; }
    @Override public double calculate(Enrollment e) {
        return e.getMidterm() * 0.15 + e.getAssignments() * 0.60 + e.getFinalExam() * 0.25;
    }
}
