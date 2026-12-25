package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.ViewGroup;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BottomSheetWithRecyclerListView;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.blur3.ViewGroupPartRenderer;

import java.util.ArrayList;
import java.util.HashSet;

public class NewBottomSheet extends BottomSheetWithRecyclerListView implements Theme.Colorable {

    private CharSequence title;
    private UniversalAdapter adapter;
    private ViewGroup container;
    private final Paint navigationBarPaint = new Paint();
    private float sheetTop;

    public NewBottomSheet(Context context, ViewGroup container, Theme.ResourcesProvider resourcesProvider) {super(context, null, true, false, false, resourcesProvider); }

    protected int getSheetBackgroundColor() { return 0; }

    @Override
    public void updateColors() {}
    @Override
    public void addColorKeys(HashSet<Integer> colors) {}

    @Override
    public void onSheetTop(float top) {}

    @Override
    protected void mainContainerDispatchDraw(Canvas canvas) {}

    @Override
    public void setOverlayNavBarColor(int color) {}

    @Override
    public void show() {}

    @Override
    protected CharSequence getTitle() { return null; }

    @Override
    protected RecyclerListView.SelectionAdapter createAdapter(RecyclerListView listView) { return null; }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {}

}
