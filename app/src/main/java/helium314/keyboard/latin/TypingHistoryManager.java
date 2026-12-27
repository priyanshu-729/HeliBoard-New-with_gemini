package helium314.keyboard.latin;

import android.content.Context;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TypingHistoryManager {
    private static final String FILE_NAME = "typing_history.txt";
    private static final SimpleDateFormat TIME_FORMAT =
            new SimpleDateFormat("dd MMM, h:mm:ss a", Locale.getDefault());

    private static int pendingBackspaces = 0;

    public static synchronized void logWord(Context context, String label, String text) {
        if (context == null || text == null || text.isEmpty()) return;
        flushBackspaces(context);
        String time = TIME_FORMAT.format(new Date());
        appendLine(context, "[" + time + "] " + label + ": " + text);
    }

    public static synchronized void logBackspace(Context context) {
        if (context == null) return;
        pendingBackspaces++;
    }

    public static synchronized void flushBackspaces(Context context) {
        if (context == null || pendingBackspaces <= 0) return;
        String time = TIME_FORMAT.format(new Date());
        String line = "[" + time + "] ← Backspace (×" + pendingBackspaces + ")";
        pendingBackspaces = 0;
        appendLine(context, line);
    }

    private static void appendLine(Context context, String line) {
        try {
            File file = new File(context.getExternalFilesDir(null), FILE_NAME);
            FileWriter writer = new FileWriter(file, true);
            writer.write(line + "\n");
            writer.close();
        } catch (Exception ignored) {
        }
    }
}
