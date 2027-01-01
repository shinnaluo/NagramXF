package org.telegram.messenger;

import android.content.Context;
import android.os.Debug;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * Frame level jank probe for the diagnostic build only.
 *
 * <p>Different from {@link LitePerf}: that one posts a 1s ticker and only notices a main thread that
 * is blocked for more than 120ms, so it misses everything shorter, everything that happens on the
 * render thread, and it cannot say when the jank stops. This probe sits on
 * {@link Choreographer#postFrameCallback}, which is delivered once per vsync for as long as the
 * window is visible: the delta between two callbacks is exactly how long the last frame took, so a
 * slow frame is measured directly instead of inferred.
 *
 * <p>What lands in {@code jank_probe.log} under the app's external files dir:
 * <ul>
 *   <li>a summary line every 5s: frames, max frame, share of frames over 33/100/250ms, main thread
 *       CPU time vs wall time (busy compute vs simply waiting), GC count/time deltas, java heap,
 *       native heap, thread count, current screen;</li>
 *   <li>the main thread stack for every frame over 40ms (throttled, deduplicated);</li>
 *   <li>all thread stacks for frames over 250ms, capped, which is how a stall owned by the database,
 *       network or image threads becomes visible;</li>
 *   <li>screen transitions and explicit marks, so a window can be tied to what was on screen.</li>
 * </ul>
 *
 * <p>The 5s summaries are the point: they show whether the jank covers the first seconds only and
 * then disappears, or stays. Everything below is integer math on the main thread per frame; the only
 * expensive step is a stack dump, and that is rate limited.
 */
public final class JankProbe {

    /** Only true in the diagnostic package; the release build must keep this false. */
    public static final boolean DIAG = true;

    private static final long JANK_MS = 40;
    private static final long BIG_JANK_MS = 250;
    private static final long SUMMARY_MS = 5000;
    private static final long DUMP_INTERVAL_MS = 400;
    private static final int STACK_FRAMES = 16;
    private static final int MAX_DUMPS = 400;
    private static final int MAX_FULL_DUMPS = 12;
    private static final long MAX_SESSION_MS = 45 * 60 * 1000L;
    private static final long MAX_LOG_BYTES = 512 * 1024;

    private static volatile boolean started;
    private static Handler io;
    private static String screen = "";
    private static long sessionStart;
    private static long lastFrameMs;
    private static long lastSummaryAt;
    private static long lastDumpAt;
    private static int dumps;
    private static int fullDumps;
    private static String lastStack;

    private static long lastCpuNs;
    private static long lastSummaryWall;
    private static long lastGcCount = -1;
    private static long lastGcTime = -1;
    private static long lastBlockingGc = -1;

    private static int frames;
    private static long maxFrame;
    private static long sumFrame;
    private static int over33;
    private static int over100;
    private static int over250;

    private static final Choreographer.FrameCallback callback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            final long nowMs = frameTimeNanos / 1000000L;
            final long prev = lastFrameMs;
            lastFrameMs = nowMs;
            if (prev != 0) {
                final long delta = nowMs - prev;
                // a resume after the window was hidden shows up as a huge gap, which is not a stall
                if (delta > 0 && delta < 2000) {
                    record(nowMs, delta);
                }
            }
            if (!isOff() && SystemClock.uptimeMillis() - sessionStart < MAX_SESSION_MS) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                write("probe stop after " + ((SystemClock.uptimeMillis() - sessionStart) / 1000) + "s");
            }
        }
    };

    private static void record(long nowMs, long delta) {
        frames++;
        sumFrame += delta;
        if (delta > maxFrame) {
            maxFrame = delta;
        }
        if (delta > 33) {
            over33++;
        }
        if (delta > 100) {
            over100++;
        }
        if (delta > BIG_JANK_MS) {
            over250++;
            if (fullDumps < MAX_FULL_DUMPS) {
                fullDumps++;
                dumpAllThreads(delta);
            }
        }
        if (delta >= JANK_MS && dumps < MAX_DUMPS && nowMs - lastDumpAt >= DUMP_INTERVAL_MS) {
            lastDumpAt = nowMs;
            final String stack = mainStack();
            dumps++;
            if (stack != null && !stack.isEmpty() && !stack.equals(lastStack)) {
                lastStack = stack;
                write("  frame " + delta + "ms " + stack);
            }
        }
        if (nowMs - lastSummaryAt >= SUMMARY_MS) {
            summarize(nowMs);
        }
    }

    private static void summarize(long nowMs) {
        final long wall = nowMs - lastSummaryAt;
        lastSummaryAt = nowMs;
        if (frames == 0) {
            return;
        }
        final long cpuNow = threadCpuNs();
        final long cpuMs = (lastCpuNs > 0 && cpuNow > 0) ? (cpuNow - lastCpuNs) / 1000000L : -1;
        lastCpuNs = cpuNow;

        final long gcCount = statLong("art.gc.gc-count");
        final long gcTime = statLong("art.gc.gc-time");
        final long blockingGc = statLong("art.gc.blocking-gc-count");
        final String gcDelta = (lastGcCount < 0 ? "?" : String.valueOf(gcCount - lastGcCount))
                + "/" + (lastGcTime < 0 ? "?" : (gcTime - lastGcTime) + "ms")
                + " block=" + (lastBlockingGc < 0 ? "?" : String.valueOf(blockingGc - lastBlockingGc));
        lastGcCount = gcCount;
        lastGcTime = gcTime;
        lastBlockingGc = blockingGc;

        final long avg = sumFrame / frames;
        final float util = (cpuMs >= 0 && wall > 0) ? (cpuMs * 100f / wall) : -1f;
        write(String.format(Locale.US,
                "win %ds frames=%d avg=%dms max=%dms >33=%d >100=%d >250=%d cpu=%s%% gc=%s heap=%d/%dMB native=%dMB thr=%d screen=%s",
                wall / 1000, frames, avg, maxFrame, over33, over100, over250,
                util < 0 ? "?" : String.valueOf((int) util), gcDelta,
                usedMb(), maxMb(), nativeMb(), Thread.activeCount(), screen));

        frames = 0;
        maxFrame = 0;
        sumFrame = 0;
        over33 = 0;
        over100 = 0;
        over250 = 0;
    }

    private static void dumpAllThreads(long delta) {
        try {
            final Map<Thread, StackTraceElement[]> all = Thread.getAllStackTraces();
            final StringBuilder sb = new StringBuilder("  threads after ").append(delta).append("ms");
            int groups = 0;
            for (Map.Entry<Thread, StackTraceElement[]> e : all.entrySet()) {
                final Thread t = e.getKey();
                if (t == Looper.getMainLooper().getThread()) {
                    continue;
                }
                final StackTraceElement[] trace = e.getValue();
                if (trace == null || trace.length == 0) {
                    continue;
                }
                final StackTraceElement top = trace[0];
                if (top.getClassName().startsWith("android.os.") || top.getClassName().startsWith("java.lang.Thread")) {
                    continue;
                }
                if (groups >= 10) {
                    break;
                }
                groups++;
                sb.append("\n    [").append(t.getName()).append(' ').append(t.getState()).append("] ")
                        .append(stackHead(trace, 6));
            }
            write(sb.toString());
        } catch (Throwable ignore) {
        }
    }

    private static String stackHead(StackTraceElement[] trace, int max) {
        final StringBuilder sb = new StringBuilder();
        for (int a = 0; a < trace.length && a < max; a++) {
            final StackTraceElement e = trace[a];
            final String cls = e.getClassName();
            final int dot = cls.lastIndexOf('.');
            if (a > 0) {
                sb.append(" <- ");
            }
            sb.append(dot >= 0 ? cls.substring(dot + 1) : cls)
                    .append('.').append(e.getMethodName())
                    .append(':').append(e.getLineNumber());
        }
        return sb.toString();
    }

    public static synchronized void start() {
        if (!DIAG || started) {
            return;
        }
        if (ApplicationLoader.applicationContext == null) {
            return;
        }
        if (isOff()) {
            return;
        }
        final HandlerThread ioThread = new HandlerThread("jankprobe-io");
        ioThread.start();
        io = new Handler(ioThread.getLooper());
        started = true;
        sessionStart = SystemClock.uptimeMillis();
        lastSummaryAt = sessionStart;
        lastFrameMs = 0;
        lastCpuNs = threadCpuNs();
        write("probe start ver=" + BuildVars.BUILD_VERSION_STRING
                + " sdk=" + android.os.Build.VERSION.SDK_INT
                + " device=" + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL
                + " heap=" + usedMb() + "/" + maxMb() + "MB");
        Choreographer.getInstance().postFrameCallback(callback);
        AndroidUtilities.runOnUIThread(() -> {
            try {
                final File dir = ApplicationLoader.applicationContext.getExternalFilesDir(null);
                final String path = dir == null ? "内部存储/files" : dir.getAbsolutePath();
                tw.nekomimi.nekogram.utils.AlertUtil.showToast("诊断包：正在逐帧记录卡顿\n回传 " + path + "/jank_probe.log");
            } catch (Throwable ignore) {
            }
        }, 1200);
    }

    public static void screen(String name) {
        if (!DIAG) {
            return;
        }
        screen = name == null ? "" : name;
        write("screen " + screen);
    }

    public static void mark(String what) {
        if (!DIAG) {
            return;
        }
        write("mark " + what + " heap=" + usedMb() + "/" + maxMb() + "MB");
    }

    private static boolean isOff() {
        try {
            final Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                return true;
            }
            if (context.getSharedPreferences("jankprobe", Context.MODE_PRIVATE).getBoolean("jankprobe_off", false)) {
                return true;
            }
            final File marker = new File(context.getExternalFilesDir(null), "jankprobe.off");
            return marker.exists();
        } catch (Throwable ignore) {
            return false;
        }
    }

    private static long threadCpuNs() {
        try {
            return Debug.threadCpuTimeNanos();
        } catch (Throwable ignore) {
            return -1;
        }
    }

    private static long statLong(String key) {
        try {
            final String value = Debug.getRuntimeStat(key);
            return value == null ? -1 : Long.parseLong(value);
        } catch (Throwable ignore) {
            return -1;
        }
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

    private static long nativeMb() {
        try {
            return Debug.getNativeHeapAllocatedSize() / (1024 * 1024);
        } catch (Throwable ignore) {
            return -1;
        }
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
                        .append('.').append(e.getMethodName())
                        .append(':').append(e.getLineNumber());
                added++;
            }
            return sb.toString();
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static void write(final String line) {
        final Handler target = io;
        if (target == null) {
            return;
        }
        final String stamp = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
        target.post(() -> writeNow(stamp + " " + line));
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
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            final File file = new File(dir, "jank_probe.log");
            if (file.length() > MAX_LOG_BYTES) {
                final File old = new File(dir, "jank_probe.old.log");
                if (old.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    old.delete();
                }
                //noinspection ResultOfMethodCallIgnored
                file.renameTo(old);
            }
            out = new FileOutputStream(file, true);
            writer = new OutputStreamWriter(out, "UTF-8");
            writer.write(line + "\n");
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
