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

    public void showCollectibles() {
        showNotice(getContext());
    }

    void prepareSendLanding(TL_wallet.walletTransaction transaction) {
        showTransactions();
    }

    TransactionCell findSendLanding(TL_wallet.walletTransaction transaction) {
        return null;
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

    private static boolean isTelegramHost(String host) {
        return host != null && ("t.me".equalsIgnoreCase(host) || "telegram.me".equalsIgnoreCase(host) || "telegram.dog".equalsIgnoreCase(host));
    }

    /** A scanned text as a link; a t.me link without a scheme gets https. */
    static Uri walletQrUri(String text) {
        final Uri uri = Uri.parse(text.trim());
        if (uri.getScheme() == null) {
            final Uri https = Uri.parse("https://" + text.trim());
            if (isTelegramHost(https.getHost())) return https;
        }
        return uri;
    }

    /** The wallet links a QR may hold: ton://, tc://, t.me/sendgrams... and t.me/<username>. */
    static boolean isWalletQrLink(Uri uri) {
        final String scheme = uri.getScheme();
        if ("ton".equalsIgnoreCase(scheme) || "tc".equalsIgnoreCase(scheme)) return true;
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme) || !isTelegramHost(uri.getHost())) return false;
        final List<String> segments = uri.getPathSegments();
        return segments.size() == 1 && ("sendgrams".equalsIgnoreCase(segments.get(0)) || walletQrUsername(uri) != null);
    }

    /** The username of a t.me/<username> link, else null. */
    static String walletQrUsername(Uri uri) {
        if (!isTelegramHost(uri.getHost())) return null;
        final List<String> segments = uri.getPathSegments();
        if (segments.size() != 1) return null;
        final String username = segments.get(0);
        if ("sendgrams".equalsIgnoreCase(username) || !username.matches("[a-zA-Z][a-zA-Z0-9_]{3,31}")) return null;
        return username;
    }

    /** The user behind a username, or null when it is not a user. */
    static void resolveWalletQrUser(int account, String username, Utilities.Callback<TLRPC.User> done) {
        MessagesController.getInstance(account).getUserNameResolver().resolve(username, peerId -> {
            final TLRPC.User user = peerId != null && peerId > 0 && peerId != Long.MAX_VALUE
                    ? MessagesController.getInstance(account).getUser(peerId) : null;
            done.run(user);
        });
    }

    public static class TabsView extends android.widget.FrameLayout implements Theme.Colorable {

        public boolean shadowed = false;

        public TabsView(Context context, CharSequence[] tabTitles, Utilities.Callback<Integer> onTabClick) {
            this(context, tabTitles, onTabClick, null);
        }

        public TabsView(Context context, CharSequence[] tabTitles, Utilities.Callback<Integer> onTabClick, Theme.ResourcesProvider resourcesProvider) {
            super(context);
        }

        @Override
        public void updateColors() {
        }
    }
}
