package org.telegram.ui.Wallet;

import android.app.Activity;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLMethod;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.LaunchActivity;
import org.telegram.ui.PhotoViewer;
import org.telegram.ui.TwoStepVerificationActivity;
import org.telegram.ui.TwoStepVerificationSetupActivity;

public class PasswordRequest {

    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.CallbackReturn<TLRPC.InputCheckPasswordSRP, TLMethod<Result>> makeRequest,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done
    ) {}

    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.CallbackReturn<TLRPC.InputCheckPasswordSRP, TLMethod<Result>> makeRequestReturn,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet,
        boolean progress
    ) {}

    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.Callback2<TLRPC.InputCheckPasswordSRP, Utilities.Callback<TLMethod<Result>>> makeRequestCallback,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet,
        boolean progress
    ) {}

    /** Releases operation-owned secrets after completion or dismissal of password entry. */
    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.CallbackReturn<TLRPC.InputCheckPasswordSRP, TLMethod<Result>> makeRequest,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet, boolean progress, Runnable cleanup
    ) {}

    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.Callback2<TLRPC.InputCheckPasswordSRP, Utilities.Callback<TLMethod<Result>>> makeRequest,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet, boolean progress, Runnable cleanup
    ) {}

    /**
     * {@code cancelled} runs once when the request ends without {@code done}: the password screen was closed or
     * couldn't be shown. Without it such a request just ends, and the caller never hears of it.
     */
    public static <Result extends TLObject> void open(
        int currentAccount,
        Utilities.CallbackReturn<TLRPC.InputCheckPasswordSRP, TLMethod<Result>> makeRequest,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet, boolean progress, Runnable cleanup, Runnable cancelled
    ) {}

    private static final class RequestScope {
         Runnable cleanup;
         Runnable cancelled;
        boolean finished;
        boolean delivering;
        RequestScope(Runnable cleanup) {this(cleanup, null); }
        RequestScope(Runnable cleanup, Runnable cancelled) {}
        void close() {}
        TwoStepVerificationActivity passwordFragment() { return null; }
    }

    private static <Result extends TLObject> void init(
        int currentAccount,
        Utilities.CallbackReturn<TLRPC.InputCheckPasswordSRP, TLMethod<Result>> makeRequestReturn,
        Utilities.Callback2<TLRPC.InputCheckPasswordSRP, Utilities.Callback<TLMethod<Result>>> makeRequestCallback,
        TLRPC.InputCheckPasswordSRP password,
        TwoStepVerificationActivity passwordFragment,
        Utilities.Callback3<Result, TLRPC.TL_error, TLRPC.InputCheckPasswordSRP> done,
        boolean sheet,
        boolean progress,
        RequestScope scope
    ) {}

}
