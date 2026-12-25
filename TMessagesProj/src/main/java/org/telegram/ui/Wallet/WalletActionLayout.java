package org.telegram.ui.Wallet;

import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.app.ActivityManager;
import android.view.ViewGroup;
import android.animation.ValueAnimator;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import android.graphics.CornerPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.RelativeSizeSpan;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedFloat;
import org.telegram.ui.Components.ButtonBounce;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LoadingDrawable;
import org.telegram.ui.Components.RLottieDrawable;
import org.telegram.ui.Components.Premium.GLIcon.WalletDiamondTextureView;
import org.telegram.ui.Components.Text;
import org.telegram.ui.Components.TextStyleSpan;
import org.telegram.ui.Components.spoilers.SpoilerEffect;
import org.telegram.ui.Gifts.GiftSheet;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Stack;

public class WalletActionLayout {

    private  View parentView;
    private  Theme.ResourcesProvider resourcesProvider;
    private final ArrayList<SpoilerEffect> commentSpoilers = new ArrayList<>();
    private final Stack<SpoilerEffect> commentSpoilersPool = new Stack<>();
    private boolean spoilersSuppressed;
    private final RectF cardRect = new RectF();
    private final RectF loadingRect = new RectF();
    private final Path loadingPath = new Path();
    private  Drawable cardDrawable;
    private final Path cardClip = new Path();
    private  WalletCardMotion cardMotion;
    private  RLottieDrawable gramDrawable;
    private WalletDiamondTextureView diamondSurface;
    private boolean surfaceEnabled, surfaceFailed;
    private float surfaceOriginX, surfaceOriginY;
    private float spinOffset, spinSpeed;
    private float sentSpinMomentum;
    private static final float SENT_SPIN_DECAY = .75f;
    private final WalletSendParticles sentParticles = new WalletSendParticles();
    private long spinUpdated;
    private static final float IDLE_SPEED = (float) (2 * Math.PI / 18 * 1.70775);
    private final Rect diamondBounds = new Rect();
    private int diamondPointer = MotionEvent.INVALID_POINTER_ID;
    private float diamondX, diamondY, diamondYaw, diamondPitch, diamondScale = 1f;
    private boolean diamondReturning;
    private boolean diamondHeldForFlight;
    private SpringAnimation diamondSpring;
    private ValueAnimator diamondReturn;
    private boolean gramAnimationStarted;
    private static final int RIBBON_SENT_COLOR = 0xFF15BE00;

    private  GiftSheet.RibbonDrawable ribbon;
    private  AnimatedFloat ribbonColorAnimation;
    private  AnimatedFloat ribbonRevealAnimation;
    private final Paint ribbonHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean ribbonHighlightPending;
    private long ribbonHighlightStarted;
    private static final long RIBBON_HIGHLIGHT_DELAY = 500;
    private static final long RIBBON_HIGHLIGHT_DURATION = 600;
    private final Paint sendingClockPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private long sendingClockStarted;
    private  AnimatedFloat sendingClockReveal;
    private float sendingGradientRotation;
    private long sendingGradientUpdated;
    private int ribbonColorFrom;
    private int ribbonColorTo;
    private int ribbonColorCurrent;
    private final Path ribbonInnerStrokePath = new Path();
    private final Paint ribbonInnerStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private  ButtonBounce bounce;
    private SpringAnimation sentSpring;
    private float sentScale = 1f;
    private SpringAnimation landingSpring;
    private float landingPress;
    private LoadingDrawable loadingDrawable;
    private long highlightShimmerStarted;
    private boolean highlightShimmerDisappearing;

    private boolean out;
    private boolean wasSending;
    private boolean waitingForReceive;
    private ValueAnimator receiveAnimator;
    private Runnable onReceiveAnimationEnd;
    private TLRPC.TL_messageActionGramTransfer action;
    private boolean preparingCommentRevealed;
    private Text amountText;
    private Text addressText;
    private Text peerLinkText;
    private Text commentText;
    private boolean touchCaptured;
    private Runnable onClick;

    private static final int CARD_NUMBER_COLOR = 0xFF0145D0;
    private static final int NAME_COLOR = 0xFF5DE3FF;
    private static final int BACKDROP_BITMAP_SIZE = 96;
    private final Matrix backdropShaderMatrix = new Matrix();
    private int textColor = NAME_COLOR;
    private final CharacterStyle unitColorSpan = new CharacterStyle() {
        @Override
        public void updateDrawState(TextPaint tp) {}
    };
    private int cardAccount = -1;
    private long cardUserId;
    private int observingAccount = -1;
    private TL_stars.starGiftAttributeBackdrop cardBackdrop, cardBackdropFrom;
    private final Paint cardBackdropPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardBackdropFromPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private  AnimatedFloat cardBackdropAnimation;
    private final NotificationCenter.NotificationCenterDelegate userInfoObserver = (id, account, args) -> {
        if (id == NotificationCenter.userInfoDidLoad && account == cardAccount && cardUserId != 0
                && args.length > 1 && args[0] instanceof Long && (Long) args[0] == cardUserId) {
            setCardBackdrop(getCardBackdrop((TLRPC.UserFull) args[1]), true);
        }
    };

    public WalletActionLayout(View parentView) {this(parentView, null); }

    public WalletActionLayout(View parentView, Theme.ResourcesProvider resourcesProvider) {}

    /**
     * Colors the card with the wallet card backdrop of the given user, or keeps it stock blue for 0.
     * Waits for the user full to load if it isn't cached yet.
     */
    public void setCardUser(int account, long userId, boolean animated) {}

    private void updateUserInfoObserver() {}

    private static TL_stars.starGiftAttributeBackdrop getCardBackdrop(TLRPC.UserFull userFull) { return null; }

    private static boolean sameBackdrop(TL_stars.starGiftAttributeBackdrop a, TL_stars.starGiftAttributeBackdrop b) { return false; }

    private void setCardBackdrop(TL_stars.starGiftAttributeBackdrop backdrop, boolean animated) {}

    private static Shader createBackdropShader(TL_stars.starGiftAttributeBackdrop backdrop) { return null; }

    private void drawBackdrop(Canvas canvas, float half, Paint paint) {}

    private static int getNameColor(TL_stars.starGiftAttributeBackdrop backdrop) { return 0; }

    private static int getCardNumberColor(TL_stars.starGiftAttributeBackdrop backdrop) { return 0; }

    public void set(boolean out, TLRPC.TL_messageActionGramTransfer action) {}

    public void set(boolean out, TLRPC.TL_messageActionGramTransfer action, String peerLink) {}

    public void set(boolean out, TLRPC.TL_messageActionGramTransfer action, String peerLink, int sendState) {}

    public void set(boolean out, TLRPC.TL_messageActionGramTransfer action, String peerLink, int sendState, boolean messageChanged) {}

    public void set(boolean out, TLRPC.TL_messageActionGramTransfer action, String peerLink, int sendState, boolean messageChanged, boolean waitingForReceive) {}

    public int getWidth() { return 0; }

    public int getHeight() { return 0; }

    private float getCardScaleX() { return 0; }

    private float getCardScaleY() { return 0; }

    private float getCardOffsetY() { return 0; }

    public void applyCardTransform(Canvas canvas, float x, float y) {}

    private void invalidateCardBackground() {}

    private void invalidateCard() {}

    public void draw(Canvas canvas) {}

    public boolean playReceiveAnimation(Runnable onEnd) { return false; }

    private void finishReceiveAnimation() {}

    void playLanding(float velocityDpPerSecond) {}

    private void resetLanding() {}

    private void animateSentBounce() {}

    private void resetSentBounce() {}

    public void animateHighlight() {}

    private void ensureLoadingDrawable() {}

    private float getDiamondRestingYaw() { return 0; }

    private float getDiamondRestingPitch() { return 0; }

    private void updateDiamondPose() {}

    public void setSurfaceOrigin(float x, float y) {}

    void holdDiamondForFlight(boolean hold) {}

    float getFlightYaw() { return 0; }

    float getFlightPitch() { return 0; }

    public View getDiamondSurface() { return null; }

    public void setSurfaceEnabled(boolean enabled) {}

    private void updateSendingGradient() {}

    private void drawSendingClock(Canvas canvas, float alpha) {}

    private void resetRibbonHighlight() {}

    private void forceRibbonReveal(float progress) {}

    private void drawRibbonHighlight(Canvas canvas, float revealProgress) {}

    private boolean ribbonFailed;

    private void drawRibbon(Canvas canvas, float revealProgress) {}

    public boolean onTouchEvent(float offsetX, float offsetY, MotionEvent event) { return false; }

    public void setOnClickListener(Runnable onClick) {}

    public boolean isDiamondDragging() { return false; }

    public boolean isDiamondTouch(float x, float y) { return false; }

    private boolean onDiamondTouch(float offsetX, float offsetY, MotionEvent event) { return false; }

    private void animateDiamondScale(float scale) {}

    private void releaseDiamond() {}

    private void resetDiamond() {}

    public void setSpoilersSuppressed(boolean suppressed) {}

}
