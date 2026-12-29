package org.telegram.ui.Wallet;

import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.Nullable;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Adapters.DialogsSearchAdapter;
import org.telegram.ui.Adapters.SearchAdapterHelper;
import org.telegram.ui.QrShare.QrScanOverlay;
import org.telegram.ui.Cells.ProfileSearchCell;
import org.telegram.ui.Components.ChatAttachAlertAudioLayout;
import org.telegram.ui.Gifts.ResaleGiftsFragment;
import org.telegram.ui.GradientClip;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.FlickerLoadingView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class WalletSendSelectSender extends UniversalFragment {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 44;

    private TL_wallet.nftItem collectible;
    private String sourceAddress;
    private boolean selectingRecipient;
    private Runnable cancelEmulation;
    private boolean destroyed;

    public WalletSendSelectSender setCollectible(TL_wallet.nftItem collectible) { return null; }

    @Override
    public void onFragmentDestroy() {}

    private void selectRecipient(TLRPC.User user, String address) {}

    private  String initialRecipient;
    private final ArrayList<TLRPC.User> recentUsers = new ArrayList<>();
    private final ArrayList<TLRPC.User> searchUsers = new ArrayList<>();
    private SearchAdapterHelper searchAdapterHelper;
    private String validAddress;
    private String recipientDomain;
    private int dnsRequestId;
    private TextView addressResultTitle;
    private FrameLayout addressResult;
    private TextView addressResultSubtitle;
    private final NotificationCenter.NotificationCenterDelegate hintsObserver = (id, account, args) -> {
        if (!destroyed && listView != null) listView.adapter.update(true);
    };
    private int searchId;
    private Runnable searchRunnable;
    private boolean searchLoading;

    private FrameLayout recipientRow;
    private EditTextBoldCursor recipientEdit;
    private TextView pasteButton;
    private ImageView scanButton;
    private boolean pasteButtonVisible = true;
    private boolean scanButtonVisible = true;
    private boolean clipboardHasData = true;
    private ClipboardManager clipboardManager;
    private final ClipboardManager.OnPrimaryClipChangedListener clipboardListener = () -> refreshClipboard(true);
    private FrameLayout buttonContainer;
    private ImageView addressResultAvatar;
    private Drawable addressResultCircle;
    private int lastButtonContainerColor;

    @Override
    public void onThemeColorsChanged() {}
    private ButtonWithCounterView continueButton;

    private int bottomInset;
    private int keyboardInset;
    private int lastBottom;

    public WalletSendSelectSender() {this(null); }

    public WalletSendSelectSender(String initialRecipient) {}

    @Override
    protected CharSequence getTitle() { return null; }

    @Override
    public View createView(Context context) { return null; }

    private FrameLayout createRecipientRow(Context context) { return null; }

    @Override
    public void onResume() {}

    @Override
    public void onPause() {}

    private void refreshClipboard(boolean animated) {}

    private void setPasteButtonVisible(boolean visible, boolean animated) {}

    private void updateRecipientButtons(boolean animated) {}

    private void animateRecipientButton(View button, boolean visible, boolean animated) {}

    private @Nullable QrScanOverlay scanOverlay;

    private void openWalletQrScanner() {}

    /** The recipient of a scanned wallet link: an address, or "@username"; null when there is none. */
    @Nullable
    private static String scannedRecipient(String text) { return null; }

    private void destroyScanOverlay() {}

    @Override
    public boolean onBackPressed(boolean invoked) { return false; }

    @Override
    public void onRequestPermissionsResultFragment(int requestCode, String[] permissions, int[] grantResults) {}

    private void showInvalidWalletQr() {}

    private void loadRecentUsers() {}

    private boolean isSelectableUser(TLRPC.User user) { return false; }

    private void scheduleSearch(String query) {}

    private void rebuildSearchUsers(String query) {}

    private boolean matches(TLRPC.User user, String query) { return false; }

    private void pasteRecipient() {}

    private void updateContinueButton() {}

    private boolean isValidAddress(String value) { return false; }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

    private FrameLayout createAddressResult() { return null; }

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

    private void updateBottomLayout() {}
}
