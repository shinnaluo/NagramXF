package org.telegram.ui.Wallet;

import android.graphics.PorterDuff;
import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.getAccountInProduction;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.graphics.Rect;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.WindowInsetsCompat;

import org.telegram.messenger.FileLog;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.BackupImageView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EllipsizeSpanAnimator;
import org.telegram.ui.Components.LinkSpanDrawable;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.Wallet.WalletActivity;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SizeNotifierFrameLayout;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WalletImportFragment extends BaseFragment {

    private int currentCount = 12;

    private WalletActivity.TabsView tabs;
    private LinearLayout cellsContainer;
    private ButtonWithCounterView importButton;
    private ImageView closeButton;
    private LinearLayout rootView;
    private ScrollView scrollView;
    private LinkSpanDrawable.LinksTextView subtitleView;
    private int keyboardInset;
    private boolean wipe;
    private byte[] matchPublicKey;

    public WalletImportFragment setWipe(boolean wipe) { return null; }

    public WalletImportFragment setMatchPublicKey(byte[] publicKey) { return null; }

    private final ArrayList<WalletWordCell> cells = new ArrayList<>();

    @Override
    public View createView(Context context) { return null; }

    private void setCount(int count) {}

    private void rebuildCells(Context context) {}

    private void buildCells(Context context) {}

    private void fillRemainingFromClipboard(int startIndex) {}

    private void updateImportButton() {}

    private void onImportPressed() {}

    public static CharSequence formatAddressTwoLines(String address) { return null; }

    private void showError(String text) {}

    @Override
    public boolean isSupportEdgeToEdge() { return false; }

    @Override
    public WindowInsetsCompat onInsetsInternal(@NonNull View view, @NonNull WindowInsetsCompat windowInsets) { return null; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}
}
