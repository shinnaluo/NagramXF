package org.telegram.ui.Wallet;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.tl.TL_wallet;

/**
 * Gram staking (liquid staking through a pool): the position from wallet.getStakingInfo and the stake / unstake sends.
 * All amounts are nanos. The server caches the pool's snapshot for a couple of minutes, so after a send the info is
 * polled until it changes instead of being updated by the client.
 */
public class GramWalletStaking {

    /** The pool stakes the attached amount less this; the rest is its gas reserve, returned. */
    public static final long STAKE_GAS_RESERVE = 1_000_000_000L;
    /** What stake_all leaves in the wallet (the deposit's own fee, then enough for an unstake-all). */
    public static final long STAKE_ALL_RESERVE = 60_000_000L;
    /** The smallest amount the screen lets one stake (the pool takes anything above its gas reserve). */
    public static final long MIN_STAKE = 1_000_000_000L;
    /** The smallest amount the screen lets one unstake while not withdrawing all. */
    public static final long MIN_UNSTAKE = 100_000_000L;
    /** What an unstake attaches: the burn's fee, its remainder returned; the server's value is what is sent. */
    public static final long UNSTAKE_VALUE = 1_050_000_000L;
    /** A prepared unstake asking for more than this is not signed. */
    private static final long UNSTAKE_VALUE_LIMIT = 1_500_000_000L;
    /**
     * Room for the network fee on top of the attached value (a wallet message costs well under a thousandth of a Gram).
     * Small enough for what stake_all leaves: its reserve plus the returned gas reserve pay for an unstake-all.
     */
    public static final long FEE_RESERVE = 5_000_000L;

    private static final long FRESH_MS = 60_000;
    private static final long[] POLL_DELAYS_MS = {4_000, 10_000, 30_000, 60_000, 120_000};
    private static final long ROUND_CLOSE_DELAY_MS = 30_000;
    /** How old the server's snapshot of the pool can be. */
    private static final int SNAPSHOT_AGE = 150;
    /** A change of the position smaller than this is the pool's accrual, not the operation being followed. */
    private static final long POLL_CHANGE_MIN = 10_000_000L;

    private static final GramWalletStaking[] instances = new GramWalletStaking[UserConfig.MAX_ACCOUNT_COUNT];

    public static GramWalletStaking getInstance(int account) { return null; }

    public  int currentAccount;
    private TL_wallet.walletStakingInfo info;
    private long loadedAt;
    private int requestId = -1;

    private TL_wallet.walletStakingInfo pollBase;
    private int pollStep = -1;
    private final Runnable pollRunnable = this::poll;
    private final Runnable roundClosed = this::onRoundClosed;
    private int scheduledRoundClose;
    /** Server time when the position was last seen with nothing pending: withdrawal requests before it are paid. */
    private int noPendingSince;
    /** A wallet.stake / wallet.unstake is in flight: it ends in a signed send or an error. */
    private boolean preparing;

    private GramWalletStaking(int account) {}

    /** Whether staking is shown at all: the server sends the key only while the wallet is ready. */
    public boolean isEnabled() { return false; }

    /** The last known position, null until the first answer (the cached one from the last run included). */
    public TL_wallet.walletStakingInfo getInfo() { return null; }

    public boolean hasPosition() { return false; }

    /** Pending payout and the round hasn't closed yet. */
    public boolean hasPendingPayout() { return false; }

    /**
     * A withdrawal request whose payout is still in pending_ton. pending_ton is a total, so the rows get no amount, only
     * the countdown: all requests made since the position last had nothing pending wait for the same round.
     */
    public boolean isAwaitingPayout(TL_wallet.walletTransaction t) { return false; }

    /** 44:24, or 1:05:09 from an hour on. */
    public static String formatCountdown(int seconds) { return null; }

    /** Seconds until the current round closes, 0 once it has. */
    public int secondsToRoundClose() { return 0; }

    /** A stake or unstake is being prepared or was just sent: the position is about to change, so new operations wait. */
    public boolean isUpdating() { return false; }

    /** Whether the info came from the server at or after {@code elapsedRealtime} (the cached one from the last run never did). */
    public boolean loadedSince(long elapsedRealtime) { return false; }

    public static void cleanup(int account) {}

    private void reset() {}

    public void load(boolean force) {}

    private void setInfo(TL_wallet.walletStakingInfo res) {}

    private static boolean changed(TL_wallet.walletStakingInfo a, TL_wallet.walletStakingInfo b) { return false; }

    /** Polls the info with growing pauses until it differs from what it was when the send started. */
    public void pollAfterSend(TL_wallet.walletStakingInfo base) {}

    private void poll() {}

    private void stopPolling() {}

    private void scheduleRoundClose() {}

    private void onRoundClosed() {}

    /** The pending payout as a transaction sheet's subject: not a history row, the amount is pending_ton. */
    public static class PendingPayoutPeer extends TL_wallet.walletTransactionPeerStaking {
        public PendingPayoutPeer() {}
    }

    public TL_wallet.walletTransaction pendingPayoutTransaction() { return null; }

    // ---- sends

    /**
     * Stakes {@code amount} (what goes into the pool): the message attaches it plus the pool's gas reserve, which the
     * pool returns. {@code all}: the server attaches the whole fresh balance less its reserve.
     */
    public void stake(long amount, boolean all, Utilities.Callback<String> whenSent) {}

    /** Withdraws {@code amount} of the position ({@code all}: the whole of it, which keeps growing). */
    public void unstake(long amount, boolean all, Utilities.Callback<String> whenSent) {}

    private interface Check {
        String run(TL_wallet.walletStakingPrepared prepared);
    }

    private interface ActionOf {
        TL_wallet.WalletStakingAction run(TL_wallet.walletStakingPrepared prepared);
    }

    private interface AmountOf {
        long run(TL_wallet.walletStakingPrepared prepared);
    }

    private void prepare(org.telegram.tgnet.TLMethod<TL_wallet.walletStakingPrepared> req, boolean retry, Check check, ActionOf action, AmountOf amount, Utilities.Callback<String> sent) {}

    // ---- cache

    private SharedPreferences prefs() { return null; }

    private TL_wallet.walletStakingInfo readCache() { return null; }

    private void writeCache(TL_wallet.walletStakingInfo value) {}

    /** Errors of wallet.stake / wallet.unstake and of the checks above as text, null for the generic error bulletin. */
    public static CharSequence errorText(String error) { return null; }
}
