package studentmanagement.observers;

import java.util.ArrayList;
import java.util.List;

/** OBSERVER PATTERN: base subject; observers attach and get notified. */
public abstract class Subject {
    private final List<EventObserver> observers = new ArrayList<>();

    public void attach(EventObserver o) { observers.add(o); }
    public void detach(EventObserver o) { observers.remove(o); }

    protected void notifyObservers(String message) {
        for (EventObserver o : observers) o.update(message);
    }
}
