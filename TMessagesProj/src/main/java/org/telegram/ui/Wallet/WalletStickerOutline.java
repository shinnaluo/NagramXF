package org.telegram.ui.Wallet;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;

import org.telegram.messenger.DispatchQueue;

/** The white die-cut outline of a wallet card sticker, built off the main thread. */
final class WalletStickerOutline {
    static final int SIZE = 288, PADDING = 10, RADIUS = 7;

    private static DispatchQueue queue;

    static DispatchQueue queue() { return null; }

    /** Squared distance → outline alpha: a disk of RADIUS with a one pixel antialiased rim. */
    private static final int CAP = RADIUS + 1;
    private static final int[] RIM = new int[2 * CAP * CAP + 1];
    static {
        for (int d2 = 0; d2 < RIM.length; d2++) {
            RIM[d2] = (int) (255 * Math.max(0, Math.min(1, RADIUS + .5 - Math.sqrt(d2))));
        }
    }

    /** Puts {@code src} (non-premultiplied ARGB, SIZE×SIZE) over its white outline into {@code out}. */
    static void compose(int[] src, int[] out, int[] alpha, int[] line) {}

    static int lineBufferSize() { return 0; }

    /** Non-premultiplied {@code color} drawn over white with {@code alpha}. */
    private static int over(int color, int alpha) { return 0; }

    /** Whether enough of the sticker has been drawn to cast a shadow (lottie may hand out an empty first frame). */
    static boolean covered(int[] pixels) { return false; }

    static Bitmap shadow(int[] pixels) { return null; }
}
