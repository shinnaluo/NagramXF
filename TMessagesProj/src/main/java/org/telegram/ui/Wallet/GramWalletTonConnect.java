package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.ui.Wallet.WalletImportFragment.formatAddressTwoLines;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.WebFile;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.MessageDrawable;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LoadingSpan;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

public class GramWalletTonConnect {

    public  int currentAccount;
    public  GramWallet wallet;
    private final HashSet<Long> disconnecting = new HashSet<>();

    public final ArrayList<TL_wallet.tonConnectSession> sessions = new ArrayList<>();

    public static final class ConnectRequest {
         String json, manifestUrl, traceId, embedded;
        TL_wallet.tonConnectSession session;
        boolean busy;

        ConnectRequest(TL_wallet.tonConnectSession session, String json, String manifestUrl, String traceId, String embedded) {}
    }

    public GramWalletTonConnect() {}

    public GramWalletTonConnect(GramWallet wallet) {}

    private int requestingSessionsReqId = -1;
    public boolean isLoadingSessions() { return false; }
    private void requestSessions() {}
    public void createSession(String dappClientId, String manifestUrl, String requestJson,
            String traceId, String embeddedRequest, Utilities.Callback2<ConnectRequest, String> whenDone) {}

    public void onSessionUpdate(TL_wallet.tonConnectSession session) {}

    public boolean requestsProof(ConnectRequest context) { return false; }

    public void approveSession(ConnectRequest context, Utilities.Callback<String> whenDone) {}

    public void disconnectSession(TL_wallet.tonConnectSession session, Utilities.Callback<String /* error */> whenDone) {}

    private void disconnectSessionOnUIThread(TL_wallet.tonConnectSession session, Utilities.Callback<String> whenDone) {}

    private void approveSessionOnUIThread(ConnectRequest context, Utilities.Callback<String> whenDone) {}

    /** Prepares an OAuth grant without activating the session or publishing a connect event. */
    private void prepareOauthSession(TLRPC.TL_urlAuthResultRequest auth, String address, byte[] publicKey,
            Utilities.Callback2<TL_wallet.inputTonConnectOauthSession, String> whenDone) {}

    static boolean sameIcon(TLRPC.WebDocument first, TLRPC.WebDocument second) { return false; }

    private boolean canSubmit(ConnectRequest context, TL_wallet.tonConnectSession approved, String address, byte[] publicKey) { return false; }


    private static final class Prepared {
         String clientId;
         byte[] challengeAnswer, body;
        TL_wallet.walletOwnershipProof proof;
        Prepared(JSONObject json) throws JSONException {
            clientId = json.getString("clientId");
            challengeAnswer = json.has("challengeAnswer") ? Base64.decode(json.getString("challengeAnswer"), Base64.NO_WRAP) : null;
            body = json.has("body") ? Base64.decode(json.getString("body"), Base64.NO_WRAP) : null;
        }
    }

    private static String manifestHost(String url) { return null; }

    private static Prepared prepareConnect(SecretPhrase phrase, TL_wallet.tonConnectSession session,
            String address, byte[] publicKey, String requestJson, String manifestUrl, String embedded,
            TL_wallet.tonConnectChallenge challenge, int now) throws JSONException {
        JSONObject request = new JSONObject(requestJson);
        if (!manifestUrl.equals(request.getString("manifestUrl"))) throw new IllegalArgumentException("Manifest URL changed");
        String domain = manifestHost(manifestUrl);
        if (session.manifest == null || !domain.equals(manifestHost(session.manifest.url))) {
            throw new IllegalArgumentException("Manifest domain does not match the connection request");
        }
        return prepareConnect(phrase, session, address, publicKey, request.getJSONArray("items"), domain,
                embedded, challenge, now);
    }

    private static Prepared prepareConnect(SecretPhrase phrase, TL_wallet.tonConnectSession session,
            String address, byte[] publicKey, JSONArray requested, String domain, String embedded,
            TL_wallet.tonConnectChallenge challenge, int now) throws JSONException {
        if (requested.length() == 0) throw new IllegalArgumentException("Empty connect request");
        JSONObject parameters = new JSONObject().put("account", challenge != null);
        HashSet<String> names = new HashSet<>();
        for (int i = 0; i < requested.length(); i++) {
            JSONObject item = requested.getJSONObject(i);
            if (!names.add(item.getString("name"))) throw new IllegalArgumentException("Duplicate connect item");
            if ("ton_addr".equals(item.getString("name")) && item.has("network") && !"-239".equals(item.getString("network"))) {
                throw new IllegalArgumentException("Requested network does not match the wallet network");
            }
            if ("ton_proof".equals(item.getString("name"))) {
                if (domain.replaceFirst("\\.$", "").equals("telegram.org")) {
                    throw new IllegalArgumentException("The telegram.org proof domain is reserved for wallet import");
                }
                item.getString("payload");
            }
        }
        if (!names.contains("ton_addr")) throw new IllegalArgumentException("Missing ton_addr item");
        if (challenge != null) parameters.put("challenge", Base64.encodeToString(challenge.challenge, Base64.NO_WRAP));
        JSONObject crypto = WalletEngine2.tonConnectCrypto(phrase, session, address, publicKey, parameters);
        if (challenge == null) return new Prepared(crypto);
        if (challenge.event_id < 0) throw new IllegalArgumentException("Invalid connect event ID");
        JSONArray items = new JSONArray();
        TL_wallet.walletOwnershipProof proof = null;
        for (int i = 0; i < requested.length(); i++) {
            JSONObject item = requested.getJSONObject(i);
            String name = item.getString("name");
            if ("ton_addr".equals(name)) {
                items.put(crypto.getJSONObject("account"));
            } else if ("ton_proof".equals(name)) {
                String payload = item.getString("payload");
                JSONObject signed = WalletEngine2.tonConnectCrypto(phrase, session, address, publicKey, new JSONObject()
                        .put("proofDomain", domain).put("proofPayload", payload).put("timestamp", now));
                proof = new TL_wallet.walletOwnershipProof();
                proof.timestamp = now;
                proof.signature = Base64.decode(signed.getString("signature"), Base64.NO_WRAP);
                items.put(new JSONObject().put("name", name).put("proof", new JSONObject()
                        .put("timestamp", now).put("domain", new JSONObject().put("lengthBytes", domain.getBytes(StandardCharsets.UTF_8).length).put("value", domain))
                        .put("payload", payload).put("signature", signed.getString("signature"))));
            } else {
                items.put(new JSONObject().put("name", name).put("error", protocolError(400, "Method is not supported")));
            }
        }
        JSONObject device = new JSONObject().put("platform", "android").put("appName", "telegram")
                .put("appVersion", BuildVars.BUILD_VERSION_STRING).put("maxProtocolVersion", 2)
                .put("features", supportedFeatures());
        JSONObject event = new JSONObject().put("event", "connect").put("id", challenge.event_id)
                .put("payload", new JSONObject().put("items", items).put("device", device));
        if (embedded != null) event.put("response", new JSONObject().put("error", protocolError(400, "Embedded request is not supported")));
        JSONObject encrypted = WalletEngine2.tonConnectCrypto(phrase, session, address, publicKey, new JSONObject().put("encrypt", event));
        encrypted.put("challengeAnswer", crypto.getString("challengeAnswer"));
        Prepared prepared = new Prepared(encrypted);
        prepared.proof = proof;
        return prepared;
    }

    static JSONArray supportedFeatures() throws JSONException {
        return new JSONArray()
                .put(new JSONObject().put("name", "SendTransaction").put("maxMessages", 255))
                .put(new JSONObject().put("name", "SignMessage").put("maxMessages", 255))
                .put(new JSONObject().put("name", "SignData").put("types", new JSONArray().put("text").put("binary").put("cell")));
    }

    private static JSONObject protocolError(int code, String message) throws JSONException {
        return new JSONObject().put("code", code).put("message", message);
    }

    private static Prepared prepareDisconnect(SecretPhrase phrase, TL_wallet.tonConnectSession session,
            String address, byte[] publicKey, long eventId) throws JSONException {
        if (eventId < 0 || session.client_id == null) throw new IllegalArgumentException("Invalid disconnect session or event ID");
        JSONObject event = new JSONObject().put("event", "disconnect").put("id", eventId).put("payload", new JSONObject());
        return new Prepared(WalletEngine2.tonConnectCrypto(phrase, session, address, publicKey, new JSONObject().put("encrypt", event)));
    }

    private static JSONObject decodeRequest(SecretPhrase phrase, TL_wallet.tonConnectSession session,
            String address, byte[] publicKey, byte[] body, int now) throws JSONException {
        if (session.client_id == null) throw new IllegalArgumentException("Missing registered session key");
        JSONObject parameters = new JSONObject().put("decrypt", Base64.encodeToString(body, Base64.NO_WRAP));
        JSONObject crypto = WalletEngine2.tonConnectCrypto(phrase, session, address, publicKey, parameters);
        return parseRequest(crypto.getString("plaintext"), session, address, now);
    }

    static JSONObject parseRequest(String plaintext, TL_wallet.tonConnectSession session, String address, int now) throws JSONException {
        JSONObject decoded = new JSONObject(plaintext);
        Object id = decoded.get("id");
        if (!(id instanceof String) || !((String) id).matches("[\\x20-\\x7e]{1,100}")) {
            throw new IllegalArgumentException("Request ID must contain 1–100 printable ASCII characters");
        }
        try {
            String method = decoded.getString("method");
            JSONArray params = decoded.getJSONArray("params");
            if ("disconnect".equals(method)) {
                if (params.length() != 0) throw new IllegalArgumentException("Disconnect takes no parameters");
            } else if ("sendTransaction".equals(method) || "signMessage".equals(method)) {
                if (params.length() != 1 || !(params.get(0) instanceof String)) throw new IllegalArgumentException("Expected one JSON transaction parameter");
                JSONObject transaction = new JSONObject(params.getString(0));
                validateTransaction(transaction, address, now);
                decoded.put("transaction", transaction);
            } else if ("signData".equals(method)) {
                if (params.length() != 1 || !(params.get(0) instanceof String)) throw new IllegalArgumentException("Expected one JSON data parameter");
                JSONObject payload = new JSONObject(params.getString(0));
                validateSignData(payload, address);
                decoded.put("data", payload);
            } else {
                decoded.put("errorCode", 400).put("errorMessage", "Method is not supported");
            }
        } catch (Exception e) {
            decoded.put("errorCode", 1).put("errorMessage", e.getMessage());
        }
        if (session.closed || session.closing || session.pending || session.manifest == null) decoded.put("errorCode", 100).put("errorMessage", "Unknown app");
        return decoded;
    }

    static void validateTransaction(JSONObject transaction, String address, int now) throws JSONException {
        validateSigningAccount(transaction, address);
        if (transaction.has("valid_until")) {
            Object expiration = transaction.get("valid_until");
            if (!(expiration instanceof Number) || ((Number) expiration).doubleValue() != ((Number) expiration).longValue()
                    || ((Number) expiration).longValue() <= now || ((Number) expiration).longValue() > 0xffffffffL) {
                throw new IllegalArgumentException("Invalid or expired transaction");
            }
        }
        if (transaction.has("items")) throw new IllegalArgumentException("Structured transactions are not supported");
        new Transaction(transaction);
    }

    private static String requiredString(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof String)) throw new IllegalArgumentException(key + " must be a string");
        return (String) value;
    }

    private static void validateSigningAccount(JSONObject payload, String address) throws JSONException {
        if (payload.has("network") && !"-239".equals(requiredString(payload, "network"))) throw new IllegalArgumentException("Wrong network");
        if (payload.has("from") && !WalletEngine2.sameTonConnectAddress(requiredString(payload, "from"), address)) throw new IllegalArgumentException("Wrong signer");
    }

    static void validateSignData(JSONObject payload, String address) throws JSONException {
        validateSigningAccount(payload, address);
        switch (requiredString(payload, "type")) {
            case "text":
                requiredString(payload, "text");
                break;
            case "binary":
                String bytes = requiredString(payload, "bytes");
                if (!bytes.matches("[A-Za-z0-9+/]*={0,2}") || !Base64.encodeToString(Base64.decode(bytes, Base64.NO_WRAP), Base64.NO_WRAP)
                        .replace("=", "").equals(bytes.replace("=", ""))) throw new IllegalArgumentException("Invalid base64 data");
                break;
            case "cell":
                requiredString(payload, "schema");
                if (!WalletEngine2.isValidCellBoc(requiredString(payload, "cell"))) throw new IllegalArgumentException("Invalid data cell");
                break;
            default:
                throw new IllegalArgumentException("Unknown signing data type");
        }
    }

    public static final class Pending {
        public  TL_wallet.tonConnectSession session;
        public  int messageId, expires;
        public  String appRequestId, method;
        public  Transaction transaction;
        private  byte[] body, publicKey;
        private  String address, traceId, errorMessage, data;
        private  int errorCode;
        private boolean busy, processed, claimed, previewReady, invalidated;
        private Runnable onProcessed;

        private Pending(TL_wallet.tonConnectPending pending, TL_wallet.tonConnectRequest request,
                JSONObject decoded, String address, byte[] publicKey) throws JSONException {
            session = pending.session;
            messageId = request.msg_id;
            expires = request.expires;
            body = request.body.clone();
            traceId = request.trace_id;
            appRequestId = decoded.getString("id");
            method = decoded.optString("method");
            errorCode = decoded.optInt("errorCode", -1);
            errorMessage = decoded.optString("errorMessage", null);
            transaction = errorCode < 0 && decoded.has("transaction") ? new Transaction(decoded.getJSONObject("transaction")) : null;
            data = errorCode < 0 && decoded.has("data") ? decoded.getJSONObject("data").toString() : null;
            this.address = address;
            this.publicKey = publicKey.clone();
        }
        public boolean isProcessed() { return false; }
        public boolean isBusy() { return false; }
        public void setOnProcessed(Runnable callback) {}
    }

    private  ConnectionsManager connections;
    // Only the currently displayed sheet. Pending requests and claims belong to the server.
    private Pending activeRequest;
    private boolean loadingRequest;

    private String key(long session, long message) { return null; }
    private boolean expired(Pending request) { return false; }
    private boolean sameWallet(Pending request) { return false; }

    public void load(long sessionId, int messageId, Utilities.Callback2<Pending, String> callback) {}

    public void release(Pending request) {}

    public void markProcessed(long sessionId, int messageId) {}

    private void updateOpenRequests(TL_wallet.tonConnectSession session) {}

    public void preview(Pending request, Utilities.Callback2<TL_wallet.walletTransaction, String> callback) {}

    public void decide(Pending request, boolean declined, Utilities.Callback<String> callback) {}

    private void signData(Pending request, SecretPhrase phrase, Utilities.Callback<String> callback) {}

    private void signMessage(Pending request, SecretPhrase phrase, Utilities.Callback<String> callback) {}

    private void sendTransaction(Pending request, SecretPhrase phrase, Utilities.Callback<String> callback) {}

    private void broadcast(Pending request, SecretPhrase phrase, TL_wallet.sendTransfer transfer, Utilities.Callback<String> callback) {}

    private void respond(Pending request, SecretPhrase phrase, Object result, int code, String message, Utilities.Callback<String> callback) {}

    private void retryResponse(long sessionId, int messageId, String saved, Utilities.Callback<String> callback) {}

    private void submitResponse(long sessionId, int messageId, JSONObject reply, Utilities.Callback<String> callback) {}

    private void completeResponse(long sessionId, int messageId, Utilities.Callback<String> callback) {}

    public static final class Transaction {
        public static final class Message {
            public  String address, payload, stateInit, comment;
            public  long amount;
            public  boolean bounce;
            private Message(JSONObject json) throws JSONException {
                address = json.getString("address");
                if (address.contains(":") || !WalletEngine2.isValidAddress(address)) throw new IllegalArgumentException("Expected a friendly destination address");
                bounce = (Base64.decode(address.replace('-', '+').replace('_', '/'), Base64.NO_WRAP)[0] & 0x7f) == 0x11;
                Object amountValue = json.get("amount");
                if (!(amountValue instanceof String) || !((String) amountValue).matches("[0-9]+")) throw new IllegalArgumentException("Invalid transfer amount");
                amount = Long.parseLong((String) amountValue);
                if (json.has("extra_currency") && json.getJSONObject("extra_currency").length() != 0) throw new IllegalArgumentException("Extra currencies are not supported");
                if (amount < 0) throw new IllegalArgumentException("Transfer amount must not be negative");
                payload = json.has("payload") ? json.getString("payload") : null;
                stateInit = json.has("stateInit") ? json.getString("stateInit") : null;
                if (payload != null && !WalletEngine2.isValidCellBoc(payload) || stateInit != null && !WalletEngine2.isValidCellBoc(stateInit)) {
                    throw new IllegalArgumentException("Invalid transaction cell");
                }
                comment = WalletEngine2.textCommentFromBody(payload);
            }
        }
        public  long validUntil;
        public  List<Message> messages;
        public  long total;

        Transaction(JSONObject json) throws JSONException {
            validUntil = json.optLong("valid_until", 0);
            JSONArray array = json.getJSONArray("messages");
            if (array.length() == 0 || array.length() > 255 || validUntil < 0) throw new JSONException("Invalid transaction");
            ArrayList<Message> values = new ArrayList<>();
            long sum = 0;
            for (int i = 0; i < array.length(); i++) {
                Message message = new Message(array.getJSONObject(i));
                sum = Math.addExact(sum, message.amount);
                values.add(message);
            }
            total = sum;
            messages = Collections.unmodifiableList(values);
        }


        String[] fields() { return null; }
    }

    static String exception(String operation, Throwable error) { return null; }

    static String rpc(String operation, TLRPC.TL_error error) { return null; }

    static void log(String operation, String message) {}



    public static BottomSheet showConnectSheet(
        Context context,
        int currentAccount,
        ConnectRequest connection,
        Theme.ResourcesProvider resourcesProvider,
        Runnable onComplete
    ) { return null; }

    public static BottomSheet showOauthConnectSheet(Context context, int currentAccount,
            TLRPC.TL_urlAuthResultRequest auth, Theme.ResourcesProvider resourcesProvider,
            Utilities.Callback<TL_wallet.inputTonConnectOauthSession> onApproved, Runnable onCancel) { return null; }

    private static BottomSheet showConnectSheet(Context context, int currentAccount, ConnectRequest connection,
            TLRPC.TL_urlAuthResultRequest auth, Theme.ResourcesProvider resourcesProvider,
            Utilities.Callback<TL_wallet.inputTonConnectOauthSession> onApproved, Runnable onComplete) { return null; }

    public static void openTransactionRequest(Context context, int currentAccount, long sessionId, int messageId,
            Theme.ResourcesProvider resourcesProvider) {}

    public static void openTransactionRequest(Context context, int currentAccount, long sessionId, int messageId,
            Theme.ResourcesProvider resourcesProvider, Runnable onDismiss) {}

    private static BottomSheet showSignDataSheet(Context context, int currentAccount, Pending request,
            Theme.ResourcesProvider resourcesProvider, Runnable onDismiss) { return null; }

    public static BottomSheet showTransactionSheet(Context context, int currentAccount,
            Pending request, Theme.ResourcesProvider resourcesProvider) { return null; }

    private static BottomSheet showTransactionSheet(Context context, int currentAccount,
            Pending request, Theme.ResourcesProvider resourcesProvider, Runnable onDismiss) { return null; }

    static LinearLayout transactionBlock(Context context, String title, Theme.ResourcesProvider resourcesProvider) { return null; }

    static TextView domainView(Context context, String domain, Theme.ResourcesProvider resourcesProvider) { return null; }

    static TextView requestText(Context context, CharSequence text, int size, Theme.ResourcesProvider provider) { return null; }

    static LinearLayout block(Context context, IconBackgroundColors color, int iconRes, CharSequence title, CharSequence subtitle, CharSequence price, CharSequence comment, Theme.ResourcesProvider resourcesProvider) { return null; }

    static CharSequence actionPrice(long nanotons) { return null; }

    static String shortAddress(String address) { return null; }

    private static String formatCardAddress(String address) { return null; }

    static CharSequence formatCardDebit(long nanotons) { return null; }


}
