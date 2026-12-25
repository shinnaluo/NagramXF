package org.telegram.ui.Wallet;

import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.LocaleController;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.getAccountInProduction;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Stories.recorder.ButtonWithCounterView;

import java.util.ArrayList;
import java.util.Arrays;

public class WalletSecretPhraseFragment extends BaseFragment {

    private final ArrayList<String> words = new ArrayList<>();
    private ScrollView scrollView;
    private ImageView closeButton;
    private LinearLayout columns;
    private ButtonWithCounterView continueButton;
    private Runnable onTested;
    private boolean current;

    public WalletSecretPhraseFragment onTested(Runnable onTested) { return null; }

    public WalletSecretPhraseFragment setPhrase(SecretPhrase secretPhrase) { return null; }

    public WalletSecretPhraseFragment setCurrent() { return null; }

    @Override
    public View createView(Context context) { return null; }

    private void updateWords() {}

    protected void onContinuePressed() {}

    @Override
    public boolean isSupportEdgeToEdge() { return false; }

    @Override
    public void onInsets(int left, int top, int right, int bottom) {}
}
