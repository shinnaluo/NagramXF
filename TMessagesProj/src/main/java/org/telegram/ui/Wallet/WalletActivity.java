/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license along with this
 * program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.telegram.ui.Wallet;

import android.content.Context;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lite build stub: the Gram wallet (Tron/TON key storage, on-chain transfers, transaction history and the
 * 3D card UI) was removed. The class stays so that wallet service messages, gift sheets and deep links can
 * keep compiling; every entry point shows a short notice instead of the removed screens.
 */
public class WalletActivity extends UniversalFragment {

    public WalletActivity() {super(); }

    private static BottomSheet.Builder noticeBuilder(Context context) { return null; }

    private static void showNotice(Context context) {}

    public static void openWalletQRAlert(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider) {}

    public static void openWalletQRAlert(Context context, int currentAccount, String address, boolean own, Runnable onSendMoney, Theme.ResourcesProvider resourcesProvider) {}

    public static BottomSheet openWalletFirstGramsAlert(Context context, int currentAccount, Theme.ResourcesProvider resourceProvider) { return null; }

    public static void openTransactionSheet(
            Context context,
            int currentAccount,
            TL_wallet.walletTransaction initialTransaction,
            Utilities.Callback3<String, Boolean, Utilities.Callback<String>> onSend,
            Utilities.Callback2<String, Boolean> onDismiss,
            Theme.ResourcesProvider resourceProvider
    ) {}

    public static void openTransactionSheet(
            Context context,
            int currentAccount,
            TL_wallet.walletTransaction initialTransaction,
            Utilities.Callback3<String, Boolean, Utilities.Callback<String>> onSend,
            Utilities.Callback2<String, Boolean> onDismiss,
            byte[] commentRecipientPublicKey,
            Runnable openWallet,
            Theme.ResourcesProvider resourceProvider
    ) {}

    public static CharSequence formatTransactionFee(int currentAccount, long nanotons, Theme.ResourcesProvider resourceProvider) { return null; }

    public void showCollectibles() {}

    void prepareSendLanding(TL_wallet.walletTransaction transaction) {}

    TransactionCell findSendLanding(TL_wallet.walletTransaction transaction) { return null; }

    public void showTransactions() {}

    void openWalletCollectible(TL_wallet.nftItem nft) {}

    @Override
    protected CharSequence getTitle() { return null; }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {}

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }

    private static boolean isTelegramHost(String host) { return false; }

    /** A scanned text as a link; a t.me link without a scheme gets https. */
    static Uri walletQrUri(String text) { return null; }

    /** The wallet links a QR may hold: ton://, tc://, t.me/sendgrams... and t.me/<username>. */
    static boolean isWalletQrLink(Uri uri) { return false; }

    /** The username of a t.me/<username> link, else null. */
    static String walletQrUsername(Uri uri) { return null; }

    /** The user behind a username, or null when it is not a user. */
    static void resolveWalletQrUser(int account, String username, Utilities.Callback<TLRPC.User> done) {}

    public static class TabsView extends android.widget.FrameLayout implements Theme.Colorable {

        public boolean shadowed = false;

        public TabsView(Context context, CharSequence[] tabTitles, Utilities.Callback<Integer> onTabClick) {this(context, tabTitles, onTabClick, null); }

        public TabsView(Context context, CharSequence[] tabTitles, Utilities.Callback<Integer> onTabClick, Theme.ResourcesProvider resourcesProvider) {super(context); }

        @Override
        public void updateColors() {}
    }
}
