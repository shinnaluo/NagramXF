package org.telegram.ui.Wallet;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_toncenter;
import org.telegram.tgnet.tl.TL_wallet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@Keep
public class WalletEngine2 implements AutoCloseable {

    public  int currentAccount;
    public  String address;
    public  byte[] publicKey;

    private long ptr;
    private volatile boolean closed;
    private  HttpTransport transport;
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, "WalletEngine2"));
    // Accessed only on worker; callbacks are delivered on the UI thread.
    private PendingSend pendingSend;
    private ScheduledFuture<?> resolutionTask;
    private long nextAuxiliaryRequestId = -1;

    /** Returns the 2,048 English mnemonic words in their canonical order. */
    private static String[] mnemonicWordlist;
    private static native String[] mnemonicWordlist();
    public static String[] getMnemonicWordlist() { return null; }

    /**
     * Returns whether the phrase is a valid Rotation mnemonic supported by TG Wallet.
     * Call off the UI thread. This does not check a deployed contract or wallet ownership.
     * Invalid, unsupported, null and empty phrases return false; engine failures propagate.
     */
    public static boolean isTgWalletSecretPhrase(@Nullable SecretPhrase secretPhrase) { return false; }

    /** Returns the current signing public key after validating the complete rotation phrase. */
    public static byte[] secretPhraseToPublicKey(SecretPhrase secretPhrase) { return null; }

    /**
     * Returns the 32-byte address anchor public key derived from the first 12 words.
     * Accepts 12- or 24-word Rotation phrases; only the anchor half is validated.
     * The anchor stays fixed across signing-key rotations. Call off the UI thread.
     */
    public static byte[] secretPhraseToAnchorPublicKey(SecretPhrase secretPhrase) { return null; }

    /**
     * Derives the friendly non-bounceable Wallet rev00 mainnet address in workchain 0.
     * Accepts a valid 12- or 24-word TG Wallet Rotation mnemonic; both halves of a
     * 24-word phrase are validated. The anchor preserves the address across signing-key
     * rotations. This is not a generic TON/BIP39 wallet-discovery helper, and does not
     * verify that the phrase's signing key still controls the deployed wallet.
     * Call off the UI thread. No network access or persistent storage is used.
     * Throws IllegalArgumentException for an invalid or unsupported phrase.
     */
    public static String secretPhraseToAddress(SecretPhrase secretPhrase) { return null; }

    /** Uses wallet-engine derived sessions and signData through the native adapter.
     * Call off the UI thread; session private keys stay in Rust. */
    static JSONObject tonConnectCrypto(SecretPhrase secretPhrase, TL_wallet.tonConnectSession session,
            String address, byte[] publicKey, JSONObject parameters) throws JSONException {
        if (session == null || session.nonce == null || session.dapp_client_id == null
                || secretPhrase == null || address == null || publicKey == null) {
            throw new IllegalArgumentException("Missing TON Connect crypto parameters");
        }
        parameters.put("dappClientId", session.dapp_client_id);
        parameters.put("sessionNonce", Base64.encodeToString(session.nonce, Base64.NO_WRAP));
        parameters.put("clientId", session.client_id);
        parameters.put("walletPublicKey", Base64.encodeToString(publicKey, Base64.NO_WRAP));
        parameters.put("walletAddress", address);
        byte[] phrase = secretPhrase.copyBytes();
        byte[] output = null;
        try {
            output = nativeTonConnectCrypto(phrase, parameters.toString().getBytes(StandardCharsets.UTF_8));
            return new JSONObject(new String(output, StandardCharsets.UTF_8));
        } finally {
            Arrays.fill(phrase, (byte) 0);
            if (output != null) Arrays.fill(output, (byte) 0);
        }
    }

    static native boolean isValidCellBoc(String boc);

    static boolean sameTonConnectAddress(String first, String second) { return false; }

    void previewTonConnect(GramWalletTonConnect.Transaction request, Utilities.Callback2<TL_wallet.walletTransaction, String> callback) {}

    void prepareTonConnectTransfer(SecretPhrase secretPhrase, GramWalletTonConnect.Transaction request, String operationId,
            Utilities.Callback2<TL_wallet.sendTransfer, String> callback) {}

    /**
     * Two server-prepared variants of one operation for wallet.sendTransfer (gasless Accept Offer): {@code normal}
     * becomes data_normal (external message), {@code gasless} becomes data_gasless (internal_signed message the
     * relayer submits). Each is signed against a freshly fetched seqno, the gasless one second: seqno only grows, so
     * either both carry the same seqno and exclude each other, or the normal one is already stale and can't execute.
     * If the gasless variant can't be signed (e.g. an undeployed wallet), the normal one is returned alone.
     */
    void prepareTonConnectTransferPair(SecretPhrase secretPhrase, GramWalletTonConnect.Transaction normal, GramWalletTonConnect.Transaction gasless,
            String operationId, Utilities.Callback2<TL_wallet.sendTransfer, String> callback) {}

    void previewSignMessage(GramWalletTonConnect.Transaction request, Utilities.Callback<String> callback) {}

    void signMessage(SecretPhrase secretPhrase, GramWalletTonConnect.Transaction request, String operationId,
            Utilities.Callback2<String, String> callback) {}

    /** Signs protocol-specific data hashes; never exposes a generic raw-key signing operation. */
    static JSONObject signData(SecretPhrase phrase, TL_wallet.tonConnectSession session, String address,
            byte[] publicKey, JSONObject payload, String domain, int timestamp) throws JSONException {
        JSONObject signed = tonConnectCrypto(phrase, session, address, publicKey, new JSONObject()
                .put("signData", payload).put("signDomain", domain).put("timestamp", timestamp));
        return new JSONObject().put("signature", signed.getString("signature")).put("address", signed.getString("address"))
                .put("timestamp", timestamp).put("domain", domain).put("payload", payload);
    }

    private static native void nativePreviewSignMessage(long handle, String[] fields, long validUntil);
    private static native String nativeSignMessage(long handle, byte[] phrase, String[] fields, long validUntil, String operationId);

    private static native TL_wallet.walletTransaction nativePreviewTonConnect(long handle, String[] fields, long validUntil);
    private static native PreparedSend nativePrepareTonConnectTransfer(long handle, byte[] phrase, String[] fields, long validUntil, String operationId);

    private static native byte[] nativeTonConnectCrypto(byte[] phrase, byte[] parameters);

    /** Public material for an imported wallet's ownership proof; publicKey is the address anchor. */
    @Keep
    public static final class ImportedWalletProof {
        public  byte[] publicKey;
        public  int timestamp;
        public  byte[] signature;

        @Keep
        private ImportedWalletProof(byte[] publicKey, int timestamp, byte[] signature) {}
    }

    /**
     * Signs a TON Connect ownership proof for an imported Rotation mnemonic.
     * Call off the UI thread; no engine instance, network access or persistent storage is used.
     * Validates the full Rotation mnemonic, then signs with the anchor key. MTProto
     * import derives the address from publicKey and verifies with that same key.
     * The current signing half remains necessary for subsequent wallet operations.
     * Pass the exact challenge domain and payload, and server-adjusted Unix seconds.
     * The caller handles challenge expiry and obtains a new challenge for each submission.
     */
    public static ImportedWalletProof createImportProof(SecretPhrase phrase, String domain, String payload, int timestamp) { return null; }

    /** Signs an existing wallet's address-bound proof with its current signing key. */
    public static ImportedWalletProof createOwnershipProof(SecretPhrase phrase, String domain, String payload, int timestamp) { return null; }

    private static ImportedWalletProof createProof(SecretPhrase phrase, String domain, String payload, int timestamp, boolean forImport) { return null; }

    /**
     * Decrypts a base64 raw TON encrypted-comment payload (64..1024 decoded bytes,
     * excluding the opcode and BOC wrapper). Uses the Rotation mnemonic's anchor key.
     * senderAddress is the actual sender, also for outgoing transfers.
     * Call off the UI thread. No engine instance, network or persistent storage is needed.
     * Throws IllegalArgumentException for invalid inputs and IllegalStateException if
     * authentication/decryption fails. Never returns unauthenticated plaintext.
     */
    public static String decryptComment(SecretPhrase secretPhrase, String senderAddress, String encryptedComment) { return null; }

    private static byte[] decodeEncryptedComment(String comment) { return null; }

    private static String encryptedCommentBody(byte[] payload) { return null; }

    /**
     * Parses a raw or user-friendly TON address, including its checksum and flags.
     * Returns false for null, empty or malformed input. Accepts mainnet and testnet
     * formats; this checks the address format, not whether an account exists on-chain.
     */
    public static boolean isValidAddress(@Nullable String address) { return false; }

    /** Checks a transfer destination, rejecting friendly addresses marked as testnet-only. */
    public static boolean isValidRecipientAddress(@Nullable String address) { return false; }

    /** Formats a validated address as a non-bounceable, user-friendly mainnet address. */
    static String toUserFriendlyAddress(String address) { return null; }

    public WalletEngine2(int currentAccount, String address, byte[] publicKey) {}

    /** Returns the current balance in nanograms, or an error, on the UI thread. */
    public synchronized void balance(
        Utilities.Callback2<Long, String /* error message*/> onResult
    ) {}

    /**
     * Emulates an exact-value transfer without unlocking the phrase. Encrypted comments
     * use a placeholder with the same padding and cell layout to estimate their fee.
     * A null recipient public key selects a plaintext comment.
     * Returns an idempotent cancellation callback. Cancellation skips queued work and
     * suppresses undelivered results; an already running native call is not interrupted.
     */
    public Runnable emulateSend(
        String address,
        long amount,
        String comment,
        byte[] comment_recipient_public_key,
        Utilities.Callback2<TL_wallet.walletTransaction, String /* error message */> onResult
    ) { return null; }

    // Application funding policy, matching wallet-engine's NFT example. These are
    // attached/forwarded values, not the estimated transaction fee.
    private static final long NFT_ATTACHED_NANOGRAMS = 100_000_000L;
    private static final long NFT_FORWARD_NANOGRAMS = 10_000_000L;
    // Worker-thread only. Preparation still receives and validates both addresses explicitly.
    private String nftPreviewRecipient;
    private String nftPreviewAddress;
    private String nftPreviewComment;
    private String nftPreviewOperationId;

    /** Validates current NFT ownership and emulates its transfer. Callback runs on the UI thread. */
    public synchronized Runnable emulateSendNFT(String address, String gift_address,
            Utilities.Callback2<TL_wallet.walletTransaction, String> onResult) { return null; }

    public synchronized Runnable emulateSendNFT(String address, String gift_address, String comment,
            Utilities.Callback2<TL_wallet.walletTransaction, String> onResult) { return null; }

    /** Prepares a normal signed NFT transfer for wallet.sendTransfer; does not broadcast. */
    public synchronized void prepareSendNFT(SecretPhrase secret_phrase, String address, String gift_address,
            Utilities.Callback2<TL_wallet.sendTransfer, String> onResult) {}

    public synchronized void prepareSendNFT(SecretPhrase secret_phrase, String address, String gift_address, String comment,
            Utilities.Callback2<TL_wallet.sendTransfer, String> onResult) {}

    private static native TL_wallet.walletTransaction nativeEmulateSendNFT(long handle, String address,
            String nftAddress, byte[] comment, String operationId, long attachedNanograms, long forwardNanograms);
    private static native PreparedSend nativePrepareSendNFT(long handle, byte[] phrase, String address,
            String nftAddress, byte[] comment, String operationId, long attachedNanograms, long forwardNanograms);

    private static byte[] encryptedCommentPreview(int commentLength) { return null; }

    /** Emulates external key rotation using fake signatures, without unlocking a phrase. */
    public void emulateRotateKey(
        Utilities.Callback2<TL_wallet.walletTransaction, String /* error */> onResult
    ) {}

    /**
     * Prepares alternative key-rotation BOCs without submitting or saving them.
     * Both forms share one replacement signing key, seqno and expiration. A null
     * gasless_address leaves data_gasless null. The callback runs on the UI thread.
     * Persist the replacement phrase before submitting one selected BOC, retain
     * the old phrase until confirmation, and block other signing while unresolved.
     * newPublicKey is the signing key; the wallet address and anchor key stay fixed.
     */
    public void prepareRotateKey(
        SecretPhrase secret_phrase,
        @Nullable String gasless_address,
        Utilities.Callback4<TL_wallet.sendTransfer, SecretPhrase /* newSecretPhrase */,
            byte[] /* newPublicKey */, String /* error */> onResult
    ) {}

    /**
     * Loads a single-transfer transaction for this wallet from Toncenter.
     * Calls done on the UI thread, with null if missing, unsupported or the lookup fails.
     * id is a local chain-derived identifier, not a server history id; fee is the
     * account transaction fee, not the full trace fee. Encrypted comments contain the
     * raw payload in Base64, excluding the opcode and BOC wrapper, for decryptComment().
     */
    public void getTransactionByHash(String tx_hash, Utilities.Callback<TL_wallet.walletTransaction> done) {}

    private static TL_wallet.walletTransaction parseTransactionResponse(byte[] response) throws Exception {
        final JSONObject envelope = new JSONObject(new String(response, StandardCharsets.UTF_8));
        final JSONArray transactions = envelope.getJSONArray("transactions");
        if (transactions.length() != 1) return null;
        final JSONObject transaction = transactions.getJSONObject(0);
        final JSONObject incoming = transaction.optJSONObject("in_msg");
        final JSONArray outgoing = transaction.getJSONArray("out_msgs");
        final boolean isIncoming = incoming != null && !incoming.isNull("source")
            && !incoming.getString("source").isEmpty();
        if (isIncoming ? outgoing.length() != 0 : outgoing.length() != 1) return null;
        final JSONObject message = isIncoming ? incoming : outgoing.getJSONObject(0);
        final String peerField = isIncoming ? "source" : "destination";
        if (message.isNull(peerField)) return null;
        final long amount = Long.parseLong(message.getString("value"));
        final long fee = Long.parseLong(transaction.getString("total_fees"));
        if (amount < 0 || fee < 0) return null;
        final TL_wallet.walletTransaction result = createTransaction(message.getString(peerField), amount);
        result.incoming = isIncoming;
        result.tx_hash = transaction.getString("hash");
        result.id = "chain:" + result.tx_hash + (isIncoming ? ":in:0" : ":out:0");
        result.date = Math.toIntExact(transaction.getLong("now"));
        result.fee = fee;
        result.failed = transaction.getJSONObject("description").getBoolean("aborted")
            || message.optBoolean("bounced", false);
        result.phase = result.failed ? SendPhase.FAILED : SendPhase.CONFIRMED;
        result.comment_encrypted = isEncryptedComment(message);
        final JSONObject content = message.optJSONObject("message_content");
        final JSONObject decoded = content == null ? null : content.optJSONObject("decoded");
        if (result.comment_encrypted) {
            result.comment = encryptedCommentPayload(content.getString("body"));
        } else if (decoded != null && "text_comment".equals(decoded.optString("type"))) {
            result.comment = decoded.getString("comment");
        }
        return result;
    }

    static String encryptedCommentPayload(String body) { return null; }

    /** Extracts the plain text from a text_comment message body BOC, or null when the body is not one.
     *  Unlike encrypted payloads the last cell may be bit-truncated, so its completion bit is stripped.
     *  The streaming API returns decoded=null on confirmed events, so comments must come from the BOC. */
    static String textCommentFromBody(String body) { return null; }

    private static int readBocInt(java.nio.ByteBuffer boc, int size) { return 0; }

    /**
     * Loads a transaction from Toncenter by hash and decrypts its encrypted comment.
     * The callback runs on the UI thread and receives a null error on success.
     */
    public void decryptTransactionComment(
        SecretPhrase secretPhrase,
        String transactionTxHash,
        Utilities.Callback2<String /* comment */, String /* error; null on success */> onResult
    ) {}

    private String decryptTransactionCommentResponse(byte[] phrase, byte[] response) throws Exception {
        final JSONObject envelope = new JSONObject(new String(response, StandardCharsets.UTF_8));
        final JSONArray transactions = envelope.optJSONArray("transactions");
        if (transactions == null) {
            throw new IllegalStateException("Toncenter returned an invalid transaction response");
        }
        if (transactions.length() == 0) {
            throw new IllegalStateException("Transaction not found");
        }

        String decrypted = null;
        int decryptedCount = 0;
        int encryptedCount = 0;
        RuntimeException decryptionFailure = null;
        for (int transactionIndex = 0; transactionIndex < transactions.length(); transactionIndex++) {
            final JSONObject transaction = transactions.getJSONObject(transactionIndex);
            final JSONObject incoming = transaction.optJSONObject("in_msg");
            if (isEncryptedComment(incoming)) {
                encryptedCount++;
                try {
                    decrypted = decryptMessageComment(phrase, incoming);
                    decryptedCount++;
                } catch (RuntimeException e) {
                    decryptionFailure = e;
                }
            }

            final JSONArray outgoing = transaction.optJSONArray("out_msgs");
            if (outgoing == null) continue;
            for (int messageIndex = 0; messageIndex < outgoing.length(); messageIndex++) {
                final JSONObject message = outgoing.getJSONObject(messageIndex);
                if (!isEncryptedComment(message)) continue;
                encryptedCount++;
                try {
                    decrypted = decryptMessageComment(phrase, message);
                    decryptedCount++;
                } catch (RuntimeException e) {
                    decryptionFailure = e;
                }
            }
        }

        if (encryptedCount == 0) {
            throw new IllegalStateException("Transaction has no encrypted comment");
        }
        if (decryptedCount == 0) {
            throw decryptionFailure != null
                ? decryptionFailure
                : new IllegalStateException("Transaction comment could not be decrypted");
        }
        if (decryptedCount != 1) {
            throw new IllegalStateException("Transaction contains multiple decryptable comments");
        }
        return decrypted;
    }

    private String decryptMessageComment(byte[] phrase, JSONObject message) { return null; }

    static boolean isEncryptedComment(JSONObject message) { return false; }

    /**
     * Prepares signed BOCs for wallet.sendTransfer without broadcasting them.
     * Uses the library's prepare_transfer API; both variants share fresh seqno and
     * expiration. A null gasless_address leaves data_gasless null, although the
     * library prepares both forms. The callback runs on the UI thread, with a
     * null error on success.
     * The gasless BOC is a complete relaxed internal_signed message; the relayer
     * supplies its source and gas when submitting it. No refund action is added.
     * The caller owns submission, retries and confirmation of the returned BOCs;
     * preparation does not register a pending send with this engine.
     * The second callback argument is the exact encrypted comment sent, as raw Base64
     * without the opcode or BOC wrapper, suitable for decryptComment(). It is null
     * for unencrypted comments or on failure.
     * A null recipient public key sends plaintext; otherwise the supplied 32-byte
     * Ed25519 key is used directly, without fetching a key from the provider.
     */
    public void prepareSend(
        SecretPhrase secret_phrase,
        String address,
        long amount,
        String comment,
        byte[] comment_recipient_public_key,
        String gasless_address,
        Utilities.Callback3<TL_wallet.sendTransfer, String /* encrypted_comment */, String /* error */> onResult
    ) {}

    public static boolean isPendingPhase(SendPhase phase) { return false; }

    private static class PendingSend {
         String operationId;
         SendCallbacks callbacks;
        SendPhase phase;
        String resolutionError;

        PendingSend(TL_wallet.walletTransaction transaction, SendCallbacks callbacks) {}
    }

    @Keep
    private static class SendResolution {
         String operationId;
         SendPhase phase;
         String transactionHash;
         String error;
         long retryAfterMs;

        @Keep
        SendResolution(String operationId, int nativePhase, String transactionHash, String error, long retryAfterMs) {}
    }

    private long resolvePendingSend() { return 0; }

    private void resolveBeforeNewSend() {}

    private static String errorMessage(Exception e) { return null; }

    @Keep
    private static class SendCallbacks {
         Utilities.Callback3<SendPhase, String, String> callback;
        SendPhase phase = SendPhase.IDLE;
        String error;
        String transactionHash;

        SendCallbacks(Utilities.Callback3<SendPhase, String, String> callback) {}

        @Keep
        synchronized void state(int nativePhase, String error, String transactionHash) {}

        void dispatch(SendPhase phase, String error, String transactionHash) {}

        synchronized void failed(String error) {}
    }

    /**
     * Generates and submits a replacement signing key. Both callbacks run on the UI thread.
     * onNewSecretPhrase must persist the replacement before returning; throwing aborts submission.
     * Retain the old phrase until on-chain confirmation, including after SUBMISSION_UNKNOWN.
     * The callback's public key is the new signing key; this wallet's anchor publicKey is unchanged.
     * This call reports submission status without waiting for on-chain confirmation.
     */
    public void rotateKey(
        SecretPhrase current_secret_phrase,
        Utilities.Callback2<SecretPhrase /* new secret phrase */, byte[] /* new public key */> onNewSecretPhrase,
        Utilities.Callback2<SendPhase, String /* error message */> onState
    ) {}

    @Keep
    private static class RotationCallbacks extends SendCallbacks {
        private  Utilities.Callback2<SecretPhrase, byte[]> onReplacement;

        RotationCallbacks(Utilities.Callback2<SendPhase, String> onState,
                          Utilities.Callback2<SecretPhrase, byte[]> onReplacement) {super((phase, error, transactionHash) -> onState.run(phase, error)); }

        @Keep
        private void replacement(byte[] phrase, byte[] publicKey) {}
    }

    @Override
    public synchronized void close() {}

    private static native long nativeCreate(int currentAccount, String address, byte[] publicKey, HttpTransport transport, String journalDirectory);
    private static native TL_wallet.walletTransaction nativeEmulateSend(long handle, String address, long amount, byte[] comment, boolean comment_encrypted);
    private static native byte[] nativeDecryptComment(long handle, byte[] phrase, String sender, String body);
    private static native byte[] nativeDecryptRawComment(byte[] phrase, String sender, String body);
    private static native TL_wallet.walletTransaction nativeSend(long handle, byte[] phrase, String address, long amount, byte[] comment, byte[] comment_recipient_public_key, String operationId, SendCallbacks callbacks);
    @Keep
    private static class PreparedSend {
         TL_wallet.sendTransfer transfer;
         String encryptedCommentBody;

        @Keep
        PreparedSend(String externalBoc, String internalBoc, String encryptedCommentBody) {}

        private static byte[] decodeTransferBoc(String boc) { return null; }
    }

    @Keep
    private static class PreparedRotation {
         TL_wallet.sendTransfer transfer;
         SecretPhrase newSecretPhrase;
         byte[] newPublicKey;

        @Keep
        PreparedRotation(String externalBoc, String internalBoc, byte[] phrase, byte[] publicKey) {}
    }

    private static native TL_wallet.walletTransaction nativeEmulateRotateKey(long handle, String address);
    private static native String nativeMessageBodyHash(String boc);
    private static native PreparedRotation nativePrepareRotateKey(long handle, byte[] phrase, String gaslessAddress);
    private static native PreparedSend nativePrepareSend(long handle, byte[] phrase, String address, long amount, byte[] comment, byte[] comment_recipient_public_key, String gaslessAddress, String operationId);
    private static native SendResolution nativeResolvePending(long handle);
    private static native void nativeRotateKey(long handle, byte[] phrase, String operationId, RotationCallbacks callbacks);
    private static native long nativeBalance(long handle);
    private static native void nativeClose(long handle);
    private static native byte[] nativeSecretPhraseToPublicKey(byte[] secretPhrase);
    private static native String nativeSecretPhraseToAddress(byte[] secretPhrase);
    private static native ImportedWalletProof nativeCreateImportProof(byte[] phrase, byte[] domain, byte[] payload, int timestamp, boolean forImport);
    private static native boolean nativeIsValidAddress(String address);
    private static native String nativeTransactionAddress(String address);

    @Keep
    private static TL_wallet.walletTransaction createTransaction(String address, long amount) { return null; }

    @Keep
    private static void setTransactionPhase(TL_wallet.walletTransaction transaction, int nativePhase) {}

    /** Explicit values match wallet-engine's SendPhase, independently of enum order. */
    @Keep
    public enum SendPhase {
        IDLE(1), VALIDATING(2), AUTHORIZING(3), PREPARING(4), PERSISTING(5),
        READY_TO_SUBMIT(6), SUBMITTING(7), SUBMISSION_UNKNOWN(8), SUBMITTED(9),
        HANDED_OFF(10), CONFIRMED(11), REPLACED(12), SEQUENCE_NUMBER_CONSUMED(13),
        EXPIRED(14), SUPERSEDED(15), FAILED(16), CANCELLED(17);

        private  int nativeValue;

        SendPhase(int nativeValue) {}

        private static SendPhase fromNative(int value) { return null; }
    }

    /**
     * Whether tracking has reached a terminal outcome. Submission alone is not final;
     * SUBMITTED, HANDED_OFF and SUBMISSION_UNKNOWN still need on-chain resolution.
     */
    public static boolean isFinalPhase(SendPhase phase) { return false; }

    public static boolean isFailedPhase(SendPhase phase) { return false; }

    @Keep
    public static class HttpTransport {

        public  int currentAccount;
        private final HashMap<Long, Pending> pending = new HashMap<>();
        private boolean closed;

        private static class Pending {
            final CountDownLatch done = new CountDownLatch(1);
            int token;
            byte[] body;
            HostException error;

            synchronized void complete(byte[] body, HostException error) {}
        }

        @Keep
        private static class HostException extends RuntimeException {
            // Matches wallet-engine's StatuslessHostErrorKind.
            @Keep final int kind;

            HostException(int kind) {super("Wallet provider request failed"); }
        }

        public HttpTransport(int currentAccount) {}

        @Keep
        public byte[] execute(long id, String url, boolean post, byte[] body, long timeoutMs) { return null; }

        @Keep
        public void cancel(long id) {}

        public void close() {}

        private ConnectionsManager getConnectionsManager() { return null; }
    }

}
