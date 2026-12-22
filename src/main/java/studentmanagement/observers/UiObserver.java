package studentmanagement.observers;

import java.util.function.Consumer;

/** Observer that forwards messages to the GUI through a callback. */
public class UiObserver implements EventObserver {
    private final Consumer<String> show;
    public UiObserver(Consumer<String> show) { this.show = show; }
    @Override public void update(String message) { show.accept(message); }
}
