package org.telegram.ui.Wallet;

import android.os.SystemClock;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.neovisionaries.ws.client.OpeningHandshakeException;
import com.neovisionaries.ws.client.WebSocket;
import com.neovisionaries.ws.client.WebSocketAdapter;
import com.neovisionaries.ws.client.WebSocketException;
import com.neovisionaries.ws.client.WebSocketFactory;
import com.neovisionaries.ws.client.WebSocketFrame;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.tl.TL_toncenter;

import java.util.List;
import java.util.Map;

/** Main wallet and optional additional transactions. Lifecycle and callbacks run on the UI thread. */
public class GramWalletStreaming {

    private static final long PING_INTERVAL_MS = 15_000;
    private static final long TIMEOUT_MS = 30_000;

    public  int currentAccount;
    public  String address;
    private  IGramWalletStreamingSubscriber subscriber;

    private boolean running;
    private boolean subscribed;
    private String subscriptionId;
    private int subscriptionVersion;
    private int generation;
    private int requestId = -1;
    private int reconnectAttempt;
    private WebSocket socket;
    private long lastPong;
    private void sendSubscription() {}

    public interface IGramWalletStreamingSubscriber {
        void onEvent(JSONObject event);
    }

    private final Runnable reconnect = this::requestUrl;
    private final Runnable expire = () -> {
        if (!running) return;
        log("URL expired; renewing connection");
        disconnect();
        requestUrl();
    };
    private final Runnable timeout = () -> retry("connection or subscription timed out");
    private final Runnable heartbeat = new Runnable() {
        @Override
        public void run() {}
    };

    public GramWalletStreaming(int currentAccount, String address, IGramWalletStreamingSubscriber subscriber) {}

    /** True while started, including while connecting or waiting to retry. */
    public boolean isRunning() { return false; }

    public void start() {}

    public void stop() {}

    private ConnectionsManager connections() { return null; }

    private void requestUrl() {}

    private void connect(String url, int attempt) {}

    private boolean isCurrent(WebSocket ws, int attempt) { return false; }

    private static String errorDescription(WebSocketException exception) { return null; }

    private void failed(WebSocket ws, int attempt, String reason) {}

    private void handleMessage(JSONObject event) {}

    private void deliverTransactions(JSONObject event, String target) {}

    private void retry(String reason) {}

    private void disconnect() {}

    private void sendText(String text) {}

    private void log(String message) {}
}
