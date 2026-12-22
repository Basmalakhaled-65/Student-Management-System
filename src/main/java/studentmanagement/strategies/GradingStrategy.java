package studentmanagement.strategies;

import studentmanagement.models.Enrollment;

/** STRATEGY PATTERN: common interface for grade calculation algorithms. */
public interface GradingStrategy {
    String getName();
    double calculate(Enrollment e);
}
