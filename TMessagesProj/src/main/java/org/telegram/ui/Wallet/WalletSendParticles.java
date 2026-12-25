package org.telegram.ui.Wallet;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import org.telegram.messenger.AndroidUtilities;
import java.util.ArrayList;
import java.util.Random;

final class WalletSendParticles {
    private static final int[] COLORS = {0xFF0A3CE0, 0xFF0057FF, 0xFF1E7BFF, 0xFF34A8FF, 0xFF63D2FF, 0xFF9BE9FF};
    private final ArrayList<Spark> sparks = new ArrayList<>();
    private final Random random = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private long lastFrame;

    private static class Spark {
        float x, y, vx, vy, size, life, drag, turn, spin, age;
        int color;
        float opacity = 1f;
    }

    WalletSendParticles() {}

    private float pick(float min, float max) { return 0; }

    private Spark add(float x, float y, float angle, float speed, float size, float life, float drag) { return null; }

    void burst(float x, float y) {}

    void trail(float x, float y) {}

    void celebrate(float x, float y) {}

    void sent(float x, float y) {}

    boolean isActive() { return false; }
    void clear() {}

    void draw(Canvas canvas) {}
}
