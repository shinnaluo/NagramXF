package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.Components.LayoutHelper;

/** One text layout and icon slot throughout sending and settling; no end-frame view swap. */
class WalletTransactionAmountView extends FrameLayout {
     TextView amount;
    private  ImageView flatDiamond;
    private WalletDiamondView diamond;
    private float progress;
    private float press;
    private boolean flying;

    WalletTransactionAmountView(Context context) {super(context); }

    void setAmount(CharSequence text, Drawable icon) {}

    void setColor(int color) {}

    void setPendingProgress(float value) {}

    void setLandingPress(float value) {}

    private float textScale() { return 0; }
    // Reserve the visible gem width; its transparent 40 dp canvas may overflow.
    private float slotWidth() { return 0; }
    private float gap() { return 0; }

    private void applyMotion() {}

    WalletDiamondView getDiamond() { return null; }

    void setFlying(boolean value) {}

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {}

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {}
}
