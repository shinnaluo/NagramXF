package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

/**
 * A shortened wallet address in the transactions list as three grey chips of monospace text (designs
 * "Money · Transactions", "OfferTransactions · Wallet"): the head, the middle with its inner characters faded out,
 * and the tail. The span covers the whole shortened text ("UQDy…Jb7d"), so copying and accessibility still read it.
 */
public class WalletAddressChipsSpan extends ReplacementSpan {

    private static final int MIDDLE_CHARS = 2;
    private static Typeface typeface;

    private  String head, middleLeft, middleRight, tail;
    private  Theme.ResourcesProvider resourcesProvider;
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private LinearGradient fade;
    private float fadeX;
    private int fadeColor;

    private WalletAddressChipsSpan(String head, String middleLeft, String middleRight, String tail, Theme.ResourcesProvider resourcesProvider) {}

    /**
     * The chips for {@code formatted}, the address as {@link TransactionCell.SmartWalletAddressFormatter} shortened it;
     * the plain text when it is not a head…tail shortening of {@code address}.
     */
    public static CharSequence of(String address, String formatted, Theme.ResourcesProvider resourcesProvider) { return null; }

    public static boolean isChips(CharSequence text) { return false; }

    private static Typeface getTypeface() { return null; }

    private static float chipHeight() { return 0; }

    private static float padding() { return 0; }

    private static float gap() { return 0; }

    private float middleGap() { return 0; }

    private float middleWidth() { return 0; }

    private void prepare(Paint paint) {}

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) { return 0; }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {}
}
