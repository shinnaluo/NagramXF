package org.telegram.ui.Wallet;

import android.net.Uri;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.tl.TL_toncenter;
import org.telegram.tgnet.tl.TL_wallet;

/**
 * Polls one submitted message. Lifecycle and callbacks run on the UI thread.
 *
 * Besides wallet.getTransactionsByMsgHash it looks the message up on chain (toncenter traces by msg_hash): when the
 * server's wallet index lags or hangs, the finished trace still completes the send, and the log compares the expected
 * message hash with what the chain has.
 */
public class GramWalletPolling {
    private static final long[] DELAYS_MS = {500, 1000, 3000, 5000, 10000};
    // the server holds getTransactionsByMsgHash up to ~30 s before it answers: wait past that, not cut it off
    private static final long REQUEST_TIMEOUT_MS = 45_000;
    private static final long CHAIN_CHECK_FIRST_MS = 8_000;
    private static final long CHAIN_CHECK_EVERY_MS = 10_000;

    public  int currentAccount;
    public  String messageHash;
    private  String walletAddress;
    private  IGramWalletPollingSubscriber subscriber;
    private  IGramWalletChainSubscriber chainSubscriber;
    private boolean running;
    private int generation;
    private int attempt;
    private int requestId = -1;
    private int chainGeneration;
    private int chainRequestId = -1;

    public interface IGramWalletPollingSubscriber {
        /** Return true once a terminal transaction has been handled; false to keep polling. */
        boolean onTransactions(TL_wallet.walletTransactions result);
    }

    public interface IGramWalletChainSubscriber {
        /**
         * The message's trace is complete on chain. {@code id} is "lt:hash" of the wallet's own transaction in it, as
         * the server's history ids are; {@code success} whether that transaction went through. Return true once handled.
         */
        boolean onChainTransaction(String id, String txHash, boolean success);
    }

    public GramWalletPolling(int currentAccount, String messageHash, String walletAddress,
                             IGramWalletPollingSubscriber subscriber, IGramWalletChainSubscriber chainSubscriber) {}

    public boolean isRunning() { return false; }

    public void start() {}

    public void stop() {}

    private ConnectionsManager connections() { return null; }

    private void cancelRequest() {}

    private void schedule() {}

    private final Runnable timeout = this::onRequestTimeout;

    private void onRequestTimeout() {}

    private final Runnable chainCheck = this::requestChainTrace;

    private void scheduleChainCheck() {}

    private void requestChainTrace() {}

    /** Returns true when the trace is complete and the subscriber took the wallet's transaction in it. */
    private boolean onChainTrace(JSONObject response) { return false; }

    private final Runnable poll = this::requestTransactions;

    private void requestTransactions() {}
}
