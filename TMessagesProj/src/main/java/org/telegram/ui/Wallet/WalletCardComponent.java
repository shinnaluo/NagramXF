package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BillingController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.Components.AnimatedTextView;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ColoredImageSpan;

public class WalletCardComponent extends FrameLayout implements NotificationCenter.NotificationCenterDelegate {

    private static final int CARD_NUMBER_FONT_WEIGHT = 400;
    private static final int QR_BUTTON_RIGHT_PADDING = 46;
    private static final float QR_BUTTON_WIDTH = 48f;
    // Design-space tops of the balance and fiat lines; baselines match the design
    // (the balance font sits higher in its line than the design font).
    private static final float BALANCE_TOP = 71f;
    private static final float USD_BALANCE_TOP = 101f;
    private static Typeface cardNumberTypeface;
    private static Typeface cardHolderTypeface;

    private boolean diamondOnCard;
    private float balanceDrawScale = 1f;
    private final Matrix balanceDiamondTransform = new Matrix();
    private final Matrix inverseDiamondFaceTransform = new Matrix();
    private final Matrix nextDiamondTransform = new Matrix();
    private final RectF diamondDrawBounds = new RectF();
    private final RectF diamondCardBounds = new RectF();
    private float diamondStickerFallback;
    private boolean hasBalanceDiamondTransform;
    // Temporary material comparison: all wallet cards use the optimized Canvas renderer.


    private float additionalTilt;
    private float gyroscopeTiltScale = 1.0f;
    private final Matrix faceProjectionMatrix = new Matrix();
    private final Matrix targetTransformMatrix = new Matrix();
    private final Matrix inverseTargetTransformMatrix = new Matrix();
    private View cardView;
    private FrameLayout frontFace;
    private OnClickListener cardClickListener;
    private  TextView cardHolderView;
    private  View cardNumberView;
    private final Paint cardNumberPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
    private float numberStickerShadow;
    private final org.telegram.ui.Components.AnimatedFloat numberShadowAnimated = new org.telegram.ui.Components.AnimatedFloat(
            this::onNumberShadowFrame, 0, 240, CubicBezierInterpolator.EASE_OUT_QUINT);
    private  View balanceAnchor;
    private  LinearLayout balanceLayout;
    private  AnimatedTextView balanceView;
    private  AnimatedTextView usdBalanceView;
    private  FrameLayout.LayoutParams balanceCardLayoutParams;
    private String cardNumber;
    private int cardIconResId;
    private int qrButtonRightPadding;
    private float balanceTransitionProgress;
    private float balanceActionBarWidth;

    private int currentAccount = UserConfig.selectedAccount;
    private GramWallet wallet;

    public WalletCardComponent(Context context) {this(context, false, R.drawable.wallet_card_qr, QR_BUTTON_RIGHT_PADDING); }

    public WalletCardComponent(Context context, boolean use2D) {this(context, use2D, R.drawable.wallet_card_qr, QR_BUTTON_RIGHT_PADDING); }

    public WalletCardComponent(Context context, boolean use2D, int cardIconResId) {this(context, use2D, cardIconResId, QR_BUTTON_RIGHT_PADDING); }

    public WalletCardComponent(
            Context context,
            boolean use2D,
            int cardIconResId,
            int qrButtonRightPadding
    ) {super(context); }

    /** Opt in only for the main wallet screen; other cards retain the text icon. */
    public void setDiamondOnCard(boolean enabled) {}

    private float[] stickerStyle;

    float[] getStickerStyle() { return null; }

    int stickerColor(int color) { return 0; }

    private float balanceCardScale() { return 0; }

    java.util.ArrayList<RectF> getStickerObstacles() { return null; }

    void getQrButtonPath(android.graphics.Path path, float width, float height) {}

    void setStickerImpact(float scale) {}

    private int kickSignX, kickSignY;

    /** Tilts the card by a sticker's impact: h/v are -1..1 with positive pushing the right/bottom edge away. */
    void setStickerKick(float h, float v) {}

    /** Stickers go below the balance and holder so these stay readable on top. */
    int getStickerLayerIndex() { return 0; }

    /** Targets, 0..1 per text: how much a sticker under it should darken its shadow. */
    private float balanceStickerShadow, holderStickerShadow;
    private final org.telegram.ui.Components.AnimatedFloat balanceShadowAnimated = new org.telegram.ui.Components.AnimatedFloat(
            this::onBalanceShadowFrame, 0, 240, CubicBezierInterpolator.EASE_OUT_QUINT);
    private final org.telegram.ui.Components.AnimatedFloat holderShadowAnimated = new org.telegram.ui.Components.AnimatedFloat(
            this::onHolderShadowFrame, 0, 240, CubicBezierInterpolator.EASE_OUT_QUINT);
    // The flat diamond takes over whenever the balance is shadowed, so it can carry the shadow too.
    private final org.telegram.ui.Components.AnimatedFloat diamondFallbackAnimated = new org.telegram.ui.Components.AnimatedFloat(
            this::onDiamondFallbackFrame, 0, 240, CubicBezierInterpolator.EASE_OUT_QUINT);
    private float diamondFallback;

    private WalletDiamondSprite diamondSprite;

    private void updateDiamondSpriteTint() {}

    private void onBalanceShadowFrame() {}

    private void onHolderShadowFrame() {}

    private void onDiamondFallbackFrame() {}

    private void onNumberShadowFrame() {}

    /** Card number laid out in a 1640x1000 design space mapped onto the face. */
    private void drawCardNumber(Canvas canvas, float t) {}

    void setStickerTextShadow(float balance, float holder, float diamond, float number) {}

    /** Set while text is redrawn for its outline shadow; images in it are already drawn. */
    private boolean outlineShadowPass;

    private interface ShadowLayer {
        void set(float radius, float dx, float dy, int color);
    }

    /** Draws text with a soft drop shadow, then again with a tight centered outline shadow as t (sticker under it) grows. */
    private void drawStickerShadowed(float t, ShadowLayer shadow, Runnable draw) {}

    void setStickerStyle(float[] style) {}

    public FrameLayout getFrontFace() { return null; }

    public View getBalanceAnchor() { return null; }

    public LinearLayout getBalanceLayout() { return null; }

    public AnimatedTextView getBalanceView() { return null; }

    public void setBalanceTransition(float progress, float actionBarWidth) {}

    /** Maps the moving balance back onto the card face for the diamond crossfade. */
    public void setBalanceDiamondTransform(Matrix faceToOverlay, Matrix balanceToOverlay) {}

    public AnimatedTextView getUsdBalanceView() { return null; }

    public TextView getCardHolderView() { return null; }

    boolean isBackFacing() { return false; }

    void whenMaterialReady(Runnable action) {}

    public void setCardHolder(CharSequence holder) {}

    public void setCardNumber(String formattedNumber) {}

    /** Maps design-space face coordinates, including its canvas projection, into target. */
    public boolean getFrontFaceTransform(View target, Matrix result) { return false; }

    static void transformToRoot(View view, Matrix result) {}

    public void setOnFrontContentPresented(Runnable callback) {}

    public void attachBalanceToCard() {}

    public boolean isUse2D() { return false; }

    public void setCardOnClickListener(OnClickListener listener) {}

    public void setCardIcon(int drawableResId) {}


    /** Adds a vertical tilt in degrees to the live sensor and drag rotation. */
    public void setAdditionalTilt(float tilt) {}

    /** Scales sensor tilt: 0 disables it, 0.5 applies half, and 1 applies full tilt. */
    public void setUseGyroscope(float t) {}

    public float getCardRotationX() { return 0; }

    public float getCardRotationY() { return 0; }

    @Override
    protected void onAttachedToWindow() {}

    @Override
    protected void onDetachedFromWindow() {}

    public void update(GramWallet currentWallet) {}

    public void listen(int currentAccount, GramWallet wallet) {}

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {}

    static SpannableStringBuilder formatBalance(long nanotons) { return null; }

    ColoredImageSpan createBalanceDiamondSpan() { return null; }

    public void setProfileCard(int account, TLRPC.User user, TL_wallet.card profileCard) {}

    private void setWalletBalance(GramWallet wallet, long nanotons) {}

    private void setCardBalance(int account, long nanotons) {}

    static String formatAddress(String address) { return null; }

    private void createCardImplementation() {}

    static String formatCardAddress(String formattedAddress) { return null; }

    private static Typeface getCardHolderTypeface(Context context) { return null; }

    private static Typeface getCardNumberTypeface(Context context) { return null; }
}
