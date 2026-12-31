package org.telegram.messenger;

import android.content.Context;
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
 * Lite build diagnostics: records main thread stalls, the stack the main thread was sitting in
 * while it stalled, and heap usage into <external files>/lite_perf.log, so a slow down can be
 * read back without a debugger.
 *
 * Runs only for the first five minutes after each cold start (TICKER runs on the main thread,
 * every write goes to a dedicated io thread), then switches itself off: an app that has been open
 * longer than that is not the case this measures, and idling then costs nothing.
 */
public class LitePerf {

    private static final long TICK = 1000;
    private static final long STALL_MS = 120;
    /** how long the main thread is watched after a cold start; startup work is what this chases */
    private static final int WINDOW_TICKS = 300;
    private static final int STACK_FRAMES = 14;
    private static final int MAX_STACK_DUMPS = 300;

    private static LitePerf instance;
    private static volatile boolean enabled;
    private static Handler ioHandler;
    private static int stackDumps;
    private static String lastStack;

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

    /**
     * Opt-in only: the sampler runs on the main thread for the first five minutes of every cold
     * start, which is exactly when a start-up stall is felt, so leaving it on by default costs the
     * user frames it is supposed to measure. Turn it on with the "liteperf_on" preference (or the
     * liteperf.on marker file), and "liteperf_off" still wins when both are set.
     */
    private static boolean isEnabled() {
        try {
            final Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                return false;
            }
            final android.content.SharedPreferences prefs = context.getSharedPreferences("liteperf", Context.MODE_PRIVATE);
            if (prefs.getBoolean("liteperf_off", false)) {
                return false;
            }
            if (prefs.getBoolean("liteperf_on", false)) {
                return true;
            }
            final java.io.File marker = new java.io.File(context.getExternalFilesDir(null), "liteperf.on");
            return marker.exists();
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
                write("ui_stall +" + drift + "ms heap=" + usedMb() + "/" + maxMb() + "MB");
                writeStallStack();
            } else if (ticks % 15 == 0) {
                write("alive " + ((now - startedAt) / 1000) + "s heap=" + usedMb() + "/" + maxMb() + "MB");
            }
            if (ticks >= WINDOW_TICKS) {
                write("session stop " + ((now - startedAt) / 1000) + "s stalls=" + stackDumps);
                return;
            }
            handler.postDelayed(this, TICK);
        }
    };

    /**
     * Where the main thread was standing while the frame was late. A stall caused by another thread
     * (database queue, network, io) shows up here as the wait site, so the owning class is visible.
     */
    private static void writeStallStack() {
        if (stackDumps >= MAX_STACK_DUMPS) {
            return;
        }
        stackDumps++;
        final String stack = mainStack();
        if (stack == null || stack.isEmpty() || stack.equals(lastStack)) {
            return;
        }
        lastStack = stack;
        write("  stack " + stack);
    }

    private static String mainStack() {
        try {
            final Thread main = Looper.getMainLooper().getThread();
            final StackTraceElement[] trace = main.getStackTrace();
            final StringBuilder sb = new StringBuilder();
            int added = 0;
            for (int a = 0; a < trace.length; a++) {
                final StackTraceElement e = trace[a];
                final String cls = e.getClassName();
                // skip the looper / reflection plumbing, start where real work begins
                if (added == 0 && (cls.startsWith("android.os.")
                        || cls.startsWith("java.lang.reflect.")
                        || cls.startsWith("com.android.internal."))) {
                    continue;
                }
                if (added >= STACK_FRAMES) {
                    break;
                }
                if (added > 0) {
                    sb.append(" <- ");
                }
                final int dot = cls.lastIndexOf('.');
                sb.append(dot >= 0 ? cls.substring(dot + 1) : cls)
                        .append('.')
                        .append(e.getMethodName())
                        .append(':')
                        .append(e.getLineNumber());
                added++;
            }
            return sb.toString();
        } catch (Throwable ignore) {
            return null;
        }
    }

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
