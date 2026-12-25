package org.telegram.ui.Wallet;

import android.graphics.PorterDuff;
import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;

public class WalletWordCell extends FrameLayout {

    private  EditText editText;
    private  TextView numberView;
    private  FrameLayout actionView;
    private  TextView pasteButton;
    private  ImageView overflowButton;
    private  int index;
    private  Theme.ResourcesProvider resourcesProvider;
    private Runnable onTextChangedListener;
    private Runnable onPasteListener;
    private Runnable onErrorClearListener;
    private Runnable onNextListener;

    private PopupWindow tooltip;

    private boolean error;

    public WalletWordCell(Context context, int index, boolean showPaste, Theme.ResourcesProvider resourcesProvider) {super(context); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

    private void updateNumberColor() {}

    private void updateActionView() {}

    private boolean hasClipboard() { return false; }

    private boolean isWordValid() { return false; }

    private void validate() {}

    private void onNextPressed() {}

    private String firstMatch(String prefix) { return null; }

    private void goNext() {}

    public void setError(boolean hasError) {}

    private void clearError() {}

    private void showTooltipIfNeeded() {}

    private LinearLayout tooltipRow;
    private ImageView tooltipArrow;
    private final Rect tooltipVisibleFrame = new Rect();
    private final Rect tooltipVisibleCell = new Rect();
    private final int[] tooltipScreenLocation = new int[2];
    private final int[] tooltipWindowLocation = new int[2];
    private final ViewTreeObserver.OnGlobalLayoutListener tooltipLayoutListener = this::updateTooltipPosition;
    private final ViewTreeObserver.OnScrollChangedListener tooltipScrollListener = this::updateTooltipPosition;
    private int tooltipX, tooltipY, tooltipWidth, tooltipHeight;
    private TextView[] tooltipItems = new TextView[3];

    private void updateTooltip(String prefix) {}

    private void updateTooltipPosition() {}

    private void positionTooltip() {}

    private void hideTooltip() {}

    private void pasteFromClipboard() {}

    public String getWord() { return null; }

    public void setText(String text) {}

    public boolean hasError() { return false; }

    public void setOnErrorClearListener(Runnable listener) {}

    public boolean isEmpty() { return false; }

    public void setOnTextChangedListener(Runnable listener) {}

    public void setOnPasteListener(Runnable listener) {}

    public void setOnNextListener(Runnable listener) {}

    public void requestFieldFocus() {}

    @Override
    protected void onDetachedFromWindow() {}
}
