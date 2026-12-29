package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lite build diagnostics: records main thread stalls and heap usage into
 * <external files>/lite_perf.log so a slow down after browsing a chat can be read back
 * without a debugger.
 *
 * Off by default: the 1s ticker plus the per-15s disk append keep the main thread awake
 * and write flash even when nobody reads the file. Enable it by putting a
 * "lite_perf.on" file into the app files dir or by setting the "liteperf_enabled"
 * preference; while enabled every write happens on a dedicated background thread
 * so the main thread never touches disk.
 */
public class LitePerf {

    private static final long TICK = 1000;
    private static final long STALL_MS = 120;

    private static LitePerf instance;
    private static volatile boolean enabled;
    private static Handler ioHandler;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long startedAt = SystemClock.uptimeMillis();
    private long lastTick = startedAt;
    private int ticks;
    private boolean started;

    public static synchronized void start() {
        if (instance == null) {
            instance = new LitePerf();
        }
        if (instance.started) {
            return;
        }
        if (!isEnabled()) {
            return;
        }
        enabled = true;
        final HandlerThread ioThread = new HandlerThread("liteperf-io");
        ioThread.start();
        ioHandler = new Handler(ioThread.getLooper());
        instance.started = true;
        instance.handler.postDelayed(instance.ticker, TICK);
        write("session start");
    }

    /** Diagnostics stay off unless explicitly switched on, so idling the app costs nothing. */
    private static boolean isEnabled() {
        try {
            final Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                return false;
            }
            final File flag = new File(context.getFilesDir(), "lite_perf.on");
            if (flag.exists()) {
                return true;
            }
            final SharedPreferences preferences = context.getSharedPreferences("liteperf", Context.MODE_PRIVATE);
            return preferences.getBoolean("liteperf_enabled", false);
        } catch (Throwable ignore) {
            return false;
        }
    }

    public static void mark(String what) {
        if (!enabled) {
            return;
        }
        write(what + " heap=" + usedMb() + "/" + maxMb() + "MB");
    }

    private static long usedMb() {
        try {
            final Runtime rt = Runtime.getRuntime();
            return (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        } catch (Throwable ignore) {
            return -1;
        }
    }

    private static long maxMb() {
        try {
            return Runtime.getRuntime().maxMemory() / (1024 * 1024);
        } catch (Throwable ignore) {
            return -1;
        }
    }

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            final long now = SystemClock.uptimeMillis();
            final long drift = (now - lastTick) - TICK;
            lastTick = now;
            ticks++;
            if (drift > STALL_MS) {
                write("ui_stall +" + drift + "ms heap=" + usedMb() + "MB");
            } else if (ticks % 15 == 0) {
                write("alive " + ((now - startedAt) / 1000) + "s heap=" + usedMb() + "/" + maxMb() + "MB");
            }
            handler.postDelayed(this, TICK);
        }
    };

    private static void write(final String line) {
        if (!enabled) {
            return;
        }
        final Handler target = ioHandler;
        if (target == null) {
            return;
        }
        target.post(() -> writeNow(line));
    }

    private static void writeNow(String line) {
        FileOutputStream out = null;
        OutputStreamWriter writer = null;
        try {
            final Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                return;
            }
            File dir = context.getExternalFilesDir(null);
            if (dir == null) {
                dir = context.getFilesDir();
            }
            if (dir == null) {
                return;
            }
            File file = new File(dir, "lite_perf.log");
            if (file.length() > 256 * 1024) {
                File old = new File(dir, "lite_perf.old.log");
                if (old.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    old.delete();
                }
                //noinspection ResultOfMethodCallIgnored
                file.renameTo(old);
            }
            final String stamp = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date());
            out = new FileOutputStream(file, true);
            writer = new OutputStreamWriter(out, "UTF-8");
            writer.write(stamp + " " + line + "\n");
            writer.flush();
        } catch (Throwable ignore) {
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Throwable ignore) {
                }
            } else if (out != null) {
                try {
                    out.close();
                } catch (Throwable ignore) {
                }
            }
        }
    }
}
