package org.telegram.ui.Wallet;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.hardware.fingerprint.FingerprintManager;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.LaunchActivity;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Owns platform callbacks directly; never replaces AndroidX Biometric's activity-wide callback. */
public final class GramWalletStorageAuth {
    // Reserved wallet result range. Distinct codes prevent a late result from a timed-out
    // credential screen from completing a subsequent request on the same activity.
    private static final int CREDENTIAL_FIRST = 0x5740, CREDENTIAL_LAST = 0x577f;
    private static int nextCredentialCode = CREDENTIAL_FIRST;
    private static Request active; // Main thread only.
    interface Current { boolean get(); }

    /** Called on the storage worker, never the main thread. All UI state lives on the main thread. */
    static String authenticate(String walletId, boolean credentialOnly, Current isCurrent) throws InterruptedException {
        Request request = new Request();
        request.walletId = walletId;
        AndroidUtilities.runOnUIThread(() -> {
            if (request.expired) return;
            try {
                if (!isCurrent.get()) { request.finish("STORAGE_CANCELED"); return; }
                active = request;
                LaunchActivity activity = LaunchActivity.instance;
                if (Build.VERSION.SDK_INT < 23 || activity == null || activity.isFinishing()
                        || activity.isDestroyed() || activity.getSupportFragmentManager().isStateSaved()) {
                    request.finish("AUTH_UNAVAILABLE");
                    return;
                }
                request.activity = activity;
                request.start(credentialOnly);
            } catch (Exception e) {
                FileLog.e(e);
                request.finish("AUTH_UNAVAILABLE");
            }
        });
        try {
            if (!request.latch.await(90, TimeUnit.SECONDS)) return "AUTH_TIMEOUT";
            return request.error;
        } finally {
            request.expired = true;
            AndroidUtilities.runOnUIThread(() -> {
                request.finish("AUTH_CANCELED");
                request.stopBiometrics();
                if (active == request) active = null;
            });
        }
    }

    static void cancel(String walletId) {}

    /** Called by LaunchActivity before dispatching activity results to its screens. */
    public static boolean onActivityResult(Activity activity, int requestCode, int resultCode) { return false; }

    public static void onActivityStopped(Activity activity) {}

    public static void onActivityDestroyed(Activity activity) {}

    private static final class Request {
        final CountDownLatch latch = new CountDownLatch(1);
        volatile boolean expired;
        String error;
        String walletId;
        LaunchActivity activity;
        boolean credentialStarted;
        int credentialCode;
        CancellationSignal cancellation;
        AlertDialog fingerprintDialog;

        void finish(String error) {}

        void start(boolean credentialOnly) {}

        @androidx.annotation.RequiresApi(30)
        private void modernBiometrics() {}

        // On M-Q, own the FingerprintManager callback rather than sharing AndroidX 1.1.0's
        // activity ViewModel with BotBiometry. No Cipher crosses the framework/OEM boundary.
        @SuppressWarnings("deprecation")
        private void fingerprints() {}

        private boolean waiting() { return false; }

        @SuppressWarnings("deprecation")
        private void credentials() {}

        private void stopBiometrics() {}

    }
}
