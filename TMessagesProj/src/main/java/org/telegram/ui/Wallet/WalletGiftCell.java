package org.telegram.ui.Wallet;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.tgnet.tl.TL_wallet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.Gifts.GiftSheet;

/** Profile gift rendering with wallet sticker state, without changing profile interactions. */
class WalletGiftCell extends GiftSheet.GiftCell {

    TL_wallet.nftItem nft;
    WalletGiftStickers board;
    // The press bounce is drawn by the cell itself rather than set as scaleX/Y: the board owns the view's scale while
    // a gift is picked up or flies home, and ItemOptions draws its scrim copy through draw()/customDraw(), which skip scaleX/Y.
    private float drawnScale = 1;
    private boolean wasPressed;
    private ValueAnimator drawnScaleAnimator;

    WalletGiftCell(Context context, int account, Theme.ResourcesProvider provider) {super(context, account, provider); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

    @Override
    protected void drawableStateChanged() {}

    /** Moves the view's scale into the drawn one and eases it to 1, so the menu's copy of the cell doesn't jump. */
    void releaseIntoDrawnScale(long duration) {}

    /** Moves the drawn press scale into the view's scale, for the board to animate from there. */
    void takeDrawnScale() {}

    private void animateDrawnScale(float to, long duration, TimeInterpolator interpolator) {}

    private void setDrawnScale(float scale) {}

    @Override
    public void draw(Canvas canvas) {}

    @Override
    public void customDraw(View view, Canvas canvas, float width, float height, float progress) {}

    /** The learn hint lifts the gift off its tile: the board draws it in place of the cell's own image, under the ribbon. */
    void setHintDemo(boolean on) {}

    @Override
    protected boolean drawChild(Canvas canvas, View child, long drawingTime) { return false; }

    @Override
    protected void onAttachedToWindow() {}

    @Override
    protected void onDetachedFromWindow() {}

    public static class Factory extends UItem.UItemFactory<WalletGiftCell> {
        static { setup(new Factory()); }
        @Override
        public WalletGiftCell createView(Context context, RecyclerListView list, int account, int guid, Theme.ResourcesProvider provider) { return null; }
        @Override
        public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView list) {}
        public static UItem of(TL_wallet.nftItem nft, WalletGiftStickers board) { return null; }
        @Override
        public boolean equals(UItem a, UItem b) { return false; }
        @Override
        public boolean isClickable() { return false; }
    }
}
