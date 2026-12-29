package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.lerp;
import static org.telegram.messenger.Utilities.clamp01;
import static org.telegram.messenger.Utilities.dist;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Gravity;
import android.text.Layout;
import android.widget.FrameLayout;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AppGlobalConfig;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.tgnet.tl.TL_stories;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RLottieDrawable;
import org.telegram.ui.Stories.recorder.HintView2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;

/**
 * Android View port of GramWalletCards2's StickerBoard. All positions are in the card plane or overlay.
 */
final class WalletGiftStickers extends View {
    private static final int GRID = 0, FLIGHT = 1, CARD = 2, DRAG = 3, HOME = 4, TRASH = 5;
    private static final float SHARE = .231f;
    private static final int MESH = 14;
    private static final float MAX_SCALE = 1.21f;
    private static final float HOLD_GROW = .04f;
    private static final long PICKUP_MS = 170;

    interface Host {
        /**
         * A gift started moving from the grid: show the card (scroll back to it, or float it over the list).
         */
        void bringCard();

        /**
         * A menu action is about to put something onto the card: show it for a while.
         */
        void showCardFor(long holdMs);

        /**
         * Whether the card is on screen now.
         */
        boolean isCardShown();

        /**
         * A drag ended: a floated card may go away again.
         */
        void onDragFinished();

        /**
         * The stickers took over a touch the views below had already seen.
         */
        void cancelChildTouches();
    }

    private  BaseFragment fragment;
    private  boolean readOnly;
    private  WalletCardComponent card;
    private  Host host;
    private  SharedPreferences prefs;
    private final LinkedHashMap<String, Sticker> stickers = new LinkedHashMap<>();
    private final ArrayList<WalletGiftCell> cells = new ArrayList<>();
    private final ArrayList<Ripple> ripples = new ArrayList<>();
    private final Matrix face = new Matrix(), inverse = new Matrix();
    private final Matrix tileTransform = new Matrix(), overlayTransform = new Matrix();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint plainPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF plainRect = new RectF();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float[] point = new float[2];
    private final float[] mesh = new float[(MESH + 1) * (MESH + 1) * 2];
    private final int[] meshColors = new int[(MESH + 1) * (MESH + 1)];
    private  View cardLayer, patternLayer;
    private final Spring bin = new Spring(0, 260, .78f), binHover = new Spring(0, 420, .72f);
    private final Spring squash = new Spring(1, 420, .38f);
    private final Spring kickH = new Spring(0, 170, .42f), kickV = new Spring(0, 170, .42f);
    private final ArrayList<Spark> sparks = new ArrayList<>();
    private final Path sparkPath = new Path();
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final LinearGradient sheen = new LinearGradient(0, 0, 1, 0,
            new int[]{0x00FFFFFF, 0x00FFFFFF, 0x14FFFFFF, 0x00FFFFFF, 0x00FFFFFF},
            new float[]{0f, .36f, .5f, .64f, 1f}, Shader.TileMode.CLAMP);
    private final Matrix sheenMatrix = new Matrix();
    private float rotX, rotY;
    private final Spring trashFrame = new Spring(0, 120, 1);
    private final Paint trashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private  RLottieDrawable trashDrawable;
    private boolean trashClosing;
    private Sticker touched, selected;
    private boolean handling;
    private final Paint selectionDash = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectionDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectionStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean dragging, holding, peeled, ownsTouch, pending, onArt, menuOpen, overBin, fromCard;
    private int pointerId;
    private float releaseVelocityY;
    private float downX, downY, dragX, dragY, knobAngle, knobTotal, knobBase, knobDistance, knobScale;
    private float originalX, originalY, originalScale, originalAngle;
    private int originalState;
    private boolean snapped;
    private long downTime, lastFrame, z;
    private VelocityTracker velocity;
    private String styleKey, pendingStyle;
    private static final int MAX_CARD_STICKERS = 10;
    private long addedCounter;
    private Sticker oldStyle, shownStyle;
    private float reveal = 1, revealX = .5f, revealY = .5f;
    private boolean fadeReveal;
    private float width, height;
    private boolean disposed;
    private TL_wallet.card serverCard;
    private String serverSignature;
    private boolean dirty, applying;
    private int syncRequestId;
    private final Runnable sendCard = this::sendCard;
    private static final float HINT_LOOP = 2;
    private boolean hintOn, hintDragOn, hintWanted;
    private Sticker hintSticker;
    private WalletGiftCell demoCell;
    private float[] hintFit;
    private float hintClock;
    private final float[] hintPose = new float[3];
    private final Spring hintDemo = new Spring(0, 260, 1), outlineShow = new Spring(0, 220, 1);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG), outlineFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix outlineMatrix = new Matrix();
    private final Path outlinePath = new Path();
    private final RectF outlineBounds = new RectF();
    private HintView2 hintView, dragTipView;
    private final ViewTreeObserver.OnScrollChangedListener hintScroll = this::wakeHint;
    private final ViewTreeObserver.OnPreDrawListener rotationSync = this::syncRotation;
    private boolean syncRotation() { return false; }

    void wakeHint() {}

    private final Runnable longPress = () -> {
        if (touched == null || dragging) return;
        if (fromCard) {
            holding = true;
            selected = touched;
            knobAngle = Float.NaN;
            knobDistance = Float.NaN;
            knobTotal = 0;
            snapped = false;
            knobBase = touched.rotation.target;
            touched.realSize.set(0);
            touched.press.with(260, .58f).to(1);
            touched.z = ++z;
            touched.image.setAllowStartLottieAnimation(true);
            touched.image.startAnimation();
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            wake();
        } else if (ownsTouch) {
            WalletGiftCell cell = cell(touched);
            if (cell != null) showMenu(cell);
        }
    };
    private final Runnable pickUp = () -> {
        if (!pending || touched == null) return;
        claim();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        WalletGiftCell c = cell(touched);
        if (c != null) {
            c.takeDrawnScale();
            c.animate().scaleX(.94f).scaleY(.94f).setDuration(100).start();
        }
        wake();
    };

    WalletGiftStickers(WalletActivity fragment, WalletCardComponent card, Host host) {this(fragment, card, host, null); }

    WalletGiftStickers(BaseFragment fragment, WalletCardComponent card, TL_wallet.card profileCard) {this(fragment, card, null, profileCard); }

    private WalletGiftStickers(BaseFragment fragment, WalletCardComponent card, Host host, TL_wallet.card profileCard) {super(fragment.getContext()); }

    static final class Spring {
        float value, target, velocity, stiffness, damping;

        Spring(float v, float k, float d) {}

        Spring set(float v) { return null; }

        Spring to(float v) { return null; }

        Spring with(float k, float d) { return null; }

        boolean step(float dt) { return false; }
    }

    final class Sticker {
         String key;
        TL_wallet.nftItem nft;
        final ImageReceiver image = new ImageReceiver(WalletGiftStickers.this) {
            @Override
            public void invalidate() {}
        };
        final ImageReceiver pattern = new ImageReceiver(patternLayer);
        final Spring x = new Spring(0, 900, .86f), y = new Spring(0, 900, .86f);
        final Spring scale = new Spring(1, 420, .78f), user = new Spring(1, 700, .9f);
        final Spring rotation = new Spring(0, 700, .9f), lift = new Spring(0, 380, .82f);
        final Spring curl = new Spring(0, 30, 1), press = new Spring(0, 520, .62f);
        final Spring border = new Spring(0, 300, 1);
        final Spring arcX = new Spring(0, 150, .82f), arcY = new Spring(0, 150, .82f);
        final Spring impact = new Spring(0, 240, 1);
        final Spring realSize = new Spring(0, 700, 1);
        final Spring appear = new Spring(1, 260, 1);
        final Spring[] springs = {x, y, scale, user, rotation, lift, curl, press, border, arcX, arcY, impact, realSize, appear};
        TL_stars.starGiftAttributeBackdrop backdrop;
        Bitmap art, plain, shadow;
        Canvas plainCanvas;
        int[] outlineInput, outlineOutput, outlineAlpha, outlineLine;
        boolean outlining, outlineStale;
        int lastImageFrame = -2;
        Path outline;
        Bitmap lastBitmap;
        int state;
        long z;
        long added;
        boolean restored, contact, ring, perched, tossed, flewIn, slapped;
        boolean ribbonOn;
        boolean playOnce, playStarted;
        float curlX, curlY = 1, homeT, homeX, homeY, homeScale, homeAngle, homeDuration, homeCell = 1;

        Sticker(TL_wallet.nftItem nft) {}

        boolean onCard() { return false; }

        Bitmap bitmap() { return null; }

        private void outline() {}
    }

    void bind(WalletGiftCell cell) {}

    void unbind(WalletGiftCell cell) {}

    private boolean allowed(Sticker s) { return false; }

    private boolean colorAllowed(Sticker s) { return false; }

    public static boolean isCardBgGift(int currentAccount, String slug) { return false; }

    boolean isColorApplied(TL_wallet.nftItem nft) { return false; }

    boolean isOnCard(TL_wallet.nftItem nft) { return false; }

    void toggleColor(TL_wallet.nftItem nft) {}

    private void toggleColor(Sticker s) {}

    private Sticker ensure(TL_wallet.nftItem nft) { return null; }

    void sync(GramWallet.CollectiblesList list) {}

    private void updateCell(WalletGiftCell cell, Sticker s) {}

    private WalletGiftCell cell(Sticker s) { return null; }

    private RectF tile(Sticker s) { return null; }

    private float artShare(Sticker s) { return 0; }

    private boolean geometry() { return false; }

    private float[] local(float x, float y) { return null; }

    private float[] root(float x, float y) { return null; }

    private float size() { return 0; }

    private float binY() { return 0; }

    void toggle(TL_wallet.nftItem nft) {}

    private void snapHome(Sticker s) {}

    void showMenu(WalletGiftCell cell) {}

    boolean touch(MotionEvent event) { return false; }

    private void claim() {}

    private void abandon() {}

    private void rotate(Sticker s, float x, float y) {}

    private void startDrag(Sticker s, float pointerX, float pointerY) {}

    private void drag(Sticker s, float x, float y) {}

    boolean isInteracting() { return false; }

    private void finishTouch(boolean cancel, float vx, float vy) {}

    private ArrayList<RectF> obstacles() { return null; }

    private static float distanceTo(RectF bounds, float x, float y) { return 0; }

    private float[] fitting(Sticker self, float aimX, float aimY, boolean spread) { return null; }

    private void toss(Sticker s) {}

    private void place(Sticker s, float[] from, float[] to, boolean tossed) {}

    private void evictOverLimit(Sticker placed) {}

    private void home(Sticker s) {}

    private void back(Sticker s) {}

    private void startReveal(Sticker style, boolean fade) {}

    private void clearStyle() {}

    private void save() {}

    private void restore(Sticker s) {}

    private static boolean perched(String saved) { return false; }

    private void putOnCard(Sticker s, TL_stories.MediaAreaCoordinates c, boolean perched) {}

    private void loadCard() {}

    // When the server's card came from outside (its stickers get here whatever the collectibles hold): see sync().
    private long cardLoadedAt;
    // The server refused the card with WALLET_NFT_NOT_OWNED and the stickers haven't been checked against the inventory yet.
    private boolean notOwnedReported;

    private TL_wallet.cardSticker serverSticker(String key) { return null; }

    private void applyCard(TL_wallet.card card) {}

    private void changed() {}

    private void sendCard() {}

    private TL_wallet.card localCard(TL_wallet.setCardStickers req) { return null; }

    private static void updateUserFull(int account, TL_wallet.card card) {}

    private TL_stories.MediaAreaCoordinates toCoordinates(Sticker s) { return null; }

    private static double round(float v) { return 0; }

    private String coordinates(Sticker s) { return null; }

    private static String format(TL_stories.MediaAreaCoordinates c) { return null; }

    private String localSignature() { return null; }

    private static String signature(TL_wallet.card card) { return null; }

    private void applyStyle() {}

    private void wake() {}

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {}
    };

    private static final class Ripple {
        float x, y, age;

        Ripple(float x, float y) {}
    }

    private static final class Spark {
        float x, y, vx, vy, size, life, rot, age;
    }

    private void spawnSparks(float x, float y) {}

    private ArrayList<Sticker> ordered() { return null; }

    private void drawOnCard(Canvas canvas) {}

    /** How much of text is covered by art, eased so a partial overlap already gives the full shadow. */
    private static float coverage(RectF art, RectF text) { return 0; }

    private final RectF stickerBounds = new RectF();
    private final Paint erasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    {
        erasePaint.setColor(Color.BLACK);
        erasePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }


    @Override
    protected void onDraw(Canvas canvas) {}

    private void drawShadow(Canvas canvas, Sticker s, float cx, float cy, float size, float lift, float impact, float presence) {}

    private void drawCurl(Canvas canvas, Sticker s, Bitmap bitmap, float cx, float cy, float n, float curl, float bendScale) {}

    private void drawCurl(Canvas canvas, Bitmap bitmap, float cx, float cy, float n, float curl, float bendScale, float rotation, float curlX, float curlY) {}

    private Sticker hintCandidate() { return null; }

    private final Rect visible = new Rect();

    private boolean fullyShown(WalletGiftCell c) { return false; }

    private boolean stepHint(float dt) { return false; }

    private float[] hintPose(float t) { return null; }

    private static float ease(float t, float from, float to) { return 0; }

    private boolean posed() { return false; }

    void drawHintDemo(Canvas canvas, WalletGiftCell cell) {}

    private void drawHintOutline(Canvas canvas) {}

    private boolean hintOutline() { return false; }

    private Path outlineOf(Sticker s) { return null; }

    private HintView2 hintBubble(int text, boolean closeButton) { return null; }

    private static void pointHint(HintView2 view, float x, float y) {}

    private static void pointHintBelow(HintView2 view, float x, float y) {}

    private static void direct(HintView2 view, int direction) {}

    private void updateHintBubbles(WalletGiftCell cell) {}

    private void dismissHint() {}

    private float selectionSize(Sticker s) { return 0; }

    private Sticker stickerAt(float x, float y) { return null; }

    private boolean handleAt(float x, float y) { return false; }

    private void drawSelection(Canvas canvas) {}

    private float binOpenWidth() { return 0; }

    private float binIconX() { return 0; }

    private void drawBin(Canvas canvas) {}

    private void drawPatterns(Canvas canvas) {}

    private void drawPattern(Canvas canvas, Sticker s, float alpha, float radius, boolean leaving) {}

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {}

    @Override
    protected void onAttachedToWindow() {}

    @Override
    protected void onDetachedFromWindow() {}

    void dispose() {}

    private static float angle(float a) { return 0; }
}
