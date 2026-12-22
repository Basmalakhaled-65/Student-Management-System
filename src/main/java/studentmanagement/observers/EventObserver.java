package studentmanagement.observers;

/** OBSERVER PATTERN: anything that wants to be told about events. */
public interface EventObserver {
    void update(String message);
}
