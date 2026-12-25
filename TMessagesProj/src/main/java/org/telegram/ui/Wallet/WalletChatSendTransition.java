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
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ChatAttachAlert;
import org.telegram.ui.Components.Premium.GLIcon.WalletDiamondTextureView;
import org.telegram.ui.Cells.ChatActionCell;
import org.telegram.ui.ChatActivity;

public final class WalletChatSendTransition {
    private  ViewGroup root;
    private  View outgoing;
    private  ChatAttachAlert sheet;
    private  WalletDiamondView source;
    private  ChatActivity chat;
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
    private ChatActionCell landing;
    private  WalletDiamondTextureView coolDiamond;
    private float progress;
    private boolean renderFailed;
    private boolean ready, started, finished;
    private final long created = SystemClock.uptimeMillis();
    private final Runnable awaitLanding = this::awaitLanding;

    WalletChatSendTransition(ViewGroup root, View outgoing, WalletDiamondView source, ChatActivity chat,
                         TL_wallet.walletTransaction transaction, Runnable completion) {this(root, outgoing, source, chat, transaction, completion, null); }

    public WalletChatSendTransition(ChatAttachAlert sheet, WalletDiamondView source, ChatActivity chat,
                                    TL_wallet.walletTransaction transaction, Runnable completion) {this(sheet.getContainer(), sheet.getSheetContainer(), source, chat, transaction, completion, sheet); }

    private WalletChatSendTransition(ViewGroup root, View outgoing, WalletDiamondView source, ChatActivity chat,
                                     TL_wallet.walletTransaction transaction, Runnable completion, ChatAttachAlert sheet) {}

    public AnimatorSet animator() { return null; }

    private void awaitLanding() {}

    private void drawFrame(float progress) {}

    private void updateSourceBounds() {}

    private RectF targetBounds(View target) { return null; }

    private void position(float x, float y, float width) {}

    private void updateCoolPose() {}

    public void cancel() {}

    private void finish(boolean landed) {}
}
