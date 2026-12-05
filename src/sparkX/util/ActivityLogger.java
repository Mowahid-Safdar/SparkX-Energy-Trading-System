package sparkX.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Text-based audit log demonstrating character and buffered file I/O. */
public final class ActivityLogger {
    private static final File LOG_FILE =
        new File("sparkx-data", "activity.log");

    private ActivityLogger() { }

    public static void log(String message) {
        BufferedWriter writer = null;
        try {
            File parent = LOG_FILE.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create activity-log directory.");
            }
            writer = new BufferedWriter(new FileWriter(LOG_FILE, true));
            writer.write(LocalDateTime.now() + " | " + message);
            writer.newLine();
        } catch (IOException exception) {
            // Logging must never interrupt a marketplace transaction.
            System.err.println("Activity log could not be written: " + exception.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException closeException) {
                    System.err.println("Activity log could not be closed: " + closeException.getMessage());
                }
            }
        }
    }

    public static List<String> readAll() {
        if (!LOG_FILE.isFile()) {
            return Collections.emptyList();
        }
        List<String> entries = new ArrayList<>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(LOG_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                entries.add(line);
            }
        } catch (IOException exception) {
            System.err.println("Activity log could not be read: " + exception.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException closeException) {
                    System.err.println("Activity log reader could not be closed: " + closeException.getMessage());
                }
            }
        }
        return entries;
    }
}
