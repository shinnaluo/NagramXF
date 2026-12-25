package org.telegram.ui.Wallet;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.FlickerLoadingView;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

/**
 * A loading tile of the wallet's collectibles grid, as tall as the gift tiles beside it: their height comes from their
 * content (the picture, the price pill), not from a constant of {@link FlickerLoadingView}.
 */
class CollectibleFlickerCell extends FlickerLoadingView {

    /** The height a gift tile of the grid was measured at last, for loading tiles without one on screen. */
    static int lastGiftCellHeight;

    CollectibleFlickerCell(Context context, Theme.ResourcesProvider resourcesProvider) {super(context, resourcesProvider); }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

    /** The tallest gift tile laid out in the grid, else the last one measured, 0 without either. */
    private int giftCellHeight() { return 0; }

    public static class Factory extends UItem.UItemFactory<CollectibleFlickerCell> {
        static { setup(new Factory()); }

        @Override
        public CollectibleFlickerCell createView(Context context, RecyclerListView list, int account, int guid, Theme.ResourcesProvider provider) { return null; }

        @Override
        public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView list) {}

        public static UItem of(int id) { return null; }

        @Override
        public boolean equals(UItem a, UItem b) { return false; }

        @Override
        public boolean isClickable() { return false; }
    }
}
