package org.telegram.ui.Wallet;

import org.telegram.messenger.R;

import android.content.Context;
import android.content.SharedPreferences;
import android.icu.util.ULocale;
import android.os.Build;
import android.text.TextUtils;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.utils.BillingUtilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.tl.TL_wallet;

import java.util.ArrayList;
import java.util.Currency;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public class CurrenciesController {

    public  int currentAccount;
    private  GramWallet wallet;
    private boolean loadingCurrencyRates;
    private TL_wallet.currencyRates currencyRates;
    private String currencyRatesLanguage = "en";
    private String currencySetting;

    public CurrenciesController(GramWallet wallet) {}

    private void loadPrefs() {}

    private void savePrefs() {}

    @Nullable
    public TL_wallet.currencyRate getSelectedCurrencyRate() { return null; }

    public String getCurrency() { return null; }

    public String getCurrencyTitle() { return null; }

    public void setCurrency(String currency) {}

    public double getCurrencyRate() { return 0; }

    @Nullable
    public TL_wallet.currencyRates getCurrencies() { return null; }

    public static String capitalizeFirstLetter(String value, Locale locale) { return null; }

    public ArrayList<TL_wallet.currencyRate> getHintCurrencies() { return null; }

    private TL_wallet.currencyRate createFallbackUsdRate() { return null; }

    private static void addKeyboardCurrencyHints(LinkedHashSet<String> currencyCodes) {}

    private static void addCurrencyHintForKeyboardSubtype(LinkedHashSet<String> currencyCodes, InputMethodSubtype subtype) {}

    private static void addCurrencyHintForLocale(LinkedHashSet<String> currencyCodes, Locale locale) {}

    private static void addCurrencyHintForCountry(LinkedHashSet<String> currencyCodes, String country) {}

}
