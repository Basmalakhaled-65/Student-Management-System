package studentmanagement.observers;

import studentmanagement.singletons.Logger;

/** Observer that writes every event to the Logger singleton. */
public class LogObserver implements EventObserver {
    @Override public void update(String message) { Logger.getInstance().log(message); }
}
