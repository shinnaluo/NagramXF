package org.telegram.ui.TON;

import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Stars.BotStarsController;
import org.telegram.ui.Stars.StarsController;
import org.telegram.ui.Stars.StarsIntroActivity;
import org.telegram.ui.TwoStepVerificationActivity;
import org.telegram.ui.TwoStepVerificationSetupActivity;
import org.telegram.ui.Wallet.GramWallet;
import org.telegram.ui.Wallet.TransactionCell;
import org.telegram.ui.Wallet.WalletActivity;

/**
 * Withdraws Gram Earnings of the own account straight to the built-in wallet (payments.withdrawStarsRevenueToWallet,
 * layer 234): the whole available balance, confirmed with a temporary 2FA password. Designs "GramEarnings · Withdraw
 * alert", "… sending", "… sent · toast".
 */
public class GramEarningsWithdraw {

    /** Replaces ⚙ and 💎 with the Settings and Gram icons, as in "(⚙ Settings → 💎 Money)". */
    public static CharSequence withIcons(CharSequence text) { return null; }

    private static void replaceIcon(android.text.SpannableStringBuilder sb, String symbol, int drawable, int colorKey) {}

    public static boolean isAvailable(int currentAccount) { return false; }

    /**
     * Withdraws what the server allows right now: available_balance of the revenue stats, not the balance shown on
     * the screen (current_balance also counts Grams that cannot be withdrawn yet). Loads fresh stats first.
     */
    public static void showAvailable(BaseFragment fragment, org.telegram.ui.Stories.recorder.ButtonWithCounterView button) {}

    /** Fresh revenue stats: the Gram Earnings that can be withdrawn right now, in nanograms (0 when none or disabled). */
    public static void loadAvailable(int currentAccount, Utilities.Callback2<Long, TLRPC.TL_error> done) {}

    /**
     * Fresh revenue stats: the Gram Earnings balance, as on the Gram Earnings screen (current_balance), in nanograms;
     * 0 when withdrawing is disabled.
     */
    public static void loadBalance(int currentAccount, Utilities.Callback2<Long, TLRPC.TL_error> done) {}

    /**
     * The Gram Earnings a purchase can count on: the withdrawable part (available_balance, on production as a rule
     * equal to the balance). Private builds on the test server take the balance shown on the Gram Earnings screen:
     * almost none of it is withdrawable there. Only there: a private build on production would promise Grams the
     * server doesn't move, and the purchase would wait for them in vain.
     */
    public static void loadForPurchase(int currentAccount, Utilities.Callback2<Long, TLRPC.TL_error> done) {}

    private static void loadStatus(int currentAccount, Utilities.Callback2<TLRPC.TL_starsRevenueStatus, TLRPC.TL_error> done) {}

    // ===== Paying with Gram Earnings =====

    /** How long a purchase waits for withdrawn Grams to reach the wallet. */
    private static final long PURCHASE_WAIT_MS = 3 * 60 * 1000L;

    /**
     * "Use Gram Earnings?" (design "UseGramEarnings · Buy gift · alert"): the wallet alone can't pay {@code needed}, the
     * wallet with Gram Earnings can. Proceed withdraws them (the server always moves the whole available balance),
     * waits until the wallet holds {@code needed} and runs {@code onReady}.
     */
    public static void showUseForPurchase(Context context, int currentAccount, long available, long needed, Theme.ResourcesProvider resourcesProvider,
                                          Utilities.Callback<Boolean> setLoading, Runnable onReady) {}

    private static void awaitWallet(int currentAccount, long needed, long deadline, int tick, Utilities.Callback<Boolean> done) {}

    /**
     * @param amount             the amount shown in the alert and withdrawn, in nanograms
     * @param fallbackToFragment called with the entered password when the direct withdrawal is not enabled for the
     *                           user (FEATURE_DISABLED): the caller may continue with the Fragment withdrawal; null
     *                           shows an explanation instead
     */
    public static void show(BaseFragment fragment, long amount, Utilities.Callback2<TLRPC.InputCheckPasswordSRP, TwoStepVerificationActivity> fallbackToFragment) {}

    /** A withdrawal under way, by account: a second "Done" on the password screen must not start another one. */
    private static final boolean[] withdrawing = new boolean[UserConfig.MAX_ACCOUNT_COUNT];

    /** @param onWithdrawn instead of the history animation and the toast: a purchase waits for the Grams */
    private static void withdraw(BaseFragment fragment, long amount, TLRPC.InputCheckPasswordSRP password, TwoStepVerificationActivity passwordFragment,
                                 Utilities.Callback2<TLRPC.InputCheckPasswordSRP, TwoStepVerificationActivity> fallbackToFragment, Runnable onWithdrawn) {}

    /**
     * PASSWORD_TOO_FRESH_* / SESSION_TOO_FRESH_*: the same explanation as the Fragment withdrawal gives, over the
     * password screen. False for any other error.
     */
    private static boolean showTooFresh(TLRPC.TL_error error, TwoStepVerificationActivity passwordFragment) { return false; }

    private static void doWithdraw(BaseFragment fragment, long amount, TLRPC.InputCheckPasswordSRP password, TwoStepVerificationActivity passwordFragment,
                                   Utilities.Callback2<TLRPC.InputCheckPasswordSRP, TwoStepVerificationActivity> fallbackToFragment, Runnable onWithdrawn) {}

    private static void showSent(BaseFragment fragment, long amount) {}

    // ===== Earnings history =====
    //
    // The server lists a withdrawal to the wallet like a Fragment withdrawal (starsTransactionPeerFragment, pending
    // until the blockchain confirms it) and gives no address. The client knows which rows it started: the first new
    // outgoing Fragment row after a successful call is that withdrawal, its id is kept to draw it as a wallet
    // transfer later too. Rows withdrawn from another device stay Fragment rows.

    private static final String PREF_WALLET_WITHDRAWS = "gram_earnings_wallet_withdraws";
    private static final int MAX_REMEMBERED = 100;
    /** How much earlier than the call the server may date the row: clocks of the client and the server differ. */
    private static final int MATCH_SLACK_SECONDS = 120;
    private static final long TRACK_MS = 10 * 60 * 1000L;
    private static final long POLL_MS = 4000;
    private static final String ID_PREFIX = "earnings:";

    private static final class Tracked {
         int account;
         String key;
         long amount;
         int startedAt;
        final long startedMs = System.currentTimeMillis();
         java.lang.ref.WeakReference<BaseFragment> fragment;
        String serverId;
        boolean confirmed;

        Tracked(int account, long amount, BaseFragment fragment) {}

        boolean expired() { return false; }
    }

    private static final Tracked[] tracked = new Tracked[UserConfig.MAX_ACCOUNT_COUNT];
    @SuppressWarnings("unchecked")
    private static final java.util.HashSet<String>[] remembered = new java.util.HashSet[UserConfig.MAX_ACCOUNT_COUNT];

    private static void track(BaseFragment fragment, long amount) {}

    private static java.util.HashSet<String> remembered(int account) { return null; }

    private static void remember(int account, String id) {}

    private static boolean isCandidate(Tracked t, TL_stars.StarsTransaction tx) { return false; }

    /** Polls the first page of the history until the server row of the withdrawal is confirmed. */
    private static void poll(Tracked t) {}

    /** Puts the fresh server row into the loaded history in place, without reloading it: the row keeps its cell. */
    private static void putRow(int account, TL_stars.StarsTransaction row) {}

    private static void onConfirmed(Tracked t) {}

    private static void notifyHistory(int account) {}

    /**
     * Adds the Gram Earnings history of the own account: withdrawals to the wallet as wallet transfers (the one
     * just started on top while the server has not listed it yet), the rest as usual.
     */
    public static void fillHistory(int account, int type, java.util.List<TL_stars.StarsTransaction> transactions,
                                   java.util.ArrayList<org.telegram.ui.Components.UItem> items, TransactionCell.SmartWalletAddressFormatter formatter) {}
}
