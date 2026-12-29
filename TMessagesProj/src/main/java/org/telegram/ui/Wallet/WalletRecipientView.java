package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.ui.Wallet.WalletImportFragment.formatAddressTwoLines;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import java.util.Arrays;
import java.util.Random;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.CombinedDrawable;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.LinkSpanDrawable;
import org.telegram.ui.Components.ScaleStateListAnimator;

public class WalletRecipientView extends FrameLayout {
    private  Theme.ResourcesProvider resourcesProvider;
    private  FrameLayout content;
    private final AvatarDrawable addressInfoAvatarDrawable = new AvatarDrawable();
    private  BackupImageView addressInfoImage;
    private android.graphics.drawable.Drawable gramCircleDrawable;
    private  TextView addressInfoName;
    private  AddressView addressInfoAddress;
    private  ImageView addressInfoIcon;
    private TLRPC.User recipientUser;
    private String address;

    public WalletRecipientView(Context context, Theme.ResourcesProvider resourcesProvider,
                               Runnable onOpenRecipient, Runnable onAddressCopied) {super(context); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {}

    public float getContentBottom() { return 0; }

    private int getThemedColor(int key) { return 0; }

    public void setRecipient(TLRPC.User user, String address) {}

    private class AddressView extends View {
        private static final int COLUMN_DELAY = 18;
        private static final int SYMBOL_CHANGE_INTERVAL = 50;
        private static final int LAND_DURATION = 560;
        private static final String MATRIX_SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final char[] symbol = new char[1];
        private final Random random = new Random();
        private final int[] shadeSteps = new int[48];
        private final float[] shades = new float[48];
        private  float characterWidth;
        private  float lineHeight;
        private  float baseline;
        private  float textHeight;
        private  Paint.FontMetrics metrics;
        private String value;
        private float elapsed;
        private boolean pendingReveal;
        private ValueAnimator animator;

        AddressView(Context context) {super(context); }

        void setAddress(String address, boolean restart) {}

        float getAddressWidth() { return 0; }

        private void startReveal() {}

        private int getRevealDuration() { return 0; }

        private void stopAnimator() {}

        @Override
        protected void onAttachedToWindow() {}

        @Override
        protected void onDetachedFromWindow() {}

        @Override
        protected void onVisibilityChanged(View changedView, int visibility) {}

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

        @Override
        protected void onDraw(Canvas canvas) {}

        private float clamp(float value) { return 0; }
    }

}
