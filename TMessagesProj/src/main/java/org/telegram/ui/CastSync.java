package org.telegram.ui;

import android.content.Context;

import org.telegram.messenger.ApplicationLoader;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Chromecast support was removed from this build: the class is kept as an inert shim so the
 * player code that reports its state compiles and behaves as "never casting".
 */
public class CastSync {

    public static final int TYPE_PHOTOVIEWER = 0;
    public static final int TYPE_MUSIC = 1;

    public static int type;
    public static final AtomicInteger pending = new AtomicInteger(0);

    public static Context getContext() {
        return ApplicationLoader.applicationContext;
    }

    public static void check(int type) {
        CastSync.type = type;
    }

    public static void stop() {
    }

    public static boolean isActive() {
        return false;
    }

    public static long getPosition() {
        return 0;
    }

    public static void seekTo(long position) {
    }

    public static void syncPosition(long position) {
    }

    public static void setVolume(float volume) {
    }

    public static float getVolume() {
        return 0f;
    }

    public static float getDeviceVolume() {
        return 0f;
    }

    public static boolean isPlaying() {
        return false;
    }

    public static void setPlaying(boolean play) {
    }

    public static void setSpeed(float speed) {
    }

    public static float getSpeed() {
        return 1f;
    }

    public static boolean isUpdatePending() {
        return false;
    }
}
