package org.telegram.ui.Wallet;

import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;

import android.text.TextUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.telegram.messenger.R;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.Gifts.OnchainGiftSale;
import org.telegram.ui.Stars.StarsIntroActivity;

/**
 * An on-chain gift operation of the wallet's history (walletTransactionPeerOnchainGift, layer 234): Fragment
 * listings and Gram offers. Designs "OfferTransactions · Wallet · bold status" (the list row) and
 * "OfferTransaction_* · cover" (the gift sheet of the transaction).
 */
public final class OnchainGiftTransaction {

    public static final int KIND_BOUGHT = 0;
    public static final int KIND_SOLD = 1;
    public static final int KIND_OFFER_ACCEPTED = 2;
    public static final int KIND_LISTED = 3;
    public static final int KIND_DELISTED = 4;
    public static final int KIND_OFFER_SENT = 5;
    public static final int KIND_OFFER_CANCELLED = 6;
    public static final int KIND_OFFER_DECLINED = 7;
    public static final int KIND_OFFER_EXPIRED = 8;
    public static final int KIND_PRICE_CHANGED = 9;

    public  int kind;
    /** The row's icon and its background: green for what comes in or is exchanged, blue for what goes out. */
    public  int icon;
    public  boolean green;
    /** +1 or -1 item in the amount column, 0 when the amount is in Grams ({@link #grams}). */
    public  int item;
    /** Signed nanograms of the operation: what left (negative) or reached (positive) the wallet. */
    public  long grams;
    /** The price of the gift (0 when unknown), the platform's fee and the fine of an early withdrawal. */
    public  long price, serviceFee, fine;
    /** The price before a {@link #KIND_PRICE_CHANGED}, 0 otherwise. */
    public long oldPrice;
    public  int expiresAt;
    /** The fine is known (OfferCancel's fine present, possibly 0); absent means unknown. */
    public boolean fineKnown;
    /** The other side (buyer, seller, owner the offer went to), null when the server names none. */
    public  String counterparty;
    /** R.string label of {@link #counterparty} in the sheet. */
    public  int counterpartyLabel;

    private OnchainGiftTransaction(int kind, int icon, boolean green, int item, long grams, long price, long serviceFee, long fine,
                                   int expiresAt, String counterparty, int counterpartyLabel) {}

    /** Null for a transaction that is not an on-chain gift operation. */
    public static OnchainGiftTransaction of(TL_wallet.walletTransaction t) { return null; }

    private static OnchainGiftTransaction refund(int kind, TL_wallet.walletTransaction t, long refund, long price, long fine, String counterparty) { return null; }

    /** The other side of an offer, for the address formatter and the row's title (walletTransactionPeerOnchainGift has none). */
    public static String counterpartyOf(TL_wallet.WalletOnchainGiftAction action) { return null; }

    /** The row's bold status under the gift's name: "Bought for ◇ 708", "Offer sent". */
    public CharSequence listStatus() { return null; }

    /** The pill under the gift's name in the sheet: "Purchased", "Offer accepted". */
    public String sheetStatus() { return null; }

    private static CharSequence withGrams(int resId, long nano) { return null; }
}
