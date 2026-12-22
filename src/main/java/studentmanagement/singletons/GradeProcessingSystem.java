package studentmanagement.singletons;

import java.util.List;
import studentmanagement.models.*;
import studentmanagement.observers.Subject;
import studentmanagement.strategies.*;

/**
 * SINGLETON PATTERN: all grade calculation goes through this single instance.
 * Uses the STRATEGY PATTERN to choose how to compute the total, and notifies observers.
 */
public final class GradeProcessingSystem extends Subject {
    private static final GradeProcessingSystem INSTANCE = new GradeProcessingSystem();

    private GradeProcessingSystem() { }
    public static GradeProcessingSystem getInstance() { return INSTANCE; }

    /** Picks the grading strategy based on the course/student type. */
    private GradingStrategy chooseStrategy(Enrollment e) {
        if (e.getCourse() instanceof LabCourse) return new LabGradingStrategy();
        if (e.getStudent() instanceof GraduateStudent) return new GraduateGradingStrategy();
        return new StandardGradingStrategy();
    }

    public void process(Enrollment e) {
        GradingStrategy strategy = chooseStrategy(e);
        e.setTotalGrade(strategy.calculate(e));
        e.setLetterGrade(toLetter(e.getTotalGrade()));
        notifyObservers("Grade for " + e.getStudent().getName() + " in " + e.getCourse().getCode() + ": "
                + String.format("%.1f", e.getTotalGrade()) + " (" + e.getLetterGrade() + ") using " + strategy.getName());
    }

    private static String toLetter(double t) {
        if (t >= 90) return "A";
        if (t >= 80) return "B";
        if (t >= 70) return "C";
        if (t >= 60) return "D";
        return "F";
    }

    /** Grade points on a 4.0 scale. */
    private static double points(String letter) {
        switch (letter) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default:  return 0.0;
        }
    }

    /** GPA = sum(points x credit hours) / sum(credit hours), over graded courses only. */
    public double calculateGpa(List<Enrollment> list) {
        double pts = 0; int hrs = 0;
        for (Enrollment e : list) {
            if ("-".equals(e.getLetterGrade())) continue;      // not graded yet
            int h = e.getCourse().getCreditHours();
            pts += points(e.getLetterGrade()) * h;
            hrs += h;
        }
        return hrs == 0 ? 0 : pts / hrs;
    }
}
