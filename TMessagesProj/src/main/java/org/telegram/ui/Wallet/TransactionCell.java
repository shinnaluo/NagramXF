package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Region;
import android.os.SystemClock;
import android.graphics.LinearGradient;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.WebFile;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.Stories.UploadingDotsSpannable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class TransactionCell extends FrameLayout implements Theme.Colorable {

    private  int currentAccount;
    private  Theme.ResourcesProvider resourcesProvider;
    private final AvatarDrawable avatarDrawable = new AvatarDrawable();
    private  ImageView iconView;
    private  BackupImageView avatarView;
    /** The clock over the icon of a staking withdrawal waiting for the round to close. */
    private  ImageView badgeView;
    private final GradientDrawable badgeBackground = new GradientDrawable();
    private boolean awaitingPayout;
    private final Runnable payoutTicker = this::updatePayoutCountdown;
    private  TextView titleView;
    private  TextView subtitleView;
    private  TextView dateView;
    private  TextView amountView;
    private  Drawable gramDrawable;
    private  Drawable giftDrawable;
    private  WalletTransactionAmountView transactionAmount;
    private final Paint pendingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path avatarCutout = new Path();
    private final GradientDrawable rowBackground = new GradientDrawable();
    private float pendingProgress;
    private float landingPress;
    private SpringAnimation pressSpring;
    private final WalletSendParticles sparks = new WalletSendParticles();
    private long clockStart;
    private ValueAnimator pendingAnimator;
    private float pendingTarget;
    private boolean liveAmountEligible;
    private boolean sending;
    private boolean flightHeld;
    private boolean sentRipplePlayed;
    private boolean sentRipplePending;
    private TL_wallet.walletTransaction boundTransaction;
    private TL_wallet.walletTransaction boundSource;

    private  LinearLayout nftLayout;
    private  BackupImageView nftImageView;
    private Drawable nftThumbIcon;
    private  LinearLayout nftTextLayout;
    private  TextView nftTitle;
    private  TextView nftText;

    private boolean needDivider;
    private boolean pending;
    private boolean incoming;
    private boolean expandedAddress;

    public TransactionCell(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider) {super(context); }

    private void setIconColor(IconBackgroundColors colors) {}

    public void set(TL_wallet.walletTransaction transaction, SmartWalletAddressFormatter addressFormatter, boolean divider) {}

    /**
     * Gram Earnings withdrawn to the own wallet (payments.withdrawStarsRevenueToWallet): the Earnings history shows
     * such a withdrawal as a wallet transfer to the wallet's address, design "GramEarnings · 1.8 Grams sending".
     */
    public static class EarningsWithdrawPeer extends TL_wallet.walletTransactionPeerAddress {
        public EarningsWithdrawPeer(String address) {}
    }

    /** A shortened address as the design's three chips ({@link WalletAddressChipsSpan}), the full one as text. */
    private CharSequence addressTitle(SmartWalletAddressFormatter addressFormatter, String address) { return null; }

    public static class SmartWalletAddressFormatter {
        private final HashSet<String> addresses = new HashSet<>();
        private final HashMap<String, String> formattedAddresses = new HashMap<>();

        public void add(String address) {}

        public void done() {}

        private void resolve(List<String> addresses, int length) {}

        private static String shorten(String address, int length) { return null; }

        public void clear() {}

        public String format(String address) { return null; }
    }

    @Override
    public void updateColors() {}
    @Override
    public void addColorKeys(HashSet<Integer> colors) {}

    private ShapeDrawable nftThumbBackground;
    /** An on-chain gift operation: the gift's status in bold black under its name, the date below the gift. */
    private boolean nftStatusBold;
    /** The gift's plate is the row's second line, under the title: it may run under the amount, as in the designs. */
    private boolean nftUnderTitle;

    private void setDateBelowNft(boolean below) {}

    private static int getNftThumbBackgroundColor(TransactionCell cell) { return 0; }

    private static void setNftThumbBackgroundColor(TransactionCell cell, int color) {}

    boolean isRaised() { return false; }

    private void updatePendingBackground() {}

    boolean matches(TL_wallet.walletTransaction transaction) { return false; }

    WalletDiamondView getPendingDiamond() { return null; }

    void holdForFlight(boolean hold) {}

    private void animatePending(float target, boolean animated) {}

    private void setPendingProgress(float value) {}

    void playLanding(float velocityDpPerSecond) {}

    private void applyLandingPress() {}

    private void cancelLanding() {}

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) { return false; }

    @Override
    protected void dispatchDraw(Canvas canvas) {}

    private void drawClockHand(Canvas canvas, float degrees, float length) {}

    private static CharSequence stakingSubtitle(TL_wallet.WalletStakingAction action) { return null; }

    private void updatePayoutCountdown() {}

    @Override
    protected void onDetachedFromWindow() {}

    @Override
    protected void onAttachedToWindow() {}

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

    @Override
    protected void onDraw(Canvas canvas) {}

    private static CharSequence formatAmount(boolean incoming, long grams) { return null; }

    public static class Factory extends UItem.UItemFactory<TransactionCell> {
        static { setup(new Factory()); }

        private static class TransactionSnapshot extends TL_wallet.walletTransaction {
             TL_wallet.walletTransaction source;

            TransactionSnapshot(TL_wallet.walletTransaction source) {}
        }

        static TL_wallet.walletTransaction sourceOf(TL_wallet.walletTransaction transaction) { return null; }

        static boolean sameTransaction(TL_wallet.walletTransaction a, TL_wallet.walletTransaction b) { return false; }

        @Override
        public TransactionCell createView(Context context, RecyclerListView listView, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) { return null; }

        @Override
        public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView listView) {}

        public static UItem of(TL_wallet.walletTransaction transaction, SmartWalletAddressFormatter addressFormatter) { return null; }

        @Override
        public boolean equals(UItem a, UItem b) { return false; }

        @Override
        public boolean contentsEquals(UItem a, UItem b) { return false; }

        @Override
        public boolean isClickable() { return false; }
    }

}
