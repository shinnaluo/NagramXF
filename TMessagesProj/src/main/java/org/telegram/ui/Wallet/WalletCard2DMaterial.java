package org.telegram.ui.Wallet;

import android.content.Context;
import android.graphics.*;
import androidx.core.graphics.ColorUtils;
import org.telegram.messenger.FileLog;
import java.io.InputStream;
import java.util.Random;

/** Canvas material assembled from packaged lighting masks; no runtime pixel baking. */
final class WalletCard2DMaterial {
    private static volatile boolean prepared;
    private static final java.util.concurrent.atomic.AtomicBoolean preparing = new java.util.concurrent.atomic.AtomicBoolean();

    static boolean isPrepared(int icon) { return false; }

    static void prewarm(Context context) {}

    private static final float W = 336, H = 205, R = 25.2f;
    private static final int STEPS = 128;
    private static final float SECOND_LIGHT_WIDTH = 2f;
    private static final float QR_EXPOSURE = 6f;
    private static final float EDGE_BRIGHTNESS = 1.5f;
    static final org.telegram.messenger.DispatchQueue ASSET_QUEUE = new org.telegram.messenger.DispatchQueue("walletCardAssets", true, android.os.Process.THREAD_PRIORITY_BACKGROUND);
    private  Runnable invalidate;

    private static Bitmap[] textures;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint screenPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF face = new RectF(0, 0, W, H), inset = new RectF();
    private final RectF faceTextureBounds = new RectF(W / 2 - 210, H / 2 - 210, W / 2 + 210, H / 2 + 210);
    private static final int DEPTH_POINTS = 76;
    private final float[] depthUv = new float[DEPTH_POINTS * 2];
    private final float[] depthNormals = new float[DEPTH_POINTS * 2];
    private final float[] depthFront = new float[DEPTH_POINTS * 2], depthBack = new float[DEPTH_POINTS * 2];
    private final float[] depthZ = new float[DEPTH_POINTS], stripZ = new float[DEPTH_POINTS];
    private final int[] depthOrder = new int[DEPTH_POINTS];
    private final Path depthPath = new Path();
    private float depthScale;
    private static final float FLAT_DEPTH_SIN = .01f;
    private boolean depthBackFacing;
    private final Path clip = new Path(), star = new Path(), reveal = new Path();
    private  SweepGradient reflection, finishMask;
    private final Shader[] finishes = new Shader[2];
    private Shader grainFinish;
    private int grooveTint;
    private PorterDuffColorFilter grooveColorFilter;
    private int reflectionTint;
    private PorterDuffColorFilter reflectionColorFilter;
    private final int[] reflectionTints = new int[2];
    private final Shader[] grooves = new Shader[2];
    private final SweepGradient[] grooveMasks = new SweepGradient[2];
    private static Bitmap[][] faceMasks;
    private final boolean[] surfaceGifts = new boolean[2];
    private final int[][] faceColors = new int[2][];
    private final PorterDuffColorFilter[][] faceFilters = new PorterDuffColorFilter[2][8];
    private static final int[] STOCK_FACE_COLORS = {0xff006edb,0xff0072df,0xff0076e3,0xff007ae6,0xff007ee8,0xff0081ed,0xff0084f1,0xff0087f4,0xff008af5};
    private final int[] darks = {0, 0}, lights = {0, 0};
    private final float[][] stars = new float[22][6];
    private  RectF qr;
    private final int[] qrColors = new int[65];
    private static final int ICON_DIRECTIONS = 8;
    private final Bitmap[] iconLight = new Bitmap[ICON_DIRECTIONS], iconDark = new Bitmap[ICON_DIRECTIONS];
    private Bitmap iconMask;
    private  Context context;
    private float pitch, yaw, sweep, shine, lx, ly, lz = 1, hx, hy, hz = 1;
    private SweepGradient qrGradient;
    private  SweepGradient qrBrushMask;
    private Shader qrBrush;
    private int iconRes;
    private int rimDark = 0xff2368d5, rimLight = 0xff278ff7;
    private boolean hasRotation;
    private static final android.util.LruCache<Integer, Bitmap[]> ICON_CACHE = new android.util.LruCache<>(2);

    WalletCard2DMaterial(Context context, int icon, int rightPadding, Runnable invalidate) {}

    void setRotation(float x, float y) {}

    void drawSurface(Canvas canvas, float[] style) {}

    private static int materialReflectionTint(int dark, int light) { return 0; }

    private static float linearChannel(int channel) { return 0; }

    private static float encodeSrgb(float value) { return 0; }

    /** Nine scalar colors, matching the web mask experiment; no pixel loop or bitmap allocation. */
    private static int[] faceStops(int dark, int light, boolean gift) { return null; }

    void drawStars(Canvas canvas, boolean hasCardNumber) {}

    void drawQr(Canvas canvas) {}

    void drawRim(Canvas canvas) {}

    void updateDepthProjection(WalletCardProjection projection, int width, int height, boolean backFacing) {}

    void drawDepth(Canvas canvas, float[] style) {}

    private static int depthColor(int dark, int light, float diffuse, float ambient, float specular) { return 0; }

    void setIcon(int res) {}

    private void installIcon(Bitmap[] baked) {}

    private static Bitmap[] loadIcon(Context context, int res) { return null; }

    private void bitmap(Canvas c,Bitmap b,RectF dest,int alpha){}
    private static int alpha(int c,float a){ return 0; }
    private static float mix(float a,float b,float t){ return 0; }
    private static float clamp(float v){ return 0; }
    private static float smooth(float a,float b,float x){ return 0; }
    private static float broad(double a){ return 0; }
    private static float secondary(double a){ return 0; }
    private static float studio(float x,float y,float z){ return 0; }
}
