package org.telegram.ui.TON;

import static org.telegram.messenger.AndroidUtilities.dp;
import org.telegram.utils.glass.BaseFragmentSimpleGlass;
import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.ui.Stars.StarsIntroActivity.formatStarsAmount;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BillingController;
import org.telegram.messenger.BirthdayController;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.utils.tlutils.AmountUtils;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.AccountFrozenAlert;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BackDrawable;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.AnimatedTextView;
import org.telegram.ui.Components.BottomSheetWithRecyclerListView;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.FireworksOverlay;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.Premium.StarParticlesView;
import org.telegram.ui.Gifts.GiftRecipientSheet;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.SiblingRecyclerPagerLayout;
import org.telegram.ui.Components.blur3.drawable.color.impl.BlurredBackgroundProviderImpl;
import org.telegram.ui.Components.blur3.utils.Blur3Utils;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.GradientHeaderActivity;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.Stars.BotStarsActivity;
import org.telegram.ui.Stars.BotStarsController;
import org.telegram.ui.Stars.ExplainStarsSheet;
import org.telegram.ui.Stars.StarsController;
import org.telegram.ui.Stars.StarsIntroActivity;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;
import org.telegram.ui.bots.ChannelAffiliateProgramsFragment;
import org.telegram.ui.Wallet.WalletDiamondView;

import java.util.ArrayList;

import me.vkryl.android.animator.BoolAnimator;

public class TONIntroActivity extends GradientHeaderActivity implements NotificationCenter.NotificationCenterDelegate {

    private FrameLayout aboveTitleView;
    private WalletDiamondView iconTextureView;

    private StarsIntroActivity.StarsTransactionsLayout transactionsLayout;
    private SiblingRecyclerPagerLayout scrollCoordinator;
    private View transactionsBoundary;
    private View listTopOverlay;
    private BoolAnimator actionBarShownAnimator;
    private BoolAnimator tabsPinnedAnimator;
    private BoolAnimator headerVisibleAnimator;
    private int transactionsRow = RecyclerView.NO_POSITION;
    private int contentInsetTop;
    private int contentInsetBottom;
    private boolean receivedInsets;
    private boolean savedTransactionsPinned;
    private final Runnable alignTransactionsBoundary = () -> {
        if (scrollCoordinator != null && transactionsRow != RecyclerView.NO_POSITION) {
            scrollCoordinator.alignCommonBoundaryToPin();
        }
    };
    private View emptyLayout;
    private FireworksOverlay fireworksOverlay;

    private  boolean allowTopUp;
    private LinearLayout balanceLayout;
    private LinearLayout starBalanceLayout;
    private SpannableStringBuilder starBalanceIcon;
    private AnimatedTextView starBalanceTextView;
    private AnimatedTextView starBalanceTitleView;

    private LinearLayout buttonsLayout;
    private ButtonWithCounterView withdrawButton;

    public static boolean allowTopUp() { return false; }

    public TONIntroActivity() {}

    @Override
    public boolean onFragmentCreate() { return false; }

    @Override
    public void onFragmentDestroy() {}

    private boolean hadTransactions;
    @Override
    public void didReceivedNotification(int id, int account, Object... args) {}

    @Override
    public int getNavigationBarColor() { return 0; }

    @Override
    protected boolean useSimpleActionBar() { return false; }

    @Override
    public View createView(Context context) { return null; }

    private void updateBalance() {}

    private boolean buttonsShown;
    private boolean walletWithdraw;
    private void updateButtons(boolean show, boolean animated) {}

    @Override
    protected LinearLayoutManager createMainLayoutManager(Context context) { return null; }

    @Override
    protected void onHeaderCollapseProgress(float progress) {}

    @Override
    protected void attachMainList(Context context) {}

    private void configureTransactionsGlass() {}

    private void updateListTopOverlaySize() {}

    private void updateListTopOverlayTranslation() {}

    @Override
    protected void onHeaderBackgroundVisibilityChanged(boolean visible) {}

    @Override
    protected View getMainScrollLayer() { return null; }

    @Override
    protected float getMainListOffsetY() { return 0; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}

    private void applyScrollInsets() {}

    @Override
    public void saveScrollPosition() {}

    @Override
    public void applyScrolledPosition(boolean ignorePaddingView) {}

    @Override
    public boolean isSwipeBackEnabled(MotionEvent event) { return false; }

    /** Returns whether transaction tabs are currently pinned under the ActionBar. */
    public boolean attachedTransactionsLayout() { return false; }

    @Override
    protected boolean usesActionBarFadeBackground() { return false; }

    @Override
    protected boolean drawActionBarShadow() { return false; }

    @Override
    public StarParticlesView createParticlesView() { return null; }

    public static StarParticlesView makeParticlesView(Context context, int particlesCount, int type) { return null; }

    @Override
    public void onResume() {}

    @Override
    public void onPause() {}

    @Override
    protected View getHeader(Context context) { return null; }

    private UniversalAdapter adapter;
    @Override
    protected RecyclerView.Adapter<?> createAdapter() { return null; }

    private boolean expanded = false;
    private final int BUTTON_EXPAND = -1;
    private final int BUTTON_GIFT = -2;
    private final int BUTTON_SUBSCRIPTIONS_EXPAND = -3;
    private final int BUTTON_AFFILIATE = -4;

    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

    public void onItemClick(UItem item, int position) {}

    public static class StarsNeededSheet extends BottomSheetWithRecyclerListView implements NotificationCenter.NotificationCenterDelegate {
        private  AmountUtils.Amount requiredAmount;

        private  HeaderView headerView;
        private  FrameLayout footerView;
        private  ButtonWithCounterView closeButton;
        private Runnable whenPurchased;

        private int lastThemedBackgroundColor;

        @Override
        public void onThemeColorsChanged() {}

        @Override
        public void didReceivedNotification(int id, int account, Object... args) {}

        @Override
        public void show() {}

        @Override
        public void dismissInternal() {}

        public StarsNeededSheet(
            Context context,
            Theme.ResourcesProvider resourcesProvider,
            AmountUtils.Amount requiredAmount,
            Runnable whenPurchased
        ) {super(context, null, false, false, false, resourcesProvider); }

        @Override
        protected CharSequence getTitle() { return null; }

        private UniversalAdapter adapter;
        @Override
        protected RecyclerListView.SelectionAdapter createAdapter(RecyclerListView listView) { return null; }

        private boolean expanded;

        public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

        public void onItemClick(UItem item, UniversalAdapter adapter) {}

        @Override
        public void dismiss() {}

        public static class HeaderView extends LinearLayout {
            private  FrameLayout topView;
            public  StarParticlesView particlesView;
            public  WalletDiamondView iconView;
            public  TextView titleView;
            public  TextView subtitleView;

            public HeaderView(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider) {super(context); }
        }
    }
}
