package helium314.keyboard.latin;

import android.content.Context;
import android.util.Base64;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class TypingHistoryManager {
    private static final String PASS = "1234";
    private static final String FILE = "live_history.dat";
    private static final StringBuilder buf = new StringBuilder();
    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    public static boolean checkPassword(String s) { return PASS.equals(s); }

    public static synchronized void logWord(Context c, String type, String text) {
        if (c == null || text == null || text.isEmpty()) return;
        if ("Typed".equals(type)) {
            buf.append(text);
            if (text.contains(" ") || text.contains("\n")) flush(c);
        } else {
            flush(c);
            append(c, "[" + type.toUpperCase(Locale.ROOT) + "] " + text);
        }
    }

    public static synchronized void logBackspace(Context c) {
        if (buf.length() > 0) buf.deleteCharAt(buf.length() - 1);
    }

    public static synchronized void logActionConfirmed(Context c, Object action, String fullText) {
        if (c == null) return;
        flush(c);
        String msg = "[" + String.valueOf(action) + "]";
        if (fullText != null && !fullText.isEmpty()) msg += " " + fullText;
        append(c, msg);
    }

    private static void flush(Context c) {
        if (buf.length() > 0) {
            append(c, "[TYPED] " + buf.toString().trim());
            buf.setLength(0);
        }
    }

    private static void append(Context c, String line) {
        try {
            String old = readRaw(c);
            String enc = crypt(Cipher.ENCRYPT_MODE, old + "[" + FMT.format(new Date()) + "] " + line + "\n");
            try (FileOutputStream fos = new FileOutputStream(new File(c.getFilesDir(), FILE), false)) {
                fos.write(enc.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception ignored) {}
    }

    private static String readRaw(Context c) {
        try {
            File f = new File(c.getFilesDir(), FILE);
            if (!f.exists() || f.length() == 0) return "";
            byte[] b = new byte[(int) f.length()];
            try (FileInputStream fis = new FileInputStream(f)) { fis.read(b); }
            return crypt(Cipher.DECRYPT_MODE, new String(b, StandardCharsets.UTF_8));
        } catch (Exception e) { return ""; }
    }

    public static synchronized String getAllHistory(Context c) {
        flush(c);
        String res = readRaw(c);
        return res.isEmpty() ? "No typing history saved yet." : res;
    }

    public static synchronized void clearHistory(Context c) {
        buf.setLength(0);
        File f = new File(c.getFilesDir(), FILE);
        if (f.exists()) f.delete();
    }

    private static String crypt(int mode, String data) throws Exception {
        byte[] key = MessageDigest.getInstance("SHA-256").digest(PASS.getBytes(StandardCharsets.UTF_8));
        Cipher cp = Cipher.getInstance("AES");
        cp.init(mode, new SecretKeySpec(key, "AES"));
        if (mode == Cipher.ENCRYPT_MODE) {
            return Base64.encodeToString(cp.doFinal(data.getBytes(StandardCharsets.UTF_8)), Base64.NO_WRAP);
        }
        return new String(cp.doFinal(Base64.decode(data, Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }
}
