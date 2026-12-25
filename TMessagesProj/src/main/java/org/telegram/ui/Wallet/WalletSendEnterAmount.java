package org.telegram.ui.Wallet;

import org.telegram.messenger.FileLog;
import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.DialogInterface;
import android.graphics.Canvas;
import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.ReplacementSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.WindowInsetsCompat;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BotWebViewVibrationEffect;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.AlertDialogDecor;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.MessageDrawable;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AnimatedColor;
import org.telegram.ui.Components.AnimatedFloat;
import org.telegram.ui.Components.AnimatedTextView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LinkSpanDrawable;
import org.telegram.ui.Components.LoadingSpan;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Components.TextStyleSpan;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class WalletSendEnterAmount extends UniversalFragment implements NotificationCenter.NotificationCenterDelegate {

    public static class AmountInputView extends FrameLayout implements Theme.Colorable {

        private int cursorColorKey = Theme.key_featuredStickers_addButton;

        @Override
        public void updateColors() {}
        public static final long ANIMATION_DURATION_MS = 320;
        public static final float ANIMATION_MOVE_AMPLITUDE = .1f;
        public static final float ANIMATION_START_SCALE = .5f;
        public static final Interpolator ANIMATION_INTERPOLATOR = CubicBezierInterpolator.EASE_OUT_QUINT;

        private  LinearLayout row;
        private  EditTextBoldCursor editText;
        private  WalletDiamondView diamondView;
        private  FrameLayout prefixContainer;
        private  TextView symbolView;
        private  AnimatedTextView currencyView;
        private ValueAnimator prefixAnimator;
        private SpringAnimation symbolWobble, diamondWobble;
        private boolean currencyInitialized, showingCurrency, showingSymbol;
        private int prefixTargetWidth;
        private  Theme.ResourcesProvider resourcesProvider;
        private  boolean walletAmountStyle;
        private final ArrayList<AmountCharacterSpan> characters = new ArrayList<>();
        private ValueAnimator animator;
        private float animationProgress = 1f;
        private float displayWidth;
        private String previousRaw = "";
        private final ArrayList<DisappearingGlyph> disappearing = new ArrayList<>();
        private float emptyFromWidth;
        private float emptyFromOrigin;
        private float animationStartScale = ANIMATION_START_SCALE;
        private String groupingSeparator = ",";
        private String decimalSeparator = ".";
        private boolean settingAmount;

        public AmountInputView(Context context, Theme.ResourcesProvider resourcesProvider) {this(context, resourcesProvider, true); }

        private AmountInputView(Context context, Theme.ResourcesProvider resourcesProvider, boolean walletAmountStyle) {super(context); }

        public EditTextBoldCursor getEditText() { return null; }

        public void setAmountText(String text) {}

        public WalletDiamondView getDiamondView() { return null; }

        public AnimatedTextView getCurrencyView() { return null; }

        public void setIntroProgress(float progress, float revealProgress, boolean finished) {}

        public void setCurrency(GramWallet wallet, boolean inCurrency) {}

        public void setScaleProperty(float amplitude) {}

        private void animatePrefix(boolean animated) {}

        private SpringAnimation wobblePrefix(View view, float angle) { return null; }

        private SpringAnimation wobbleDiamond(float angle) { return null; }

        private void finishPrefixTransition() {}

        private void updateCharacters(Editable text) {}

        private void refreshCharacterLayout() {}

        private void finishAnimation() {}

        private float movementProgress() { return 0; }

        private class DisappearingGlyph {
             String glyph;
             boolean fraction;
             GlyphMotion motion;

            DisappearingGlyph(String glyph, boolean fraction, GlyphMotion previous) {}
        }

        private class GlyphMotion {
            private  float fromX, toX, fromAlpha, fromScale, fromY;
            private  boolean exiting;
            private  long appearanceStart;

            GlyphMotion(GlyphMotion previous, float toX) {this(previous, toX, false); }

            GlyphMotion(GlyphMotion previous, float toX, boolean exiting) {}

            private GlyphMotion(float x, float alpha, float scale, float y) {}

            private GlyphMotion(float x, GlyphMotion previous) {}

            private float appearanceProgress() { return 0; }

            private float x() { return 0; }

            GlyphMotion snapshot() { return null; }

            void draw(Canvas canvas, Paint paint, String glyph, float origin, int baseline) {}
        }

        private class AmountCharacterSpan extends ReplacementSpan {
            private  String glyph, groupingGlyph;
            private  boolean comma, fraction;
            private float currentOffset;
            private int fromAdvance, toAdvance;
            private GlyphMotion glyphMotion, commaMotion;

            AmountCharacterSpan(String glyph, boolean comma, boolean fraction) {}

            private int advance() { return 0; }

            private float fullWidth(Paint paint) { return 0; }

            @Override
            public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) { return 0; }

            @Override
            public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x,
                             int top, int y, int bottom, @NonNull Paint paint) {}
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}

        @Override
        protected void onDetachedFromWindow() {}
    }

    private TL_wallet.walletUserAddress recipient;
    private TLRPC.User recipientUser;
    private String recipientAddress;
    private String recipientDomain;
    private boolean loadingRecipient;

    public String getAddress() { return null; }
    public byte[] getPublicKey() { return null; }

    private long initAmount = 0;
    private WalletRecipientView addressInfoLayout;
    private LinearLayout center;
    private FrameLayout centerBottomContainer;
    private LinearLayout centerBottom;
    private AmountInputView amountInput;
    private android.graphics.drawable.ShapeDrawable usdPillDrawable;
    private MessageDrawable commentBackgroundDrawable;

    private void applyThemeColorsHook() {}
    private EditTextBoldCursor amountEdit;
    private boolean pendingAmountKeyboard;
    private final Runnable showAmountKeyboard = this::showPendingAmountKeyboard;
    private final ViewTreeObserver.OnWindowFocusChangeListener amountWindowFocusListener = hasFocus -> {
        if (hasFocus && pendingAmountKeyboard && amountEdit != null) {
            amountEdit.removeCallbacks(showAmountKeyboard);
            amountEdit.post(showAmountKeyboard);
        }
    };

    private void showPendingAmountKeyboard() {}
    private CharSequence currencyExchangeIcon;
    private CharSequence gramAmountIcon;
    private AnimatedTextView usdView;
    private TextView depositFundsView;
    private TextView commentView;
    private LinkSpanDrawable.LinksTextView insufficientFundsView;
    private TextView balanceView;
    private SpannableString feeArrow;
    private TextView feeView;
    private SpannableString feeViewLoading;
    private boolean feeVisible;
    private boolean hasEnteredAmount;
    private float feeVisibilityProgress;
    private ValueAnimator feeVisibilityAnimator;
    private LinearLayout bottomContainer;
    private SpringAnimation introAnimator;
    private float introProgress;
    private float introRevealProgress;
    private ButtonWithCounterView sendButton;
    private long fee = -1;
    private boolean openChat;

    private String comment;
    private boolean comment_encrypted = true;

    private int bottomInset;
    private int keyboardInset;
    private boolean inputInCurrency;

    public WalletSendEnterAmount(TLRPC.User user) {}

    public WalletSendEnterAmount(String address) {this(UserConfig.selectedAccount, address); }

    public WalletSendEnterAmount(int account, String address) {}

    public WalletSendEnterAmount setRecipientDomain(String domain) { return null; }

    public WalletSendEnterAmount setAmount(long nanos) { return null; }

    public WalletSendEnterAmount setComment(String comment, boolean encrypted) { return null; }

    public WalletSendEnterAmount setAllowOpenChat() { return null; }

    @Override
    protected CharSequence getTitle() { return null; }

    @Override
    public View createView(Context context) { return null; }

    private void startIntroAnimation() {}

    private void finishIntroAnimation() {}

    private void updateIntroGeometry() {}

    private boolean centerBottomVisible;
    private void updateCenterBottom() {}

    private void updateAddressInfo() {}

    private void showError(boolean show, boolean insufficientFunds) {}

    private void loadFee() {}

    private void openAddCommentAlert() {}

    @Override
    public boolean onFragmentCreate() { return false; }

    @Override
    public void onFragmentDestroy() {}

    @Override
    public void onTransitionAnimationStart(boolean isOpen, boolean backward) {}

    @Override
    public void onTransitionAnimationEnd(boolean isOpen, boolean backward) {}

    @Override
    public void onResume() {}

    @Override
    public void onPause() {}

    private void hideAmountKeyboard() {}

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {}

    private CharSequence createTitle() { return null; }

    private String shortenAddress(String value) { return null; }

    private DecimalFormat gramsTextFormat;
    private String getGramsText() { return null; }

    private String getGramsInputText(long amount) { return null; }

    private DecimalFormat gramsPreviewFormat;
    private String getGramsPreviewText(long amount) { return null; }

    private static final float PREVIEW_FRACTION_SCALE = 12.0f / 14.0f;

    private CharSequence getGramsPreview(long amount) { return null; }

    private CharSequence getCurrencyPreviewText(GramWallet wallet, long amount) { return null; }

    private char getCurrencyDecimalSeparator() { return 0; }

    private static void setPreviewFractionSpan(SpannableStringBuilder text, int start, int end, char decimalSeparator) {}

    private long getGramNanoAmount() { return 0; }

    private void switchInputMode() {}

    private void updateInputModeViews() {}

    private int getCurrencyAmountFractionDigits(BigDecimal currencyPerGram) { return 0; }

    private String formatCurrencyInput(long nanograms, BigDecimal currencyPerGram) { return null; }

    private BigDecimal getCurrencyPerGram() { return null; }

    private int getCurrencyFractionDigits() { return 0; }

    private TL_wallet.currencyRate getSelectedCurrencyRate() { return null; }

    private void updateAmount() {}

    private int shakeDp = 6;
    private boolean sendingToUser;
    private TL_wallet.walletTransaction queuedTransaction;
    private WalletActivity sendDestination;
    private WalletSendTransition sendTransition;
    private ChatActivity chatSendDestination;
    private WalletChatSendTransition chatSendTransition;

    @Override
    public AnimatorSet onCustomTransitionAnimation(boolean isOpen, Runnable callback) { return null; }

    private void send() {}

    private void returnToChat() {}

    private void returnToWallet() {}

    private BigDecimal parseAmount(String value) { return null; }

    private void updateFeeVisibility(boolean visible) {}

    private void setFeeVisibilityProgress(float progress) {}

    private void updateBalance() {}

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {}

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }

    @Override
    public boolean isSupportEdgeToEdge() { return false; }

    @Override
    public WindowInsetsCompat onInsetsInternal(@NonNull View view, @NonNull WindowInsetsCompat windowInsets) { return null; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}

    private void updateCenterGeometry() {}

    private int lastBottom;
    private void updateBottomLayout() {}

    private int lastBottomContainerColor;

    @Override
    public void onThemeColorsChanged() {}
}
