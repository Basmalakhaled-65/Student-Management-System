package studentmanagement.singletons;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** SINGLETON PATTERN: one application-wide logger. */
public final class Logger {
    private static final Logger INSTANCE = new Logger();   // created once, when the class loads
    private final List<String> entries = new ArrayList<>();

    private Logger() { }                                    // private ctor: nobody else can create it
    public static Logger getInstance() { return INSTANCE; }

    public synchronized void log(String message) {
        String line = "[" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + message;
        entries.add(line);
        try (FileWriter fw = new FileWriter("log.txt", true)) {   // also persist to log.txt
            fw.write(line + System.lineSeparator());
        } catch (IOException ignored) { /* logging must never crash the app */ }
    }

    public List<String> getEntries() { return entries; }
}
