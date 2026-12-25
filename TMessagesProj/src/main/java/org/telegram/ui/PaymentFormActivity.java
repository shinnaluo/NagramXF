/*
 * This is the source code of Telegram for Android v. 5.x.x.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license along with this
 * program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.telegram.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Lite build stub: the checkout UI (card form, Google Pay, saved credentials, SMS fee) was removed together
 * with the play-services-wallet dependency. All callers keep their own flow: this fragment shows a short notice
 * and immediately reports InvoiceStatus.CANCELLED so nobody stays blocked on a spinner.
 */
public class PaymentFormActivity extends BaseFragment {

    public enum InvoiceStatus {
        PAID,
        CANCELLED,
        PENDING,
        FAILED
    }

    public interface PaymentFormCallback {
        void onInvoiceStatusChanged(InvoiceStatus status);
    }

    private PaymentFormCallback paymentFormCallback;

    public PaymentFormActivity(TLRPC.PaymentReceipt receipt) {
    }

    public PaymentFormActivity(TLRPC.PaymentForm form, String invoiceSlug, BaseFragment parentFragment) {
    }

    public PaymentFormActivity(TLRPC.PaymentForm form, TLRPC.InputInvoice premiumGiftCode, BaseFragment parentFragment) {
    }

    public PaymentFormActivity(TLRPC.PaymentForm form, TLRPC.InputInvoice premiumGiftCode, boolean isSmsFee, BaseFragment parentFragment) {
    }

    public PaymentFormActivity(TLRPC.PaymentForm form, MessageObject message, BaseFragment parentFragment) {
    }

    public PaymentFormActivity(TLRPC.PaymentForm form, MessageObject message, String invoiceSlug, BaseFragment parentFragment) {
    }

    public PaymentFormActivity setCustomResultReceiver(Utilities.Callback<TLRPC.TL_payments_paymentResult> receiver) {
        return this;
    }

    public PaymentFormActivity setCustomAnyResultReceiver(Utilities.Callback<TLRPC.payments_PaymentResult> receiver) {
        return this;
    }

    public void setCustomErrorReceiver(Utilities.CallbackReturn<TLRPC.TL_error, Boolean> receiver) {
    }

    public void setPaymentFormCallback(PaymentFormCallback callback) {
        paymentFormCallback = callback;
    }

    public void setResourcesProvider(Theme.ResourcesProvider provider) {
        resourceProvider = provider;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(LocaleController.getString(R.string.PaymentCheckout));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout content = new FrameLayout(context);
        content.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite, resourceProvider));
        fragmentView = content;

        TextView textView = new TextView(context);
        textView.setText(LocaleController.getString(R.string.LitePaymentsRemoved));
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText6, resourceProvider));
        textView.setGravity(Gravity.CENTER);
        content.addView(textView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER, 24, 0, 24, 0));

        if (paymentFormCallback != null) {
            paymentFormCallback.onInvoiceStatusChanged(InvoiceStatus.CANCELLED);
        }
        return fragmentView;
    }
}
