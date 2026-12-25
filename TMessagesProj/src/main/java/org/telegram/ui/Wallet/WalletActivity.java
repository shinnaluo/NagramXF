/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license along with this
 * program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.telegram.ui.Wallet;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TL_wallet;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Lite build stub: the Gram wallet (Tron/TON key storage, on-chain transfers, transaction history and the
 * 3D card UI) was removed. The class stays so that wallet service messages, gift sheets and deep links can
 * keep compiling; every entry point shows a short notice instead of the removed screens.
 */
public class WalletActivity extends UniversalFragment {

    public WalletActivity() {
        super();
    }

    private static BottomSheet.Builder noticeBuilder(Context context) {
        final BottomSheet.Builder builder = new BottomSheet.Builder(context);
        builder.setTitle(LocaleController.getString(R.string.LiteWalletRemoved));
        builder.setItems(new CharSequence[]{LocaleController.getString(R.string.OK)}, (dialog, which) -> dialog.dismiss());
        return builder;
    }

    private static void showNotice(Context context) {
        if (context == null) {
            return;
        }
        noticeBuilder(context).show();
    }

    public static void openWalletQRAlert(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider) {
        showNotice(context);
    }

    public static void openWalletQRAlert(Context context, int currentAccount, String address, boolean own, Runnable onSendMoney, Theme.ResourcesProvider resourcesProvider) {
        showNotice(context);
    }

    public static BottomSheet openWalletFirstGramsAlert(Context context, int currentAccount, Theme.ResourcesProvider resourceProvider) {
        if (context == null) {
            return null;
        }
        return noticeBuilder(context).create();
    }

    public static void openTransactionSheet(
            Context context,
            int currentAccount,
            TL_wallet.walletTransaction initialTransaction,
            Utilities.Callback3<String, Boolean, Utilities.Callback<String>> onSend,
            Utilities.Callback2<String, Boolean> onDismiss,
            Theme.ResourcesProvider resourceProvider
    ) {
        openTransactionSheet(context, currentAccount, initialTransaction, onSend, onDismiss, null, null, resourceProvider);
    }

    public static void openTransactionSheet(
            Context context,
            int currentAccount,
            TL_wallet.walletTransaction initialTransaction,
            Utilities.Callback3<String, Boolean, Utilities.Callback<String>> onSend,
            Utilities.Callback2<String, Boolean> onDismiss,
            byte[] commentRecipientPublicKey,
            Runnable openWallet,
            Theme.ResourcesProvider resourceProvider
    ) {
        showNotice(context);
        if (onDismiss != null) {
            onDismiss.run(null, false);
        }
    }

    public static CharSequence formatTransactionFee(int currentAccount, long nanotons, Theme.ResourcesProvider resourceProvider) {
        return String.format(Locale.US, "%.2f GRAM", nanotons / 1_000_000_000.0);
    }

    public void showTransactions() {
        showNotice(getContext());
    }

    void openWalletCollectible(TL_wallet.nftItem nft) {
        showNotice(getContext());
    }

    @Override
    protected CharSequence getTitle() {
        return LocaleController.getString(R.string.WalletTitle);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.LiteWalletRemoved)));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
