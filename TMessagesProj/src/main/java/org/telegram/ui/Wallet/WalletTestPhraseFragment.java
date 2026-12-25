package org.telegram.ui.Wallet;

import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.getAccountInProduction;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.SizeNotifierFrameLayout;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class WalletTestPhraseFragment extends BaseFragment {

    private  String[] words;
    private final int[] indices = new int[3];
    private  Runnable onTested;
    private final ArrayList<WalletWordCell> cells = new ArrayList<>();
    private ScrollView scrollView;
    private ImageView closeButton;
    private ButtonWithCounterView continueButton;
    private int keyboardInset;
    private int lastLeftInset;
    private int lastTopInset;
    private int lastRightInset;
    private int lastBottomInset;
    private boolean tested;

    public WalletTestPhraseFragment(java.util.List<String> secretPhrase, Runnable onTested) {}

    @Override
    public View createView(Context context) { return null; }

    private void updateContinueButton() {}

    private void onContinuePressed() {}

    @Override
    public boolean isSupportEdgeToEdge() { return false; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}
}
