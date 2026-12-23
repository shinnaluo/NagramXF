package com.radolyn.ayugram;

import com.radolyn.ayugram.controllers.AyuGhostController;

import com.radolyn.ayugram.utils.AyuGhostUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class AyuWorker {

    private static final long INITIAL_DELAY_MS = 1500L;
    private static final long PERIOD_MS = 3000L;
    private static final long LAST_SEEN_FETCH_DELAY_MS = 100L;
    // nxf: 连续这么多拍没有活可干就停掉定时器。原来是永久 3s 一拍的唤醒，
    // 即使没有任何待发的离线包也会一直把 CPU 叫醒，属于纯待机功耗。
    private static final int IDLE_TICKS_BEFORE_STOP = 3;

    private static ScheduledFuture<?> scheduledTask;
    private static int runGeneration;
    private static int idleTicks;
    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "nxf-ayu-worker");
                thread.setDaemon(true);
                thread.setPriority(Thread.MIN_PRIORITY + 1);
                return thread;
            });
    private static final ConcurrentHashMap<Integer, AtomicBoolean> needOffline =
            new ConcurrentHashMap<>();

    static {
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            needOffline.put(i, new AtomicBoolean(false));
        }
    }

    private AyuWorker() {
    }

    public static synchronized void run() {
        ScheduledFuture<?> existing = scheduledTask;
        if (existing != null) {
            existing.cancel(false);
            scheduledTask = null;
        }
        idleTicks = 0;
        final int generation = ++runGeneration;
        scheduledTask = scheduler.scheduleWithFixedDelay(
                () -> tick(generation),
                INITIAL_DELAY_MS,
                PERIOD_MS,
                TimeUnit.MILLISECONDS
        );
    }

    private static void tick(int generation) {
        if (generation != runGeneration) {
            return;
        }
        if (runOnce()) {
            idleTicks = 0;
            return;
        }
        if (++idleTicks < IDLE_TICKS_BEFORE_STOP) {
            return;
        }
        idleTicks = 0;
        synchronized (AyuWorker.class) {
            if (generation == runGeneration && scheduledTask != null) {
                scheduledTask.cancel(false);
                scheduledTask = null;
            }
        }
    }

    private static boolean runOnce() {
        boolean didWork = false;
        for (int account = 0; account < UserConfig.MAX_ACCOUNT_COUNT; account++) {
            if (UserConfig.getInstance(account).isClientActivated()
                    && shouldSendOffline(account)) {
                sendOffline(account);
                didWork = true;
            }
        }
        return didWork;
    }

    private static boolean shouldSendOffline(int account) {
        if (!AyuGhostController.getInstance(account).isSendOfflinePacketAfterOnline()) {
            return false;
        }
        AtomicBoolean flag = needOffline.get(account);
        return flag != null && flag.getAndSet(false);
    }

    private static void sendOffline(int account) {
        AyuGhostUtils.performStatusRequest(account, true);
        notifyLastSeenPillFetch(account);
    }

    private static void notifyLastSeenPillFetch(int account) {
        AndroidUtilities.runOnUIThread(() ->
                NotificationCenter.getGlobalInstance().postNotificationName(
                        AyuConstants.LAST_SEEN_PILL_FETCH, account),
                LAST_SEEN_FETCH_DELAY_MS);
    }

    public static void requestLastSeenUpdate(int account) {
        if (AyuGhostController.getInstance(account).isSendOfflinePacketAfterOnline()) {
            AtomicBoolean flag = needOffline.get(account);
            if (flag != null) {
                flag.set(true);
            }
            sendOffline(account);
            run();
        } else {
            notifyLastSeenPillFetch(account);
        }
    }

    public static synchronized void setOnline(int account, boolean needOffline) {
        AtomicBoolean flag = AyuWorker.needOffline.get(account);
        if (flag != null) {
            flag.set(needOffline);
        }
        if (AyuGhostController.getInstance(account).isSendOfflinePacketAfterOnline()) {
            run();
        }
    }

    public static void clearOnline(int account) {
        AtomicBoolean flag = needOffline.get(account);
        if (flag != null) {
            flag.set(false);
        }
    }

    public static void shutdown() {
        synchronized (AyuWorker.class) {
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
                scheduledTask = null;
            }
            runGeneration++;
        }
        scheduler.shutdown();
    }
}