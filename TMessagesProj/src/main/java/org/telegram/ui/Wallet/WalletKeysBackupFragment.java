package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.getAccountInProduction;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.net.Uri;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_toncenter;
import org.telegram.ui.ActionBar.AlertDialog;
 import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LoadingSpan;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.TopViewCell;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.PremiumFeatureCell;
import org.telegram.ui.PremiumPreviewFragment;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;

public class WalletKeysBackupFragment extends UniversalFragment implements NotificationCenter.NotificationCenterDelegate {

    private final ArrayList<GramWallet.PreparedDisableBackup> preparedBackups = new ArrayList<>();
    private boolean destroyed;

    @Override
    protected CharSequence getTitle() { return null; }

    @Override
    public View createView(Context context) { return null; }

    @Override
    public boolean onFragmentCreate() { return false; }

    @Override
    public void onFragmentDestroy() {}

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {}

    private final int BTN_RECOVERY_PHRASE = 1;
    private final int BTN_ENABLE_BACKUP = 2;
    private final int BTN_DISABLE_BACKUP = 3;
    private final int BTN_DELETE = 4;

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

    public static void showRecoveryPhraseLearnAlert(Context context, Theme.ResourcesProvider resourcesProvider, Utilities.Callback<Utilities.Callback<String>> onShow) {}

    public static void showRecoveryPhraseAlert(Context context, ArrayList<String> words, Theme.ResourcesProvider resourcesProvider, Utilities.Callback<Utilities.Callback<String>> onImport, Runnable onDelete) {}

    static LinearLayout makeWordColumn(Context context, Theme.ResourcesProvider resourcesProvider, ArrayList<String> words, int from, int to) { return null; }

    private static LinearLayout makeLearnBullet(Context context, Theme.ResourcesProvider resourcesProvider, int iconResId, String text) { return null; }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {}

    private void returnToWallet() {}

    private void returnToWalletKeys() {}

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }

    @Override
    public boolean isSupportEdgeToEdge() { return false; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}

    public static class LocalWalletCell extends LinearLayout implements Theme.Colorable {

        private  Theme.ResourcesProvider resourcesProvider;

        private  LinearLayout layout;
        private  TextView addressView;
        private  TextView statusView;
        private  ImageView arrowView;

        public LocalWalletCell(Context context, Theme.ResourcesProvider resourcesProvider) {super(context); }

        public void set(String address, long balance, int lastUsedDate, boolean outdated) {}

        @Override
        public void updateColors() {}
        @Override
        public void addColorKeys(HashSet<Integer> colors) {}

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

        public static class Factory extends UItem.UItemFactory<LocalWalletCell> {
            static { setup(new Factory()); }

            @Override
            public LocalWalletCell createView(Context context, RecyclerListView listView, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) { return null; }

            @Override
            public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView listView) {}

            public static UItem of(String address, long balance, int lastUsedDate, boolean outdated) { return null; }
        }
    }
}
