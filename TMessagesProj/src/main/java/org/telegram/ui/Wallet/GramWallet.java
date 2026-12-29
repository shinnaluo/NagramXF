package org.telegram.ui.Wallet;

import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.messenger.PasskeysController.ktxCallback;
import static org.telegram.ui.web.BotWebViewContainer.obj;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.voip.ConferenceCall;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_toncenter;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.Bulletin;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.TypefaceSpan;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.PasscodeActivity;
import org.telegram.ui.Stars.StarsIntroActivity;

import java.lang.ref.WeakReference;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class GramWallet implements GramWalletStreaming.IGramWalletStreamingSubscriber {

    public  int currentAccount;
    private WalletEngine2 engine;

    WalletEngine2 tonConnectEngine() { return null; }
    public GramWalletStorage storage;
    private String engineAddress;
    private TL_wallet.WalletState state;
    private TL_update.TL_updateWalletGaslessInfo gasless;
    public  GramWalletTonConnect tonConnect = new GramWalletTonConnect();
    public  CurrenciesController currencies;
    private Boolean hasWaltBalance;
    private String waltBalanceLink;

    private long serverBalanceReceivedTime;
    private long streamingBalanceReceivedTime;
    private boolean balanceFromStreaming;

    private boolean usePasscodeSetting;

    private TransactionsList transactions;
    private CollectiblesList nfts;
    private ArrayList<TL_wallet.walletTransaction> pendingTransactions = new ArrayList<>();
    private final HashMap<TL_wallet.walletTransaction, Utilities.Callback<Boolean>> completionCallbacks = new HashMap<>();
    /** Run once the server took the signed message (sendTransfer succeeded): it is out, never to be signed again. */
    private final HashMap<TL_wallet.walletTransaction, Runnable> broadcastCallbacks = new HashMap<>();
    private ArrayList<PendingDisableBackup> pendingDisableBackups = new ArrayList<>();

    private class PendingDisableBackup {
        public String msg_hash;
        public SecretPhrase secretPhrase;
        public byte[] publicKey;

        public void disableBackup() {}
    }

    @Nullable
    private GramWalletStreaming streaming;
    private final HashMap<TL_wallet.walletTransaction, GramWalletPolling> polling = new HashMap<>();
    private String pollingAddress;

    private static volatile GramWallet[] Instance = new GramWallet[UserConfig.MAX_ACCOUNT_COUNT];

    private static final GramWallet[] LITE_INSTANCES = new GramWallet[16];

    public static GramWallet getInstance(int num) {
        synchronized (LITE_INSTANCES) {
            final int idx = num & 15;
            if (LITE_INSTANCES[idx] == null) {
                LITE_INSTANCES[idx] = new GramWallet(num);
            }
            return LITE_INSTANCES[idx];
        }
    }

    public static void ensureLocalWalletBalances(int currentAccount, Runnable whenDone) {
        if (whenDone != null) whenDone.run();
    }

    private void log(String s) {}
    private void err(String s) {}
    private void err(String s, Throwable e) {}

    public GramWallet(int account) {}

    public boolean isReady() { return false; }

    private ArrayList<WeakReference<Runnable>> whenReadyCallbacks = new ArrayList<>();
    private ArrayList<WeakReference<Runnable>> whenReadyGaslessCallbacks = new ArrayList<>();

    public void whenReady(Runnable callback) {}

    public void whenReadyGasless(Runnable callback) {}

    public String getAddress() { return null; }

    public byte[] getPublicKey() { return null; }

    public long getBalance() { return 0; }

    public boolean isBackupEnabled() { return false; }

    public boolean canEnableBackup() { return false; }

    public boolean canExportPhrase() { return false; }

    public boolean canSend() { return false; }

    public boolean cantAccessWallet() { return false; }

    public boolean isGaslessAvailable() { return false; }
    public TL_update.TL_updateWalletGaslessInfo getGasless() { return null; }
    public boolean hasWaltBalance() { return false; }
    public String getWaltUrl() { return null; }

    public void updateState(TL_wallet.WalletState state) {}

    public void onUpdate(TL_update.TL_updateWalletState update) {}

    public void onUpdate(TL_update.TL_updateWalletGaslessInfo update) {}

    public void onUpdate(TL_update.TL_updateSentWalletTransaction update) {}

    public static boolean messageMatchesTransaction(MessageObject message, TL_wallet.walletTransaction transaction) { return false; }

    public TL_wallet.walletTransaction findTransaction(MessageObject msg) { return null; }

    private void processTransferUpdates(TLRPC.Updates updates) {}

    private TL_update.TL_updateSentWalletTransaction getSentTransaction(TLRPC.Updates updates) { return null; }

    private void applySentTransaction(TL_wallet.walletTransaction pending, TL_update.TL_updateSentWalletTransaction update) {}

    private void applyConfirmedTransaction(TL_wallet.walletTransaction pending, TL_wallet.walletTransaction remote) {}

    /** A staking operation sent from this device that the server hasn't confirmed yet. */
    public boolean hasPendingStaking() { return false; }

    /** A send from this device that the server hasn't confirmed yet: the balance it reports doesn't include it. */
    public boolean hasPendingOutgoing() { return false; }

    public void invalidateState() {}

    /** A collectible was moved into this wallet from outside (e.g. a gift withdrawn from the profile). */
    public void onCollectibleReceived(String nftAddress) {}

    /**
     * {@code slug}: a gift that had no NFT before it was moved here has no address to look for yet, it is recognised
     * by its slug. Without either the wait could never end, and every poll reloads the collectibles from their start.
     */
    public void onCollectibleReceived(String nftAddress, String slug) {}

    // The index picks up an on-chain transfer with a delay, so keep refreshing until it shows the collectible.
    private static final long[] COLLECTIBLE_RECEIVED_DELAYS_MS = {1500, 2500, 4000, 6000, 10000, 15000, 20000};
    private String receivedCollectibleAddress;
    private String receivedCollectibleSlug;
    private int receivedCollectibleAttempt;
    private final Runnable collectibleReceivedPoll = () -> {
        if (hasReceivedCollectible()) return;
        refreshReceivedCollectible();
        scheduleReceivedCollectiblePoll();
    };

    private void scheduleReceivedCollectiblePoll() {}

    private void refreshReceivedCollectible() {}

    private boolean hasReceivedCollectible() { return false; }

    private boolean isReceivedCollectible(TL_wallet.nftItem item) { return false; }

    private int requestingStateId = -1;

    private void requestState() {}

    private int requestingGaslessInfoId = -1;
    private void requestGaslessInfo() {}

    private int requestingWaltId = -1;
    private void requestWaltBalance() {}

    private void cancel() {}

    public static void cleanup(int currentAccount) {}

    public void reset() {}

    private int lastListenToken = 0;
    private HashSet<Integer> listeningTokens = new HashSet<>();

    public Runnable listen() { return null; }
    private void onWalletPageUpdate() {}

    private void stopPolling() {}

    private void updatePolling() {}

    @Override
    public void onEvent(JSONObject event) {}

    private void clearPendingTransactions() {}

    private void completePendingTransaction(TL_wallet.walletTransaction pending, boolean success, String tx_hash) {}

    private boolean isValidMessageHash(String hash) { return false; }

    private boolean sameMessageHash(String first, String second) { return false; }

    public static boolean addressEquals(String first, String second) { return false; }

    private static String rawAddressToFriendly(String raw) { return null; }

    private static String rawAddressToFriendly(String raw, boolean bounceable) { return null; }

    public static boolean transactionMatches(TL_wallet.walletTransaction a, TL_wallet.walletTransaction b) { return false; }

    /**
     * For each source transaction in order: replaces the first row of target that is the same object
     * or {@link #transactionMatches} it, otherwise appends it. Indexed by match keys instead of comparing every pair.
     */
    public static void mergeTransactions(ArrayList<TL_wallet.walletTransaction> target, List<TL_wallet.walletTransaction> source) {}

    private static int firstIndex(java.util.TreeSet<Integer> indices, int current) { return 0; }

    private static void indexTransaction(
        java.util.IdentityHashMap<TL_wallet.walletTransaction, java.util.TreeSet<Integer>> byObject,
        HashMap<String, java.util.TreeSet<Integer>> byKey,
        int index, TL_wallet.walletTransaction t, boolean add
    ) {}

    /** Two transactions share a key exactly when {@link #transactionMatches} is true for them */
    private static ArrayList<String> transactionMatchKeys(TL_wallet.walletTransaction t) { return null; }

    private static void addHashMatchKey(ArrayList<String> keys, char field, String hash) {}

    /**
     * The server lists one transaction with several messages as several rows with the same id: an on-chain gift
     * listing comes as the NFT's row (amount 0) and the gasless fee's row (no NFT). Merged by id one at a time they
     * replaced each other, and the gift came and went with every page. Folds them into one row: the one with the NFT
     * (else the first), with the rows' amounts summed.
     */
    static void foldSameIdRows(ArrayList<TL_wallet.walletTransaction> rows) {}

    public static boolean sameTransactionHash(String first, String second) { return false; }

    // hash string -> lowercase hex of its 32 bytes, or "" when it isn't a valid hash.
    // Matching runs on the main thread for every pair of transactions, so the decoding is cached.
    private static final android.util.LruCache<String, String> transactionHashKeys = new android.util.LruCache<>(4096);

    /** Canonical form of a hex or (url-safe) base64 transaction hash, null when invalid */
    @Nullable
    public static String transactionHashKey(String hash) { return null; }

    private static String computeTransactionHashKey(String hash) { return null; }

    private static boolean isHex64(String s) { return false; }

    private static String transferRawAddress(String address) { return null; }

    private final Runnable refreshStreamingHistory = () -> {
        if (streaming != null && streaming.isRunning()) invalidateState();
    };

    /**
     * A confirmed row that moves a collectible or is an on-chain gift operation: a sale to a buyer, an accepted offer,
     * an NFT that arrived change the collectibles without any send of this client. A plain Gram transfer doesn't.
     */
    private static boolean touchesCollectibles(TL_wallet.walletTransaction t) { return false; }

    private final Runnable refreshCollectibles = () -> refreshCollectiblesNow();

    private void refreshCollectiblesNow() {}

    // The history learnt of a new row that touches the collectibles: one refresh for the rows of one change.
    private void scheduleCollectiblesRefresh() {}

    public void notifyUpdate() {}

    private void onStateUpdate() {}

    public boolean needsPasscode() { return false; }

    public boolean needsFingerprint() { return false; }

    public void setNeedsPasscode(boolean value) {}

    public void setNeedsFingerprint(boolean value, Utilities.Callback<Boolean> whenDone) {}

    public void emulateDisableBackup(Utilities.Callback2<Long, String> whenDone) {}

    public static class PreparedDisableBackup implements AutoCloseable {
        public TL_wallet.sendTransfer transfer;
        public SecretPhrase newSecretPhrase;
        public byte[] newPublicKey;

        @Override public void close() {}
    }

    public void prepareDisableBackup(Utilities.Callback2<PreparedDisableBackup, String /* error, null if successful */> whenDone) {}
    public void disableBackup(PreparedDisableBackup prepared, Utilities.Callback<String> whenSent) {}
    public void disableBackupWithoutUpdatingPhrase(Utilities.Callback<String> whenDone) {}

    private static final int MAX_MNEMONIC_BACKUP_SIZE = 215;

    private static byte[] padMnemonicBackup(byte[] phrase) { return null; }

    private static byte[][] splitMnemonicBackup(byte[] padded, SecureRandom random) { return null; }

    public void enableBackup(Utilities.Callback<String> whenDone) {}

    public Runnable emulateSend(String address, long amount, String comment, byte[] comment_recipient_public_key, Utilities.Callback2<TL_wallet.walletTransaction, String> whenDone) { return null; }

    public Runnable emulateSendNFT(String address, TL_wallet.nftItem collectible, Utilities.Callback2<TL_wallet.walletTransaction, String> whenDone) { return null; }

    public Runnable emulateSendNFT(String address, TL_wallet.nftItem collectible, String comment, Utilities.Callback2<TL_wallet.walletTransaction, String> whenDone) { return null; }

    public void send(String address, long amount, String comment, Utilities.Callback<String> whenSent) {}

    public void send(String address, long amount, String comment, byte[] comment_recipient_public_key, Utilities.Callback<String> whenSent) {}

    public void send(TLRPC.User user, String address, long amount, Utilities.Callback<String> whenSent) {}

    public void send(TLRPC.User user, String address, long amount, String comment, Utilities.Callback<String> whenSent) {}

    public void send(TLRPC.User user, String address, long amount, String comment, byte[] comment_recipient_public_key, Utilities.Callback<String> whenSent) {}

    public void send(TLRPC.User user, String address, long amount, String comment, byte[] commentPublicKey,
                     String domain, Utilities.Callback<String> whenSent) {}

    public void send(TLRPC.User user, String address, long amount, String comment, byte[] commentPublicKey,
                     String domain, Utilities.Callback<String> whenSent,
                     Utilities.Callback<TL_wallet.walletTransaction> whenQueued) {}

    static TL_wallet.WalletTransactionPeer createRecipientPeer(TLRPC.User user, String address, String domain) { return null; }

    static TL_wallet.WalletTransactionPeer mergeRecipientPeer(TL_wallet.WalletTransactionPeer local,
                                                               TL_wallet.WalletTransactionPeer remote) { return null; }

    public void sendNFT(String address, TL_wallet.nftItem collectible, Utilities.Callback<String> whenSent) {}

    public void sendNFT(TLRPC.User user, String address, TL_wallet.nftItem collectible, Utilities.Callback<String> whenSent) {}

    public void sendNFT(TLRPC.User user, String address, TL_wallet.nftItem collectible, String comment, Utilities.Callback<String> whenSent) {}

    private void send(TLRPC.User user, String address, long amount, String comment, byte[] comment_recipient_public_key, TL_wallet.nftItem collectible, String domain, Utilities.Callback<String> whenSent) {}

    private void send(TLRPC.User user, String address, long amount, String comment, byte[] comment_recipient_public_key,
                      TL_wallet.nftItem collectible, String domain, Utilities.Callback<String> whenSent,
                      Utilities.Callback<TL_wallet.walletTransaction> whenQueued) {}

    /**
     * A wallet message prepared by the server for an on-chain gift operation (Fragment listings:
     * payments.starGiftOnchainSalePayload; TON offers: payments.starGiftOnchainOfferTxMessage). It is signed as is:
     * the destination, value, body and state init are never changed or recomputed on the client.
     */
    public static final class PreparedMessage {
        /** Wallet send mode used by the engine for exact-amount transfers: pay fees separately + ignore errors. */
        public static final int MODE_DEFAULT = 3;

        public  String address;
        public  long amount;
        public  byte[] body;
        public  byte[] stateInit;
        public  int mode;
        /** The same operation for a gas-paying relayer (sent as data_gasless), or null. */
        public PreparedMessage gasless;
        /**
         * All the messages one wallet message sends, in the server's order (this one's fields are the first's, its
         * amount their total), or null for a single message: a fixed price sale is listed with the sale contract's
         * deploy and the NFT transfer signed together.
         */
        private List<PreparedMessage> batch;
        /** See {@link #withPending}; null: the pending row is a plain transfer to {@link #address}. */
        private TL_wallet.WalletOnchainGiftAction pendingAction;
        private TL_stars.StarGift pendingGift;
        /** See {@link #asTopUp}. */
        private boolean topUp;
        /** See {@link #withPendingStaking}. */
        private TL_wallet.WalletStakingAction pendingStaking;
        private long pendingStakingAmount;
        /**
         * wallet.sendTransfer with this message went to the server: from then on a failed send may still have been
         * broadcast, so it is not "nothing sent" any more.
         */
        public volatile boolean handedToServer;

        public PreparedMessage(String address, long amount, byte[] body, byte[] stateInit, int mode) {}

        public List<PreparedMessage> messages() { return null; }

        /** Whether the engine signs every message exactly as the server prepared it (see {@link #MODE_DEFAULT}). */
        public boolean isSignable() { return false; }

        /** Gasless variant (payments.starGiftOnchainOfferTx.gasless_message); one the wallet can't sign as is is dropped. */
        public PreparedMessage withGasless(PreparedMessage gasless) { return null; }

        /**
         * What the operation is, for its row in the wallet's history while it is being sent: the row is made like the
         * server's walletTransactionPeerOnchainGift one with this action and gift (the gift's plate with the status,
         * the gift sheet on a tap) instead of a transfer to the contract's address. Changes nothing in what is signed.
         */
        public PreparedMessage withPending(TL_wallet.WalletOnchainGiftAction action, TL_stars.StarGift gift) { return null; }

        /**
         * A staking operation: the pending row is drawn like the server's walletTransactionPeerStaking one with this
         * action and amount (net: the pool's gas reserve isn't shown), not as a transfer to the pool or the jetton wallet.
         */
        public PreparedMessage withPendingStaking(TL_wallet.WalletStakingAction action, long amount) { return null; }

        /**
         * A payment the server credits by the comment in its body (a listing for Stars paid with Grams): the address is
         * a top-up one, so the confirmed row, a plain transfer there, keeps showing the purchase of the pending gift
         * (see {@link #withPending}) instead of offering to send to that address again.
         */
        public PreparedMessage asTopUp() { return null; }

        public static PreparedMessage of(TL_stars.TL_payments_starGiftOnchainSalePayload payload) { return null; }

        /**
         * A fixed price sale operation: its messages in one wallet message, with gasless_messages as the alternative
         * set (not an addition) for a relayer.
         */
        public static PreparedMessage of(TL_stars.TL_payments_starGiftOnchainFixedSalePayload payload) { return null; }

        public static PreparedMessage of(List<TL_stars.TL_payments_starGiftOnchainOfferTxMessage> messages) { return null; }

        public static PreparedMessage of(TL_stars.TL_payments_starGiftOnchainOfferTxMessage message) { return null; }
    }

    /**
     * Sends a server-prepared on-chain message. whenSent gets null or an error; whenCompleted receives whether the
     * queued transaction eventually succeeded.
     */
    public void sendPreparedMessage(PreparedMessage message, Utilities.Callback<String> whenSent, Utilities.Callback<Boolean> whenCompleted) {}

    /**
     * {@code whenSent} runs once the send is queued (before signing), {@code whenBroadcast} only after the server took
     * the signed message, {@code whenCompleted} with the on-chain outcome.
     */
    public void sendPreparedMessage(PreparedMessage message, Utilities.Callback<String> whenSent, Utilities.Callback<Boolean> whenCompleted, Runnable whenBroadcast) {}

    /** Emulates sendPreparedMessage with a fake signature to estimate its fee; never unlocks the phrase. */
    public Runnable emulatePreparedMessage(PreparedMessage message, Utilities.Callback2<TL_wallet.walletTransaction, String> whenDone) { return null; }

    /** A queued send that wasn't signed or wasn't taken by the server (wallet.sendTransfer failed). */
    public static final String ERROR_SEND_FAILED = "WALLET_SEND_FAILED";
    /**
     * wallet.sendTransfer failed or answered without the sent transaction after the signed message went to the server:
     * it may still be broadcast, so the same payment must not be offered again right away.
     */
    public static final String ERROR_SEND_UNCERTAIN = "WALLET_SEND_UNCERTAIN";

    /** The user closed the password request the send needed for the secret phrase: nothing was queued, no error to show. */
    public static final String ERROR_CANCELLED = "WALLET_SEND_CANCELLED";
    /** The device's protection of the wallet's keys couldn't be passed (no fingerprint or credential, timed out). */
    public static final String ERROR_UNLOCK_FAILED = "WALLET_UNLOCK_FAILED";

    /**
     * The send didn't start because the user closed the wallet's own request for the password (ERROR_CANCELLED) or
     * the passcode (PASSCODE_FAILED): the caller takes its loading state back and shows no error.
     */
    public static boolean isCancelled(String error) { return false; }

    /** Error text of a message this wallet can't sign exactly as the server prepared it. */
    public static final String ERROR_UNSUPPORTED_SEND_MODE = "WALLET_UNSUPPORTED_SEND_MODE";

    /** All the prepared messages as one TON Connect transaction: the engine signs them in one wallet message. */
    private static GramWalletTonConnect.Transaction preparedTransaction(PreparedMessage prepared) throws Exception {
        final JSONArray messages = new JSONArray();
        for (PreparedMessage m : prepared.messages()) {
            if (m.mode != PreparedMessage.MODE_DEFAULT) {
                // The engine always signs exact-amount messages with mode 3; signing a different mode than the server
                // prepared could lose funds (e.g. carry-balance modes), so refuse instead.
                throw new IllegalArgumentException(ERROR_UNSUPPORTED_SEND_MODE);
            }
             String address;
            if (m.address.indexOf(':') >= 0) {
                // Deploying messages (with state init) go non-bounceable, like TON Connect wallets do.
                address = rawAddressToFriendly(m.address, m.stateInit == null);
            } else {
                address = m.address;
            }
            final JSONObject message = new JSONObject()
                .put("address", address)
                .put("amount", Long.toString(m.amount));
            if (m.body != null && m.body.length > 0) {
                message.put("payload", android.util.Base64.encodeToString(m.body, android.util.Base64.NO_WRAP));
            }
            if (m.stateInit != null && m.stateInit.length > 0) {
                message.put("stateInit", android.util.Base64.encodeToString(m.stateInit, android.util.Base64.NO_WRAP));
            }
            messages.put(message);
        }
        return new GramWalletTonConnect.Transaction(new JSONObject().put("messages", messages));
    }

    private static String depositAddress(TL_stars.starGiftDepositPayload deposit) { return null; }

    private static GramWalletTonConnect.Transaction depositTransaction(TL_stars.starGiftDepositPayload deposit) throws Exception {
        return new GramWalletTonConnect.Transaction(new JSONObject().put("messages", new JSONArray().put(new JSONObject()
                .put("address", depositAddress(deposit))
                .put("amount", Long.toString(deposit.amount))
                .put("payload", android.util.Base64.encodeToString(deposit.payload, android.util.Base64.NO_WRAP)))));
    }

    /** Sends a server-prepared NFT transfer (payments.depositStarGift) moving the collectible to a Telegram account. */
    public void depositNFT(TLRPC.User user, TL_wallet.nftItem collectible, TL_stars.starGiftDepositPayload deposit, Utilities.Callback<String> whenSent) {}

    /** whenCompleted receives whether the queued transaction eventually succeeded. */
    public void depositNFT(TLRPC.User user, TL_wallet.nftItem collectible, TL_stars.starGiftDepositPayload deposit, Utilities.Callback<String> whenSent, Utilities.Callback<Boolean> whenCompleted) {}

    /** Emulates depositNFT with a fake signature to estimate its fee; never unlocks the phrase. */
    public Runnable emulateDepositNFT(TL_stars.starGiftDepositPayload deposit, Utilities.Callback2<TL_wallet.walletTransaction, String> whenDone) { return null; }

    private void send(TLRPC.User user, String address, long amount, String comment, byte[] comment_recipient_public_key,
                      TL_wallet.nftItem collectible, String domain, Utilities.Callback<String> whenSent,
                      Utilities.Callback<TL_wallet.walletTransaction> whenQueued, GramWalletTonConnect.Transaction raw,
                      GramWalletTonConnect.Transaction rawGasless, PreparedMessage prepared) {}

    public void decryptTransactionComment(String encryptedComment, String senderAddress, Utilities.Callback2<String /* comment */, String /* error */> whenDone) {}

    public static class PreviousWallet {
        public  String address;
        public int lastUsage;
        public long balance = -1;
        public byte[] publicKey;
        public boolean loading = true;
        public boolean outdated = false;

        private  GramWalletStorage storage;

        private PreviousWallet(GramWalletStorage storage) {}
    }

    private final ArrayList<PreviousWallet> previousWallets = new ArrayList<>();
    private final List<PreviousWallet> previousWalletsView = Collections.unmodifiableList(previousWallets);
    private String previousWalletAddress;
    private final Runnable onLocalWalletsChanged = () -> {
        refreshPreviousWallets();
        notifyUpdate();
    };

    public List<PreviousWallet> getPreviousWallets() { return java.util.Collections.emptyList(); }

    public long getBalanceOfPreviousWallets() { return 0; }

    private void refreshPreviousWallets() {}

    private void updatePreviousWallet(AddressInfo info) {}

    /** The phrase is valid only during received.run(); copy it before retaining it. */
    public void getSecretPhrase(Utilities.Callback2<SecretPhrase /* secretPhrase */, String /* error */> received) {}

    public void getSecretPhrase(boolean sheet, boolean progress, Utilities.Callback2<SecretPhrase /* secretPhrase */, String /* error */> received) {}

    /**
     * {@code reportCancel}: a password request closed without a result is delivered as {@link #ERROR_CANCELLED}.
     * Without it nothing is delivered then, as before: only for callers that take that error without showing it.
     */
    private void getSecretPhrase(boolean sheet, boolean progress, boolean reportCancel, Utilities.Callback2<SecretPhrase /* secretPhrase */, String /* error */> received) {}

    private void fetchSecretPhrase(TL_wallet.secretPhraseParts secretPhraseParts, Utilities.Callback2<SecretPhrase /* secretPhrase */, String /* error */> received) {}

    private void completeFetchingSecretPhrase(long private_key, TL_wallet.encryptedSecretPhrasePart[] parts, TLRPC.TL_error[] errors, Utilities.Callback2<SecretPhrase /* secretPhrase */, String /* error */> received, AlertDialog progressDialog) {}

    public void makeSureSecretPhraseBackedUpLocally(Utilities.Callback<String /* error */> whenDone) {}

    public void makeSureSecretPhraseBackedUpLocally(boolean sheet, boolean progress, Utilities.Callback<String /* error */> whenDone) {}

    public void createNewWallet(Utilities.Callback<String> whenDone) {}

    public void importWallet(SecretPhrase phrase, Utilities.Callback<String /* error */> whenDone) {}

    public void importWallet(boolean sheet, boolean progress, SecretPhrase phrase, Utilities.Callback<String> whenDone) {}

    private void onWalletChanged() {}

    private void proveChallenge(SecretPhrase phrase, Utilities.Callback2<WalletEngine2.ImportedWalletProof, String /* error */> whenDone) {}

    private void proveChallenge(SecretPhrase input, boolean forImport, Utilities.Callback2<WalletEngine2.ImportedWalletProof, String /* error */> whenDone) {}

    private final HashMap<String, TL_wallet.walletTransaction> transactionsCache = new HashMap<>();
    public void getTransaction(String id, Utilities.Callback<TL_wallet.walletTransaction> whenDone) {}

    private final HashMap<Long, TL_wallet.walletUserAddress> cachedWalletResolvesByUser = new HashMap<>();
    private final HashMap<String, TL_wallet.walletUserAddress> cachedWalletResolvesByAddress = new HashMap<>();
    public void resolveWallet(TLRPC.User user, boolean force, Utilities.Callback2<TL_wallet.walletUserAddress, String /* error */> whenDone) {}
    public void resolveWallet(String address, Utilities.Callback2<TL_wallet.walletUserAddress, String /* error */> whenDone) {}

    public static class AddressInfo {
        public String address;
        public long balance = -1;
        public byte[] publicKey;
        public int time;
        public boolean done;
        public ArrayList<Utilities.Callback<AddressInfo>> whenDone = new ArrayList<>();
    }

    private final HashMap<String, AddressInfo> cachedAddressInfos = new HashMap<>();

    public AddressInfo getAddressBalanceAndPublicKey(String address) { return null; }

    public AddressInfo getAddressBalanceAndPublicKey(String address, Utilities.Callback<AddressInfo> whenDone) { return null; }
    private void resolveWalletPublicKey(String address, Utilities.Callback<byte[]> whenDone) {}

    private CollectiblesList liteCollectibles;

    public CollectiblesList getCollectibles() {
        if (liteCollectibles == null) {
            liteCollectibles = new CollectiblesList();
        }
        return liteCollectibles;
    }

    /**
     * The wallet's record of a gift that sits in this wallet: the loaded collectible with the gift's NFT address or,
     * while the collectibles (loaded in pages) don't have it, a minimal one made from the gift. Enough for a transfer
     * the server prepares ({@link #depositNFT}): its pending transaction shows the gift, the collectibles track it by
     * the address.
     */
    public TL_wallet.nftItem collectibleOf(TL_stars.TL_starGiftUnique gift) { return null; }

    /** Top-up payments' comments (PreparedMessage.asTopUp) with the gifts they buy, oldest first; at most this many. */
    private static final int TOP_UP_LIMIT = 50;
    private ArrayList<String> topUpComments;
    private HashMap<String, TL_stars.StarGift> topUpGifts;

    private SharedPreferences topUpPrefs() { return null; }

    private void loadTopUps() {}

    /** Keeps the gift a top-up payment buys by the payment's comment, which its confirmed row carries too. */
    private void rememberTopUp(PreparedMessage prepared) {}

    /**
     * A top-up payment's row, a plain outgoing transfer to the top-up address, drawn as the purchase of its gift (as
     * while it was pending): read as a transfer it would offer to send there again, and a second payment with the same
     * comment is never credited.
     */
    private void tagTopUpRows(ArrayList<TL_wallet.walletTransaction> rows) {}

    /**
     * The gift of a pending on-chain gift operation ({@link PreparedMessage#withPending}) as its row's NFT: the loaded
     * collectible with the gift's address or a minimal one (a gift being bought isn't in the wallet), null without a
     * unique gift. Only shown: the row is never tracked as a collectible transfer.
     */
    private TL_wallet.nftItem pendingGiftItem(TL_stars.StarGift gift) { return null; }

    /**
     * The amount of a pending on-chain gift operation's row. OnchainGiftTransaction reads the kind and the sign from
     * it: what the wallet sends is negative, as in the server's rows (a positive Buy would read as "Sold"). Accepting or
     * withdrawing an offer brings Grams in, and 0 leaves the figures to the action (its price, its refund) instead of
     * showing the gas sent as received.
     */
    private static long pendingGiftAmount(TL_wallet.WalletOnchainGiftAction action, long amount) { return 0; }

    public class CollectiblesList {

        public final ArrayList<TL_wallet.nftItem> collectibles = new ArrayList<>();
        private final ArrayList<TL_wallet.nftItem> serverCollectibles = new ArrayList<>();
        private final ArrayList<TL_wallet.walletTransaction> collectibleTransfers = new ArrayList<>();
        private final ArrayList<Runnable> listeners = new ArrayList<>();
        private String address = getAddress();
        private String lastOffset = "";
        private boolean endReached;
        private boolean loaded;
        private boolean loading;
        private boolean refreshing;
        private boolean refreshPending; // an invalidate() came during a refresh: one more runs after it
        private long refreshedAt; // when the first of the loaded pages was asked for
        private String error;
        private int reqId = -1;

        private CollectiblesList() {}

        private void setAddress(String address) {}

        public boolean isLoading() { return false; }

        public boolean isLoaded() { return false; }

        public boolean isEndReached() { return false; }

        public String getError() { return null; }

        /**
         * The whole inventory as the server had it after {@code since} (SystemClock.elapsedRealtime): every page is
         * loaded, without an error, no request is on its way (a refresh keeps the old pages until its answer), and
         * the pages were asked for after that moment. Only then an NFT that isn't listed has left the wallet: the list
         * outlives the wallet's screen, and a complete one may be as old as the previous visit.
         */
        boolean isCompleteSince(long since) { return false; }

        public void load() {}

        public void invalidate() {}

        private void load(boolean refresh) {}

        private void appendOrReplace(TL_wallet.nftItem item) {}

        /** Puts a fresh copy of a unique gift into the loaded collectibles, e.g. after a Fragment listing changed. */
        public void replaceGift(TL_stars.TL_starGiftUnique gift) {}

        /** Whether the collectible is being sent away and should no longer be shown as owned. */
        public boolean isSending(String address) { return false; }

        private boolean containsCollectible(String address) { return false; }

        private void onTransferQueued(TL_wallet.walletTransaction transfer) {}

        private void onTransferUpdated(TL_wallet.walletTransaction transfer) {}

        /** Whether the loaded collectibles have the NFT and it isn't being sent away. */
        public boolean has(String nftAddress) { return false; }

        private void updateVisibleCollectibles() {}

        public void cancel() {}

        private void cancelRequest() {}

        public void clear() {}

        public void subscribe(Runnable listener) {}

        public void unsubscribe(Runnable listener) {}

        private void notifyUpdate() {}
    }

    public TransactionsList getTransactions() { return null; }

    public class TransactionsList {

        public final TransactionCell.SmartWalletAddressFormatter addressFormatter = new TransactionCell.SmartWalletAddressFormatter();
        public ArrayList<TL_wallet.walletTransaction> transactions = new ArrayList<>();
        public ArrayList<TL_wallet.walletTransaction> allTransactions = new ArrayList<>();
        private final HashSet<String> streamTransactionIds = new HashSet<>();
        private final HashMap<String, String> streamTraces = new HashMap<>(); // transaction id -> trace, until finalized
        // stream id -> row that represents it; a signed send keeps its own object, whose id becomes the server id later
        private final HashMap<String, TL_wallet.walletTransaction> streamRows = new HashMap<>();
        // trace -> this device's staking send in it: the pool's refunds and payouts in that trace are part of its row
        private final HashMap<String, TL_wallet.walletTransaction> stakingTraces = new HashMap<>();

        private void onStreamEvent(JSONObject event) {}

        private String streamTransactionId(JSONObject transaction) { return null; }

        @Nullable
        private TL_wallet.walletTransaction fromStreamTransaction(JSONObject transaction, JSONObject event) { return null; }

        private JSONObject addressBookInfo(JSONObject event, String address) { return null; }

        private boolean matchesPendingTransaction(TL_wallet.walletTransaction t) { return false; }

        /** This device's staking send that {@code remote} is, without confirming it. */
        private TL_wallet.walletTransaction pendingStakingSend(TL_wallet.walletTransaction remote) { return null; }

        private TL_wallet.walletTransaction reconcileSignedTransaction(TL_wallet.walletTransaction remote) { return null; }

        private boolean containsRow(TL_wallet.walletTransaction row) { return false; }

        private TL_wallet.walletTransaction findStreamRow(String id, TL_wallet.walletTransaction converted) { return null; }

        private boolean isStreamRow(TL_wallet.walletTransaction t) { return false; }

        /** Server row lookup: by id, then by stream rows whose id differs from the server's (signed sends, NFT transfers). */
        private TL_wallet.walletTransaction findLocalTransaction(TL_wallet.walletTransaction remote) { return null; }

        /** The server now lists {@code remote}; stream rows representing it no longer need to be retained. */
        private void forgetStreamRows(TL_wallet.walletTransaction remote) {}

        private boolean replaceFromRemote(TL_wallet.walletTransaction local, TL_wallet.walletTransaction remote) { return false; }

        private void invalidateStreamTrace(String trace) {}

        private void resolveStreamPeer(TL_wallet.walletTransaction t) {}

        private void insertStreamTransaction(TL_wallet.walletTransaction t) {}

        private String lastOffset = "";
        private boolean endReached;

        private boolean loadingInvalidation;
        private int invalidationReqId = -1;

        private boolean loading;
        private int reqId = -1;

        private TransactionsList() {}

        public boolean isLoading() { return false; }

        public boolean hasEndReached() { return false; }

        public void invalidate() {}

        private void updatedTransactions() {}

        public void load() {}

        public boolean isEndReached() { return false; }

        public void clear() {}

        @Nullable
        private TL_wallet.walletTransaction findTransactionById(ArrayList<TL_wallet.walletTransaction> list, String id) { return null; }

        public void cancel() {}

        private void appendOrReplace(TL_wallet.walletTransaction t) {}

        private void notifyUpdate() {}
    }

    private ConnectionsManager getConnectionsManager() { return null; }

    private int now() { return 0; }

    private void loadPrefs() {}

    private void savePrefs() {}

    private static final long TWO_DECIMAL_THRESHOLD = 1_000_000_000L / 100;
    private static DecimalFormat gramsFormat;

    public static String formatGrams(long amount) { return null; }
    public static String formatGrams(long amount, boolean manyZeros) { return null; }

    // Balances are truncated (two decimals from one gram, three below), so the shown amount is never more than what's available.
    public static String formatGramsBalance(long amount, boolean manyZeros) { return null; }

    public static CharSequence formatGramsWithUnit(long amount) { return null; }

    public static CharSequence formatGramsWithUnit(long amount, boolean manyZeros) { return null; }

    public static CharSequence formatGramsBalanceWithUnit(long amount, boolean manyZeros) { return null; }

    public static CharSequence formatGramsWithUnit(CharSequence formattedAmount) { return null; }

    public static CharSequence formatGramCapital(long amount) { return null; }

    public static CharSequence formatGramCapital(long amount, boolean manyZeros) { return null; }

    public static CharSequence formatGramCapital(CharSequence formattedAmount) { return null; }

    private static CharSequence formatAmountWithUnit(String key, int otherRes, CharSequence formattedAmount) { return null; }

    public static SpannableStringBuilder formatGramsScaled(long amount) { return null; }

    public static SpannableStringBuilder formatGramsScaled(long amount, float scale) { return null; }

    public static SpannableStringBuilder formatGramsScaled(String value, float scale) { return null; }

    public CharSequence formatCurrency(long nanogramsAmount) { return null; }

    public CharSequence formatCurrency(long nanogramsAmount, boolean manyZeros) { return null; }

    private Context getContext() { return null; }

    public static final class SecretPhrase implements AutoCloseable {
        private  byte[] bytes;
        private boolean closed;

        public SecretPhrase(byte[] bytes) {}

        public static SecretPhrase fromWords(List<String> words) { return null; }

        private void checkOpen() {}

        private static boolean isSeparator(byte b) { return false; }

        public synchronized int wordCount() { return 0; }

        public synchronized boolean isEmpty() { return false; }
        public synchronized int byteCount() { return 0; }

        public synchronized byte[] copyBytes() { return null; }
        public synchronized SecretPhrase copy() { return null; }

        public synchronized SecretPhrase firstWords(int count) { return null; }

        public synchronized ArrayList<String> toWordsForDisplay() { return null; }

        @Override public synchronized void close() {}

        @Override public String toString() { return null; }

        static void deliver(SecretPhrase phrase, Utilities.Callback<SecretPhrase> callback) {}
    }

}
