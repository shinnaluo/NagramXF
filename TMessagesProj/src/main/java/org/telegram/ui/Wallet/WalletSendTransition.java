package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.RectF;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ChatAttachAlert;

public final class WalletSendTransition {
    private  ChatAttachAlert sheet;
    private  ViewGroup root;
    private  View outgoing;
    private  WalletDiamondView source;
    private  WalletActivity wallet;
    private  TL_wallet.walletTransaction transaction;
    private  Runnable completion;
    private  FrameLayout overlay;
    private  WalletDiamondView diamond;
    private final WalletSendParticles particles = new WalletSendParticles();
    private final PathInterpolator exitCurve = new PathInterpolator(.3f, 0f, .8f, .15f);
    private  float sourceAlpha;
    private final AnimatorSet animation = new AnimatorSet();
    private  RectF from;
    private final RectF to = new RectF();
    private TransactionCell landing;
    private boolean ready, started, finished;
    private final long created = SystemClock.uptimeMillis();
    private final Runnable awaitLanding = this::awaitLanding;

    WalletSendTransition(ViewGroup root, View outgoing, WalletDiamondView source, WalletActivity wallet,
                         TL_wallet.walletTransaction transaction, Runnable completion) {this(root, outgoing, source, wallet, transaction, completion, null); }

    public WalletSendTransition(ChatAttachAlert sheet, WalletDiamondView source, WalletActivity wallet,
                                TL_wallet.walletTransaction transaction, Runnable completion) {this(sheet.getContainer(), sheet.getSheetContainer(), source, wallet, transaction, completion, sheet); }

    private WalletSendTransition(ViewGroup root, View outgoing, WalletDiamondView source, WalletActivity wallet,
                                 TL_wallet.walletTransaction transaction, Runnable completion, ChatAttachAlert sheet) {}

    public AnimatorSet animator() { return null; }

    private void awaitLanding() {}

    private void drawFrame(float progress) {}

    private void updateSourceBounds() {}

    private RectF targetBounds(View target) { return null; }

    private void position(float x, float y, float width) {}

    static void updateSourceBounds(View source, View outgoing, ViewGroup root, RectF result) {}

    static RectF bounds(View view, ViewGroup root) { return null; }

    public void cancel() {}

    private void finish() {}
}
