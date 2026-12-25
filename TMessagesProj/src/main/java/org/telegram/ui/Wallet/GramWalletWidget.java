package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.ui.Wallet.WalletImportFragment.formatAddressTwoLines;

import android.content.Context;
import android.os.SystemClock;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LoadingSpan;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;
import org.telegram.ui.Wallet.GramWallet.SecretPhrase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * A widget's wallet call (widget-sandbox docs/sdk-v1.md §2.18, §5.13): TON Connect's `sendTransaction` or `signData`
 * from a widget message, shown in the wallet's own window with the bot of the message in its header (never anything the
 * widget says about itself). There is no TON Connect connection: on confirmation the transfer goes out the wallet's usual
 * way (`wallet.sendTransfer`) or the payload is signed for the domain `bot<bot_id>`, and the outcome, with the device's
 * wallet (`userWallet`), goes to the bot as the widget's query ({@link Delegate#sendOutcome}). The widget gets the bot's
 * answer, never the signed message. UI thread.
 */
public final class GramWalletWidget {

    /** Where the call came from: the widget's message. Exactly one of these is called, once. */
    public interface Delegate {
        /** Confirmed and done: send `queryType` to the bot as the widget's query with the call's `data`. */
        void sendOutcome(TLRPC.WidgetQueryType queryType);

        /** The user declined or closed the window. */
        void rejected();

        /** The wallet refused the call: network, sender, cells, an expired `valid_until`, no wallet here. */
        void badRequest();

        /** The call could not be completed for another reason (the transfer's fate is unknown, for one). */
        void failed();
    }

    /** Taps on the window in its first ms are ignored: the second tap of a double tap on the widget must not confirm. */
    private static final long TAP_GUARD_MS = 700;
    /** How long a wallet that is still loading is waited for before the call is refused. */
    private static final long READY_WAIT_MS = 10_000;
    /** Wallets being waited for: GramWallet#whenReady keeps its callbacks weakly. */
    private static final ArrayList<Runnable> waiting = new ArrayList<>();

    private GramWalletWidget() {}

    /**
     * Shows the window for `call` ({"method":"sendTransaction"|"signData","transaction"|"payload",…}, TON Connect's field
     * names, checked by the framework) from a widget of `bot`, and settles it through `delegate`.
     */
    public static void open(Context context, int account, TLRPC.User bot, JSONObject call,
            Theme.ResourcesProvider resourcesProvider, Delegate delegate) {}

    private static void show(Context context, int account, TLRPC.User bot, JSONObject call,
            Theme.ResourcesProvider resourcesProvider, Delegate delegate) {}

    // ── the transaction ──

    private static void showTransaction(Context context, int account, TLRPC.User bot, GramWalletTonConnect.Transaction transaction,
            String address, byte[] publicKey, Theme.ResourcesProvider resourcesProvider, Delegate delegate) {}

    /** The prepared transfer goes out the wallet's usual way; its message hash goes to the bot. */
    private static void send(int account, GramWallet wallet, BottomSheet sheet, Window window, TL_wallet.sendTransfer transfer,
            String error, String address, byte[] publicKey, byte[] stateInit, Theme.ResourcesProvider resourcesProvider) {}

    /**
     * The normalised hash the bot looks the transaction up by, failing that the server's: in base64, as the server's own
     * (it refuses any other form with WIDGET_MSG_HASH_INVALID and gives the bot the hash in hex).
     */
    private static String botMessageHash(TL_wallet.sendTransfer transfer, String sent) { return null; }

    // ── signData ──

    private static void showSignData(Context context, int account, TLRPC.User bot, JSONObject payload, String address,
            byte[] publicKey, Theme.ResourcesProvider resourcesProvider, Delegate delegate) {}

    /**
     * signData has no TON Connect connection: the engine derives a session for any call, so a throwaway one is enough
     * (the signature is over the payload, the domain, the time and the wallet's own key; the session takes no part).
     */
    private static TL_wallet.tonConnectSession signingSession() { return null; }

    // ── shared ──

    /**
     * The device's wallet, the one that pays or signs (with the backup off it can differ from the profile's card). The key
     * and the StateInit go together (one flag): without the StateInit neither goes.
     */
    private static TLRPC.TL_userWallet userWallet(GramWallet wallet, String address, byte[] publicKey, byte[] stateInit) { return null; }

    /**
     * The wallet contract's StateInit (a bag of cells), the `walletStateInit` of TON Connect's `ton_addr`: with it the bot
     * checks the key of a wallet that is not deployed yet. Off the UI thread; null if the engine can't give it.
     */
    private static byte[] stateInit(SecretPhrase phrase, String address, byte[] publicKey) { return null; }

    private static boolean sameWallet(GramWallet wallet, String address, byte[] publicKey) { return false; }

    /** The bot of the message: its avatar, the title, its username. */
    private static void addBotHeader(Context context, LinearLayout layout, TLRPC.User bot, CharSequence title, Theme.ResourcesProvider resourcesProvider) {}

    private static ScrollView limited(Context context, int maxHeightDp) { return null; }

    /** Shown with taps ignored for its first {@link #TAP_GUARD_MS}: no button, no tap outside. */
    private static void showGuarded(BottomSheet sheet, Window window) {}

    /** One window: settles its delegate once; closing it without a decision declines. */
    private static final class Window {
         BottomSheet sheet;
         Delegate delegate;
        final long opened = SystemClock.uptimeMillis();
        boolean busy, closed, settled;
        Runnable onGuardPassed, onClose;

        Window(BottomSheet sheet, Delegate delegate) {}

        boolean guarded() { return false; }

        void finish(Utilities.Callback<Delegate> outcome) {}

        void close() {}
    }

    private static Delegate once(Delegate delegate) { return null; }
}
