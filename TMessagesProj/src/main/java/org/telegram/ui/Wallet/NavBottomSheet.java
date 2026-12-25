package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedFloat;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ViewPagerFixed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Bottom sheet with horizontally paged content. Pages are arbitrary ViewGroups
 * placed into a single {@link ViewPagerFixed}, so a swipe (or a programmatic
 * {@link #openPage(int)}) slides the current page to the left while the next one
 * slides in from the right. The sheet background is drawn over the tail of the
 * pages (following the animated content top of whichever pages are visible) and the
 * whole thing is clipped to that rounded rectangle, mirroring
 * StoryPrivacyBottomSheet / EmojiBottomSheet.
 */
public class NavBottomSheet extends BottomSheet {

    private  ViewPagerFixed viewPager;
    private final ArrayList<View> pageViews = new ArrayList<>();
    private boolean adapterAttached;
    private FrameLayout footerContainer;
    private Integer backgroundColorOverride;

    public NavBottomSheet(Context context, Theme.ResourcesProvider resourcesProvider, View... pages) {this(context, resourcesProvider, pages == null ? null : Arrays.asList(pages)); }

    public NavBottomSheet(Context context, Theme.ResourcesProvider resourcesProvider, List<View> pages) {super(context, true, resourcesProvider); }

    /**
     * Pins a view to the bottom of the sheet, outside the pager, so it stays in
     * place while the pages above it slide horizontally.
     */
    public NavBottomSheet setFixedFooter(View footer) { return null; }

    public NavBottomSheet setBackgroundOverride(int color) { return null; }

    public NavBottomSheet addPage(View page) { return null; }

    public ViewPagerFixed getViewPager() { return null; }

    public int getCurrentPosition() { return 0; }

    public int getPageCount() { return 0; }

    public boolean openPage(int position) { return false; }

    public boolean goBack() { return false; }

    public void closeKeyboard() {}

    @Override
    public void show() {}

    @Override
    public void onBackPressed() {}

    @Override
    protected boolean canDismissWithSwipe() { return false; }

    @Override
    protected boolean canSwipeToBack(MotionEvent event) { return false; }

    /**
     * Pages opt-into the animated sheet shape by reporting the y-offset (from the
     * page's own top edge) at which their visible content begins. The sheet
     * background follows the weighted average of the tops of the two pages that are
     * on screen during a transition.
     */
    public interface NavPage {
        float top();

        default void update() {}
    }

    /**
     * Convenience page: a full-height {@link FrameLayout} that bottom-aligns a
     * single content holder and reports its top automatically, so plain content-based
     * sheets get the animated background for free.
     */
    public static class Page extends FrameLayout implements NavPage {

        private  FrameLayout content;

        public Page(Context context) {super(context); }

        public FrameLayout getContent() { return null; }

        @Override
        public float top() { return 0; }
    }

    private class NavContainerView extends FrameLayout {

        private final AnimatedFloat isActionBar = new AnimatedFloat(this, 250, CubicBezierInterpolator.EASE_OUT_QUINT);
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private float top;

        public NavContainerView(Context context) {super(context); }        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {}

        private float navTopFor(View page) { return 0; }

        @Override
        protected void dispatchDraw(Canvas canvas) {}

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) { return false; }
    }
}
