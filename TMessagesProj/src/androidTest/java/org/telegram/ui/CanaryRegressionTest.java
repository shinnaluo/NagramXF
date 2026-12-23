package org.telegram.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Notification;
import android.app.UiAutomation;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.URLSpan;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.collection.LongSparseArray;
import androidx.core.app.NotificationCompat;
import androidx.core.app.Person;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.radolyn.ayugram.AyuConstants;
import com.radolyn.ayugram.database.AyuData;
import com.radolyn.ayugram.database.entities.DeletedMessage;
import com.radolyn.ayugram.messages.AyuMessagesController;
import com.radolyn.ayugram.messages.AyuSavePreferences;
import com.radolyn.ayugram.proprietary.AyuHistoryHook;
import com.radolyn.ayugram.ui.AyuMessageHistory;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.telegram.SQLite.SQLiteDatabase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AppGlobalConfig;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.DownloadController;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.NotificationsController;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.VideoEditedInfo;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.NativeByteBuffer;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_iv;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.INavigationLayout;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Adapters.ContactsAdapter;
import org.telegram.ui.Cells.ChatActionCell;
import org.telegram.ui.Cells.ChatMessageCell;
import org.telegram.ui.Components.AnimatedTextView;
import org.telegram.ui.Components.ChatAvatarContainer;
import org.telegram.ui.Components.ColoredImageSpan;
import org.telegram.ui.Components.EmojiView;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.MenuToItemOptions;
import org.telegram.ui.Components.MessagePrivateSeenView;
import org.telegram.ui.Components.PopupSwipeBackLayout;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UpdateLayout;
import org.telegram.ui.Components.VideoCompressButton;
import org.telegram.ui.Components.VideoPlayer;
import org.telegram.ui.Components.VideoTimelinePlayView;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.color.impl.BlurredBackgroundProviderImpl;
import org.telegram.ui.Components.chat.layouts.ChatActivitySideControlsButtonsLayout;
import org.telegram.ui.Components.glass.GlassTabView;
import org.telegram.ui.LauncherIconController.LauncherIcon;
import org.telegram.ui.iv.RichEditor;
import org.telegram.ui.iv.RichEditorListView;
import org.telegram.ui.iv.RichTextCell;
import org.telegram.ui.iv.RichTextStyle;
import org.telegram.utils.glass.source.GlassSourceColor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Stack;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.config.ConfigItem;
import tw.nekomimi.nekogram.settings.NekoChatSettingsActivity;
import tw.nekomimi.nekogram.ui.BottomBuilder;
import tw.nekomimi.nekogram.ui.cells.AvatarCornersPreviewCell;
import tw.nekomimi.nekogram.ui.cells.StickerShapePreviewCell;
import tw.nekomimi.nekogram.ui.cells.StickerSizePreviewMessagesCell;
import xyz.nextalone.nagram.NaConfig;

public class CanaryRegressionTest {
    static CanaryInstrumentation instrumentation;
    private static Activity activity;

    @BeforeClass
    public static void start() throws Exception {
        activity = instrumentation.launch();
        assertEquals("Use an empty test device", 0, UserConfig.getActivatedAccountsCount());
    }

    @AfterClass
    public static void finish() {
        if (activity != null) instrumentation.runOnMainSync(activity::finish);
    }

    private static <T> T onUi(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        instrumentation.runOnMainSync(task);
        return task.get();
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static TLRPC.TL_peerUser peer(long id) {
        TLRPC.TL_peerUser peer = new TLRPC.TL_peerUser();
        peer.user_id = id;
        return peer;
    }

    private static TLRPC.Document video(int height) {
        TLRPC.TL_document doc = new TLRPC.TL_document();
        doc.id = 100000L + height;
        doc.dc_id = 1;
        doc.size = 10000L * height;
        doc.mime_type = "video/mp4";
        doc.file_reference = new byte[0];
        TLRPC.TL_documentAttributeVideo attr = new TLRPC.TL_documentAttributeVideo();
        attr.w = height * 16 / 9;
        attr.h = height;
        attr.duration = 40;
        doc.attributes.add(attr);
        return doc;
    }

    @Test
    public void ungroupedAnimationTypesSurviveCopyParamsAndDocumentSerialization() throws Exception {
        for (String format : new String[]{"gif", "animated", "wide", "tall", "video"}) {
            TLRPC.TL_document doc = (TLRPC.TL_document) video(720);
            if (format.equals("gif")) {
                doc.mime_type = "image/gif";
                doc.attributes.clear();
            } else if (!format.equals("video")) {
                if (format.equals("wide")) doc.attributes.get(0).w = 1281;
                if (format.equals("tall")) doc.attributes.get(0).h = 1281;
                doc.attributes.add(new TLRPC.TL_documentAttributeAnimated());
            }
            TLRPC.TL_message source = revision(900181, "", false);
            source.media = new TLRPC.TL_messageMediaDocument();
            source.media.document = doc;
            MessageObject original = new MessageObject(0, source, false, false);
            var params = SendMessagesHelper.SendMessageParams.of(doc, null, null, 900182L, null, null,
                    source.message, source.entities, null, null, true, 0, 0, 0, original, null, false);
            NativeByteBuffer buffer = new NativeByteBuffer(params.document.getObjectSize());
            try {
                params.document.serializeToStream(buffer);
                buffer.rewind();
                TLRPC.Document copy = TLRPC.Document.TLdeserialize(buffer, buffer.readInt32(true), true);
                boolean animated = format.equals("gif") || format.equals("animated");
                instrumentation.checkpoint("animation format=" + format + " type=" + original.type
                        + " gif=" + MessageObject.isGifDocument(copy, false) + " video=" + MessageObject.isVideoDocument(copy));
                assertEquals(animated ? MessageObject.TYPE_GIF : MessageObject.TYPE_VIDEO, original.type);
                assertEquals(doc.mime_type, copy.mime_type);
                assertEquals(animated, MessageObject.isGifDocument(copy, false));
                assertEquals(!animated, MessageObject.isVideoDocument(copy));
            } finally {
                buffer.reuse();
            }
        }
    }

    private static MessageObject videoMessage(boolean multi) {
        TLRPC.TL_message msg = new TLRPC.TL_message();
        msg.id = 150;
        msg.peer_id = msg.from_id = peer(900001);
        msg.message = "";
        msg.media = new TLRPC.TL_messageMediaDocument();
        msg.media.document = video(2160);
        if (multi) {
            for (int height : new int[]{1440, 1080, 720, 360}) {
                msg.media.alt_documents.add(video(height));
            }
        }
        return new MessageObject(0, msg, false, false);
    }

    private static int renderGap(View gap) {
        int width = AndroidUtilities.dp(196), height = AndroidUtilities.dp(8);
        gap.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        gap.layout(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        gap.draw(new Canvas(bitmap));
        int pixel = bitmap.getPixel(width / 2, height / 2);
        bitmap.recycle();
        return pixel;
    }

    @Test
    public void videoSeparatorsStayDarkWhileOrdinaryMenusFollowTheme() throws Exception {
        onUi(() -> {
            int[] separator = {0xfff5f5f5};
            Theme.ResourcesProvider theme = key -> key == Theme.key_actionBarDefaultSubmenuSeparator
                    ? separator[0] : Theme.getColor(key);
            ActionBarPopupWindow.GapView ordinary = ActionBarMenuItem.createColoredGap(activity, theme);
            assertTrue((renderGap(ordinary) & 0xff) > 200);
            separator[0] = 0xff313131;
            renderGap(ordinary);
            assertEquals(separator[0], ((ColorDrawable) ordinary.getBackground()).getColor());
            PhotoViewer viewer = new PhotoViewer();
            viewer.setParentActivity(activity);
            for (String name : new String[]{"galleryGap", "speedGap"}) {
                View gap = (View) field(PhotoViewer.class, name).get(viewer);
                for (int draw = 0; draw < 2; draw++) {
                    int pixel = renderGap(gap);
                    instrumentation.checkpoint(name + " draw=" + draw + " pixel=" + Integer.toHexString(pixel));
                    assertEquals(name, 0xff181818, ((ColorDrawable) gap.getBackground()).getColor());
                    assertEquals(name, 255, pixel >>> 24);
                    assertTrue(name, (pixel & 0xff) < 50);
                }
            }
            return null;
        });
    }

    @Test
    public void saveOpensQualityChooserForAutoAndEveryMatchedPreset() throws Exception {
        int original = NaConfig.INSTANCE.getDefaultHlsVideoQuality().Int();
        PhotoViewer viewer = onUi(() -> {
            PhotoViewer result = new PhotoViewer();
            result.setParentActivity(activity);
            assertFalse(videoMessage(false).hasVideoQualities());
            return result;
        });
        try {
            for (int mode : new int[]{0, 1, 2, 3, 4, 5}) {
                CountDownLatch opened = new CountDownLatch(1);
                PopupSwipeBackLayout swipe = onUi(() -> {
                    NaConfig.INSTANCE.getDefaultHlsVideoQuality().setConfigInt(mode);
                    assertEquals(mode, NaConfig.INSTANCE.getDefaultHlsVideoQuality().Int());
                    MessageObject message = videoMessage(true);
                    assertTrue(message.hasVideoQualities());
                    VideoPlayer.Quality match = VideoPlayer.getDefaultSavedQuality(message.videoQualities);
                    if (mode == 0) assertNull(match); else assertNotNull("preset " + mode, match);
                    field(PhotoViewer.class, "currentMessageObject").set(viewer, message);
                    ActionBarMenuItem menu = (ActionBarMenuItem) field(PhotoViewer.class, "menuItem").get(viewer);
                    PopupSwipeBackLayout popup = menu.getPopupLayout().getSwipeBack();
                    popup.setOnForegroundOpenFinished(opened::countDown);
                    ChooseDownloadQualityLayout chooser = (ChooseDownloadQualityLayout) field(PhotoViewer.class, "chooseDownloadQualityLayout").get(viewer);
                    chooser.buttonsLayout.removeAllViews();
                    View save = (View) field(PhotoViewer.class, "galleryButton").get(viewer);
                    assertTrue(save.performClick());
                    assertEquals("preset " + mode, 5, chooser.buttonsLayout.getChildCount());
                    assertNull("No implicit save", message.qualityToSave);
                    return popup;
                });
                assertTrue("chooser animation, preset " + mode, opened.await(12, TimeUnit.SECONDS));
                onUi(() -> {
                    assertTrue(swipe.isForegroundOpen());
                    instrumentation.checkpoint("save preset=" + mode + " chooser open, 5 rows, no implicit save");
                    swipe.closeForeground(false);
                    assertFalse(swipe.isForegroundOpen());
                    return null;
                });
            }
        } finally {
            onUi(() -> {
                NaConfig.INSTANCE.getDefaultHlsVideoQuality().setConfigInt(original);
                return null;
            });
        }
    }

    @Test
    public void downloadQualityRowsReturnTheirOwnDocumentsWhenThePlaybackPresetDiffers() throws Exception {
        onUi(() -> {
            int original = NaConfig.INSTANCE.getDefaultHlsVideoQuality().Int();
            try {
                NaConfig.INSTANCE.getDefaultHlsVideoQuality().setConfigInt(4);
                MessageObject message = videoMessage(true);
                assertTrue(message.hasVideoQualities());
                assertEquals(720, VideoPlayer.getDefaultSavedQuality(message.videoQualities).p());
                ArrayList<VideoPlayer.Quality> selected = new ArrayList<>();
                ChooseDownloadQualityLayout chooser = new ChooseDownloadQualityLayout(activity,
                        new PopupSwipeBackLayout(activity, null), (owner, quality) -> {
                            assertEquals(message, owner);
                            selected.add(quality);
                        });
                assertTrue(chooser.update(message));
                ArrayList<Integer> unseen = new ArrayList<>(Arrays.asList(2160, 1440, 1080, 720, 360));
                assertEquals(unseen.size(), chooser.buttonsLayout.getChildCount());
                for (int i = 0; i < chooser.buttonsLayout.getChildCount(); i++) {
                    ActionBarMenuSubItem item = (ActionBarMenuSubItem) chooser.buttonsLayout.getChildAt(i);
                    assertTrue(item.performClick());
                    assertEquals(i + 1, selected.size());
                    VideoPlayer.Quality quality = selected.get(i);
                    int height = quality.p();
                    assertTrue(unseen.remove(Integer.valueOf(height)));
                    assertTrue(item.getTextView().getText().toString().startsWith(LocaleController.formatString(R.string.QualitySaveIn, height)));
                    assertEquals(height == 2160, quality.original);
                    assertEquals(100000L + height, quality.getDownloadDocument().id);
                    instrumentation.checkpoint("preset=720p selected=" + height + "p document=" + quality.getDownloadDocument().id);
                }
                assertTrue(unseen.isEmpty());
            } finally {
                NaConfig.INSTANCE.getDefaultHlsVideoQuality().setConfigInt(original);
            }
            return null;
        });
    }

    private interface VideoCheck {
        void run(PhotoViewer viewer, File otherQuality) throws Exception;
    }

    private static TLRPC.Document localVideo(int height, File file) throws Exception {
        try (InputStream stream = instrumentation.getContext().getAssets().open("viewer-" + height + "p.mp4");
             FileOutputStream output = new FileOutputStream(file)) {
            stream.transferTo(output);
        }
        TLRPC.Document document = video(height);
        document.localPath = file.getAbsolutePath();
        document.size = file.length();
        document.attributes.get(0).w = height == 720 ? 1080 : 1920;
        return document;
    }

    private static void withLocalVideo(int preset, VideoCheck check) throws Exception {
        int previous = NaConfig.INSTANCE.getDefaultHlsVideoQuality().Int();
        File full = File.createTempFile("viewer-original-", ".mp4", activity.getCacheDir());
        File low = File.createTempFile("viewer-alternate-", ".mp4", activity.getCacheDir());
        PhotoViewer viewer = onUi(PhotoViewer::new);
        try {
            TLRPC.TL_message source = revision(900188, "", false);
            source.media = new TLRPC.TL_messageMediaDocument();
            source.media.document = localVideo(1080, full);
            source.media.alt_documents.add(localVideo(720, low));
            File playing = preset == 4 ? low : full;
            source.attachPath = playing.getAbsolutePath();
            CountDownLatch opened = new CountDownLatch(1);
            onUi(() -> {
                NaConfig.INSTANCE.getDefaultHlsVideoQuality().changed(preset);
                MessageObject message = new MessageObject(0, source, false, false);
                assertTrue(message.hasVideoQualities());
                assertEquals(playing.getPath(), VideoPlayer.getDefaultSavedQuality(message.videoQualities).getDownloadDocument().localPath);
                viewer.setParentActivity(activity);
                // A zero dialog suppresses requests for adjacent media. Playback uses only the local attachment.
                assertTrue(viewer.openPhoto(message, 0L, 0L, 0L, new PhotoViewer.EmptyPhotoViewerProvider() {
                    @Override public void onOpen() { opened.countDown(); }
                }, true));
                assertEquals(Uri.fromFile(playing), field(PhotoViewer.class, "currentPlayingVideoFile").get(viewer));
                return null;
            });
            assertTrue("viewer opened", opened.await(10, TimeUnit.SECONDS));
            Field firstFrame = field(PhotoViewer.class, "firstFrameRendered");
            awaitStableFrames("local video rendered", () -> {
                try { return firstFrame.getBoolean(viewer); } catch (IllegalAccessException e) { return false; }
            });
            View bar = onUi(() -> {
                viewer.getVideoPlayer().pause();
                View controls = (View) field(PhotoViewer.class, "actionBar").get(viewer);
                boolean visible = field(PhotoViewer.class, "isActionBarVisible").getBoolean(viewer);
                instrumentation.checkpoint("viewer preset=" + preset + " firstFrame=true bytes=" + playing.length()
                        + " controls=" + visible + " bar=" + videoViewState(controls));
                if (!visible) {
                    // Tap away from the play button and from the next/previous media targets.
                    View frame = viewer.centerImage.getParentView();
                    long now = SystemClock.uptimeMillis();
                    MotionEvent tap = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP,
                            frame.getWidth() * .5f, frame.getHeight() * .3f, 0);
                    try { assertTrue("show video controls", viewer.onSingleTapConfirmed(tap)); }
                    finally { tap.recycle(); }
                }
                return controls;
            });
            awaitStableFrames("playback controls", () -> bar.isShown() && bar.getAlpha() >= .99f);
            onUi(() -> {
                instrumentation.checkpoint("viewer controls bar=" + videoViewState(bar)
                        + " menu=" + videoViewState((View) field(PhotoViewer.class, "menuItem").get(viewer))
                        + " video=" + videoViewState((View) field(PhotoViewer.class, "videoItem").get(viewer))
                        + " fullscreen=" + videoViewState(((View[]) field(PhotoViewer.class, "fullscreenButton").get(viewer))[0]));
                return null;
            });
            check.run(viewer, playing == full ? low : full);
        } finally {
            boolean closing = onUi(() -> {
                NaConfig.INSTANCE.getDefaultHlsVideoQuality().changed(previous);
                if (!viewer.isVisible()) return false;
                viewer.closePhoto(false, false);
                return true;
            });
            if (closing) awaitStableFrames("viewer closed", () -> !viewer.isVisible());
            Files.deleteIfExists(low.toPath());
            Files.deleteIfExists(full.toPath());
        }
    }

    private static String videoViewState(View view) {
        return view.getVisibility() + "/" + view.isShown() + "/" + view.getAlpha() + "/" + view.getWidth() + "x" + view.getHeight();
    }

    private static ActionBarMenuItem openVideoMenu(PhotoViewer viewer, String name) throws Exception {
        ActionBarMenuItem menu = onUi(() -> {
            ActionBarMenuItem item = (ActionBarMenuItem) field(PhotoViewer.class, name).get(viewer);
            assertTrue(name + " visible: " + videoViewState(item), item.isShown() && item.getAlpha() > 0);
            assertTrue(name + " click", item.performClick());
            return item;
        });
        long start = SystemClock.uptimeMillis();
        awaitStableFrames(name, () -> menu.isSubMenuShowing() && menu.getPopupLayout().isShown()
                && SystemClock.uptimeMillis() - start >= 550);
        return menu;
    }

    @Test
    public void mountedPlaybackMenusHaveNoBrightSeparatorOnTheDisplay() throws Exception {
        withLocalVideo(1, (viewer, other) -> {
            for (String gapName : new String[]{"speedGap", "galleryGap"}) {
                ActionBarMenuItem menu = openVideoMenu(viewer, gapName.equals("speedGap") ? "videoItem" : "menuItem");
                int[] bounds = onUi(() -> {
                    View gap = (View) field(PhotoViewer.class, gapName).get(viewer);
                    assertTrue(gapName, gap.isShown() && gap.getWidth() > 0 && gap.getHeight() > 0);
                    int[] xy = new int[2];
                    gap.getLocationOnScreen(xy);
                    return new int[]{xy[0], xy[1], gap.getWidth(), gap.getHeight()};
                });
                Bitmap capture = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_USE_ACCESSIBILITY).takeScreenshot();
                assertNotNull(capture);
                Bitmap screen = capture.getConfig() == Bitmap.Config.HARDWARE ? capture.copy(Bitmap.Config.ARGB_8888, false) : capture;
                if (screen != capture) capture.recycle();
                try {
                    int peak = 0;
                    for (int y = 0; y < bounds[3]; y++) {
                        for (int x = bounds[2] / 4; x < bounds[2] * 3 / 4; x++) {
                            int pixel = screen.getPixel(bounds[0] + x, bounds[1] + y);
                            peak = Math.max(peak, Math.max(pixel >> 16 & 255, Math.max(pixel >> 8 & 255, pixel & 255)));
                        }
                    }
                    instrumentation.checkpoint("viewer gap=" + gapName + " bounds=" + Arrays.toString(bounds) + " peak=" + peak);
                    assertTrue(gapName, peak > 0 && peak < 64);
                } finally {
                    screen.recycle();
                    onUi(() -> { menu.closeSubMenu(); return null; });
                }
                awaitStableFrames("menu closed", () -> !menu.getPopupLayout().isAttachedToWindow());
            }
        });
    }

    private static Uri savedVideo(String folder) {
        Uri videos = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        try (var rows = activity.getContentResolver().query(videos, new String[]{MediaStore.Video.Media._ID},
                MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " + MediaStore.MediaColumns.OWNER_PACKAGE_NAME + "=?",
                new String[]{"Movies/" + folder + "/", activity.getPackageName()}, null)) {
            assertNotNull(rows);
            if (!rows.moveToFirst()) return null;
            assertEquals("only one gallery copy", 1, rows.getCount());
            return ContentUris.withAppendedId(videos, rows.getLong(0));
        }
    }

    @Test
    public void galleryWritesSelectedBytesInsteadOfThePlayingPreset() throws Exception {
        String previous = NekoConfig.customSavePath.String();
        try {
            for (int preset : new int[]{4, 1}) {
                withLocalVideo(preset, (viewer, selected) -> {
                    int height = preset == 4 ? 1080 : 720;
                    String folder = "Canary-" + SystemClock.elapsedRealtimeNanos();
                    NekoConfig.customSavePath.changed(folder);
                    assertNull(savedVideo(folder));
                    ActionBarMenuItem menu = openVideoMenu(viewer, "menuItem");
                    CountDownLatch opened = new CountDownLatch(1);
                    onUi(() -> {
                        menu.getPopupLayout().getSwipeBack().setOnForegroundOpenFinished(opened::countDown);
                        View save = (View) field(PhotoViewer.class, "galleryButton").get(viewer);
                        assertTrue(save.isShown() && save.performClick());
                        return null;
                    });
                    assertTrue("quality chooser", opened.await(10, TimeUnit.SECONDS));
                    assertNull("no implicit write", savedVideo(folder));
                    onUi(() -> {
                        var chooser = (ChooseDownloadQualityLayout) field(PhotoViewer.class, "chooseDownloadQualityLayout").get(viewer);
                        assertEquals(2, chooser.buttonsLayout.getChildCount());
                        String label = LocaleController.formatString(R.string.QualitySaveIn, height);
                        for (int i = 0; i < 2; i++) {
                            var row = (ActionBarMenuSubItem) chooser.buttonsLayout.getChildAt(i);
                            if (row.getTextView().getText().toString().startsWith(label)) {
                                instrumentation.checkpoint("gallery preset=" + preset + " rows=2 noImplicitWrite=true selecting=" + height + "p");
                                assertTrue(row.isShown() && row.performClick());
                                return null;
                            }
                        }
                        throw new AssertionError("Missing " + height + "p row");
                    });
                    // A MediaStore insert can be visible before openOutputStream creates the file.
                    long start = SystemClock.uptimeMillis();
                    byte[] expected = Files.readAllBytes(selected.toPath());
                    byte[] actual = null;
                    Uri output = null;
                    int pendingReads = 0;
                    while (SystemClock.uptimeMillis() - start < 10000) {
                        Uri row = savedVideo(folder);
                        if (output == null) output = row;
                        else assertEquals("same gallery entry", output, row);
                        if (output != null) {
                            try (InputStream input = activity.getContentResolver().openInputStream(output)) {
                                assertNotNull("gallery input", input);
                                actual = input.readAllBytes();
                            } catch (FileNotFoundException e) {
                                if (actual != null || e.getMessage() == null || !e.getMessage().contains("ENOENT")) throw e;
                                if (pendingReads++ == 0) instrumentation.checkpoint("gallery row present before file creation");
                            }
                            if (actual != null && actual.length >= expected.length) break;
                        }
                        SystemClock.sleep(100);
                    }
                    assertNotNull("gallery output", output);
                    assertNotNull("gallery row still unreadable after 10s", actual);
                    assertEquals("one stable gallery entry", output, savedVideo(folder));
                    try (MediaMetadataRetriever metadata = new MediaMetadataRetriever()) {
                        metadata.setDataSource(activity, output);
                        String width = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                        String savedHeight = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                        byte[] hash = MessageDigest.getInstance("SHA-256").digest(actual);
                        instrumentation.checkpoint("gallery preset=" + preset + " selected=" + height + "p saved=" + width + "x" + savedHeight
                                + " bytes=" + actual.length + " pendingReads=" + pendingReads + " elapsedMs=" + (SystemClock.uptimeMillis() - start)
                                + " sha256=" + String.format(java.util.Locale.ROOT, "%064x", new BigInteger(1, hash)));
                        assertEquals(height == 720 ? "1080" : "1920", width);
                        assertEquals(String.valueOf(height), savedHeight);
                        assertTrue("selected file differs", Arrays.equals(expected, actual));
                    }
                });
            }
        } finally {
            NekoConfig.customSavePath.changed(previous);
        }
    }

    @Test
    public void formatMenuUsesFrameworkCutCopyPasteLabels() throws Exception {
        onUi(() -> {
            FrameLayout root = new FrameLayout(activity);
            ItemOptions options = ItemOptions.makeOptions(root, new View(activity));
            MenuToItemOptions menu = new MenuToItemOptions(options, id -> {}, null);
            for (int res : new int[]{android.R.string.cut, android.R.string.copy, android.R.string.paste}) {
                menu.add(0, res, 0, res);
                ActionBarMenuSubItem item = options.getLast();
                assertNotNull(item);
                assertEquals(activity.getString(res), item.getTextView().getText().toString());
            }
            return null;
        });
    }

    @Test
    public void channelManagerRetainsAnEnabledSidebarButtonWithCenteredTitles() throws Exception {
        onUi(() -> {
            boolean original = NaConfig.INSTANCE.getCenterActionBarTitle().Bool();
            try {
                NaConfig.INSTANCE.getCenterActionBarTitle().setConfigBool(true);
                ChatActivity chat = new ChatActivity(new Bundle());
                chat.currentChat = new TLRPC.TL_channel();
                Method centered = ChatActivity.class.getDeclaredMethod("isTitleCentered");
                centered.setAccessible(true);
                assertTrue((boolean) centered.invoke(chat));
                chat.currentChat.monoforum = true;
                field(ChatActivity.class, "chatMode").setInt(chat, ChatActivity.MODE_SUGGESTIONS);
                chat.isSubscriberSuggestions = true;
                assertTrue((boolean) centered.invoke(chat));
                chat.isSubscriberSuggestions = false;
                ActionBarMenu menu = new ActionBar(activity).createMenu();
                menu.setCenteredTitle((boolean) centered.invoke(chat));
                Method create = ChatActivity.class.getDeclaredMethod("createTopicsPanelItem", ActionBarMenu.class);
                create.setAccessible(true);
                create.invoke(chat, menu);
                View button = (View) field(ChatActivity.class, "topicsPanelItem").get(chat);
                assertTrue(button.isEnabled());
                assertTrue(button.hasOnClickListeners());
                assertEquals(1f, button.getAlpha(), 0f);
            } finally {
                NaConfig.INSTANCE.getCenterActionBarTitle().setConfigBool(original);
            }
            return null;
        });
    }

    private static <T> T storage(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        MessagesStorage.getInstance(0).getStorageQueue().postRunnable(task);
        return task.get(20, TimeUnit.SECONDS);
    }

    @Test
    public void viewerReleasesOrientationOnInlineDismissAndReusesTheCurrentPolicy() throws Exception {
        onUi(() -> {
            PhotoViewer viewer = new PhotoViewer();
            viewer.setParentActivity(activity);
            Method dismiss = PhotoViewer.class.getDeclaredMethod("dismissInternal");
            dismiss.setAccessible(true);
            View fullscreen = ((View[]) field(PhotoViewer.class, "fullscreenButton").get(viewer))[0];
            int before = activity.getRequestedOrientation();
            try {
                for (int policy : new int[]{ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, ActivityInfo.SCREEN_ORIENTATION_SENSOR}) {
                    activity.setRequestedOrientation(policy);
                    assertTrue(fullscreen.performClick());
                    int active = activity.getRequestedOrientation();
                    assertTrue(active == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || active == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
                    dismiss.invoke(viewer);
                    assertEquals(policy, activity.getRequestedOrientation());
                }
            } finally {
                activity.setRequestedOrientation(before);
            }
            return null;
        });
    }

    @Test
    public void stickerKeyboardBuildsOneGridPerShowAndRefreshesAfterThaw() throws Exception {
        onUi(() -> {
            MediaDataController media = MediaDataController.getInstance(0);
            ArrayList<TLRPC.TL_messages_stickerSet> packs = media.getStickerSets(MediaDataController.TYPE_IMAGE);
            int start = packs.size();
            EmojiView keyboard = null;
            try {
                for (int i = 0; i < 100; i++) {
                    TLRPC.TL_messages_stickerSet pack = new TLRPC.TL_messages_stickerSet();
                    pack.set = new TLRPC.TL_stickerSet();
                    pack.set.id = 700000 + i;
                    pack.set.title = pack.set.short_name = "fixture" + i;
                    for (int j = 0; j < 100; j++) {
                        TLRPC.TL_document doc = new TLRPC.TL_document();
                        doc.id = pack.set.id * 1000 + j;
                        doc.mime_type = "image/webp";
                        doc.attributes.add(new TLRPC.TL_documentAttributeSticker());
                        pack.documents.add(doc);
                    }
                    packs.add(pack);
                }
                keyboard = new EmojiView(null, true, true, true, activity, true, null, null, false, null, false);
                keyboard.setDelegate(new EmojiView.EmojiViewDelegate() {});
                keyboard.setVisibility(View.GONE);
                RecyclerView.Adapter<?> adapter = keyboard.getListViewForType(EmojiView.Type.STICKERS).getAdapter();
                int[] changes = {0};
                adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
                    @Override public void onChanged() { changes[0]++; }
                });
                keyboard.setVisibility(View.VISIBLE);
                assertTrue(adapter.getItemCount() >= 10000);
                assertEquals(1, changes[0]);
                keyboard.setVisibility(View.GONE);
                keyboard.freeze(true);
                keyboard.setVisibility(View.VISIBLE);
                int frozenChanges = changes[0];
                keyboard.freeze(false);
                assertEquals(frozenChanges + 1, changes[0]);
                assertTrue(keyboard.getListViewForType(EmojiView.Type.EMOJIS).getAdapter().getItemCount() > 0);
            } finally {
                if (keyboard != null) keyboard.onDestroy();
                packs.subList(start, packs.size()).clear();
            }
            return null;
        });
    }

    @Test
    public void videoPickerWaitsForMetadataAndAllowsRetryAfterSizeRejection() throws Exception {
        File video = new File(activity.getCacheDir(), "viewer-1080p.mp4");
        try (InputStream stream = instrumentation.getContext().getAssets().open(video.getName())) {
            Files.copy(stream, video.toPath());
        }
        Method open = PhotoViewer.class.getDeclaredMethod("processOpenVideo", String.class, long.class, boolean.class,
                float.class, float.class, int.class, long.class);
        Method info = PhotoViewer.class.getDeclaredMethod("getCurrentVideoEditedInfo");
        Method send = PhotoViewer.class.getDeclaredMethod("sendPressed", boolean.class, int.class, int.class);
        open.setAccessible(true);
        info.setAccessible(true);
        send.setAccessible(true);
        ArrayList<VideoEditedInfo> captured = new ArrayList<>();
        MediaController.PhotoEntry entry = new MediaController.PhotoEntry(0, 1, 1L, video.getPath(), 1, true, 1920, 1080, video.length());
        PhotoViewer viewer = onUi(() -> {
            PhotoViewer instance = new PhotoViewer();
            instance.setParentActivity(activity);
            instance.closePhotoAfterSelect = false;
            field(PhotoViewer.class, "placeProvider").set(instance, new PhotoViewer.EmptyPhotoViewerProvider() {
                @Override public void sendButtonPressed(int index, VideoEditedInfo value, boolean notify, int date, int period, boolean asFile) {
                    captured.add(value);
                }
            });
            field(PhotoViewer.class, "imagesArrLocals").set(instance, new ArrayList<>(Collections.singletonList(entry)));
            field(PhotoViewer.class, "currentIndex").setInt(instance, 0);
            field(PhotoViewer.class, "currentPathObject").set(instance, video.getPath());
            field(PhotoViewer.class, "currentPlayingVideoFile").set(instance, Uri.fromFile(video));
            field(PhotoViewer.class, "isCurrentVideo").setBoolean(instance, true);
            return instance;
        });
        try {
            onUi(() -> {
                open.invoke(viewer, video.getPath(), 0L, false, 0f, 1f, 3, 0L);
                // No UI callback can have committed the new metadata on this same main-loop turn.
                assertNull(info.invoke(viewer));
                entry.editedInfo = new VideoEditedInfo();
                assertEquals(entry.editedInfo, info.invoke(viewer));
                send.invoke(viewer, true, 0, 0);
                assertTrue(captured.isEmpty());
                assertFalse(((View) field(PhotoViewer.class, "pickerViewSendButton").get(viewer)).isEnabled());
                return null;
            });
            CountDownLatch processed = new CountDownLatch(1);
            Utilities.globalQueue.postRunnable(processed::countDown);
            assertTrue(processed.await(30, TimeUnit.SECONDS));
            onUi(() -> {
                assertNull(field(PhotoViewer.class, "currentLoadingVideoRunnable").get(viewer));
                assertTrue(((View) field(PhotoViewer.class, "pickerViewSendButton").get(viewer)).isEnabled());
                assertTrue(((View) field(PhotoViewer.class, "compressItem").get(viewer)).isClickable());
                assertEquals(4, field(PhotoViewer.class, "compressionsCount").getInt(viewer));
                VideoEditedInfo ready = (VideoEditedInfo) info.invoke(viewer);
                assertNotNull(ready);
                assertEquals(1920, ready.originalWidth);
                assertEquals(1080, ready.originalHeight);
                assertTrue(ready.estimatedDuration > 0);
                Field size = field(PhotoViewer.class, "estimatedSize");
                size.setLong(viewer, 5L << 30);
                send.invoke(viewer, true, 0, 0);
                assertTrue(captured.isEmpty());
                assertFalse(field(PhotoViewer.class, "doneButtonPressed").getBoolean(viewer));
                size.setLong(viewer, ready.estimatedSize);
                send.invoke(viewer, true, 0, 0);
                assertEquals(1, captured.size());
                assertEquals(1920, captured.get(0).resultWidth);
                return null;
            });
        } finally {
            onUi(() -> {
                ((VideoTimelinePlayView) field(PhotoViewer.class, "videoTimelineView").get(viewer)).destroy();
                return null;
            });
            Files.deleteIfExists(video.toPath());
        }
    }

    @Test
    public void photoQualityIsClickableAfterDisabledVideoQuality() throws Exception {
        onUi(() -> {
            VideoCompressButton button = new VideoCompressButton(activity);
            button.setState(false, false, 360);
            assertFalse(button.isClickable());
            button.setPhotoState(true);
            assertTrue(button.isClickable());
            button.setState(true, true, 1080);
            button.setEnabled(false);
            button.setAlpha(0.5f);
            button.setPhotoState(false);
            assertTrue(button.isEnabled());
            assertTrue(button.isClickable());
            assertEquals(1f, button.getAlpha(), 0f);
            return null;
        });
    }

    @Test
    public void typingSurvivesTwoTopicsAndUncachedPeers() throws Exception {
        MessagesController controller = MessagesController.getInstance(0);
        long dialog = -900031;
        ConcurrentHashMap<Integer, ArrayList<MessagesController.PrintingUser>> threads = new ConcurrentHashMap<>();
        for (int topic : new int[]{0, 17}) {
            MessagesController.PrintingUser entry = new MessagesController.PrintingUser();
            entry.userId = topic == 0 ? 900032 : -900033;
            entry.lastTime = System.currentTimeMillis();
            entry.action = topic == 0 ? new TLRPC.TL_sendMessageTypingAction() : new TLRPC.TL_sendMessageRecordAudioAction();
            threads.put(topic, new ArrayList<>(Collections.singletonList(entry)));
        }
        Method refresh = MessagesController.class.getDeclaredMethod("updatePrintingStrings");
        refresh.setAccessible(true);
        try {
            controller.printingUsers.put(dialog, threads);
            refresh.invoke(controller);
            onUi(() -> {
                for (int topic : new int[]{0, 17}) {
                    CharSequence status = controller.getPrintingString(dialog, topic, false);
                    assertNotNull(status);
                    assertTrue(status.length() > 0);
                    assertEquals(Integer.valueOf(topic == 0 ? 0 : 1), controller.getPrintingStringType(dialog, topic));
                }
                return null;
            });
        } finally {
            controller.printingUsers.remove(dialog);
            refresh.invoke(controller);
        }
    }

    private static ChatActivity headerOnlyChat() {
        // Suppress the shared-media preloader when constructing a standalone avatar container.
        return new ChatActivity(new Bundle()) {
            @Override public boolean isInBotForumMode() { return avatarContainer == null; }
        };
    }

    private static int glassWidth(ActionBar bar, Canvas canvas) {
        int width = AndroidUtilities.dp(400), height = AndroidUtilities.dp(64);
        bar.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        bar.layout(0, 0, bar.getMeasuredWidth(), bar.getMeasuredHeight());
        bar.draw(canvas);
        Rect bounds = new Rect();
        assertTrue(bar.getCenterGlassRect(bounds));
        return bounds.width();
    }

    @Test
    public void typingGlassFitsTheSubtitleAndReturnsToItsIdleWidth() throws Exception {
        ConfigItem adaptive = NaConfig.INSTANCE.getAdaptiveChatTitleWidth();
        boolean saved = onUi(adaptive::Bool);
        Bitmap image = Bitmap.createBitmap(AndroidUtilities.dp(400), AndroidUtilities.dp(80), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        try {
            for (boolean centered : new boolean[]{false, true}) {
                int[] widths = new int[3];
                ActionBar bar = onUi(() -> {
                    adaptive.changed(true);
                    ChatActivity chat = headerOnlyChat();
                    TLRPC.Chat group = new TLRPC.TL_chat();
                    group.id = 900172;
                    group.title = "Group";
                    group.participants_count = 3;
                    chat.currentChat = group;
                    field(ChatActivity.class, "dialog_id").setLong(chat, -group.id);
                    ChatAvatarContainer avatar = new ChatAvatarContainer(activity, chat, false) {
                        @Override protected boolean isCentered() { return centered; }
                    };
                    chat.avatarContainer = avatar;
                    assertNull(avatar.getSharedMediaPreloader());
                    avatar.setGlassMode();
                    avatar.setTitle(group.title);
                    avatar.updateSubtitle(false);
                    ActionBar header = new ActionBar(activity);
                    header.setOccupyStatusBar(false);
                    header.setBackButtonImage(R.drawable.ic_ab_back);
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    params.leftMargin = params.rightMargin = AndroidUtilities.dp(52);
                    header.addView(avatar, 0, params);
                    header.setupGlass(new BlurredBackgroundDrawableViewFactory(new GlassSourceColor()),
                            BlurredBackgroundProviderImpl.topPanelChatActivity(null));
                    header.setChatAvatarContainer(avatar);
                    widths[0] = glassWidth(header, canvas);
                    SimpleTextView subtitle = (SimpleTextView) avatar.getSubtitleTextView();
                    String idle = subtitle.getText().toString();
                    MessagesController controller = MessagesController.getInstance(0);
                    assertNull(controller.printingStrings.get(-group.id));
                    assertNull(controller.printingStringsTypes.get(-group.id));
                    LongSparseArray<CharSequence> text = new LongSparseArray<>();
                    LongSparseArray<Integer> type = new LongSparseArray<>();
                    text.put(0, "Sample member is typing...");
                    type.put(0, 0);
                    controller.printingStrings.put(-group.id, text);
                    controller.printingStringsTypes.put(-group.id, type);
                    try {
                        avatar.updateSubtitle(true);
                        widths[1] = glassWidth(header, canvas);
                        float content = avatar.getContentTextWidth();
                        instrumentation.checkpoint("typing centered=" + centered + " idle=" + widths[0]
                                + " typing=" + widths[1] + " textAndDrawables=" + content);
                        assertEquals("Sample member is typing", subtitle.getText().toString());
                        assertTrue(widths[1] > widths[0]);
                        assertTrue(widths[1] >= content);
                    } finally {
                        controller.printingStrings.remove(-group.id);
                        controller.printingStringsTypes.remove(-group.id);
                        avatar.updateSubtitle(true);
                    }
                    widths[2] = glassWidth(header, canvas);
                    assertEquals(idle, subtitle.getText().toString());
                    return header;
                });
                long deadline = SystemClock.uptimeMillis() + 650;
                awaitStableFrames("typing background contracted", () -> SystemClock.uptimeMillis() >= deadline);
                int restored = onUi(() -> glassWidth(bar, canvas));
                instrumentation.checkpoint("typing centered=" + centered + " startOfReturn=" + widths[2] + " restored=" + restored);
                assertEquals(widths[0], restored);
            }
        } finally {
            onUi(() -> { adaptive.changed(saved); image.recycle(); return null; });
        }
    }

    @Test
    public void editOwnTagRequiresAnEligibleMemberAndGroup() throws Exception {
        onUi(() -> {
            ProfileActivity profile = new ProfileActivity(new Bundle());
            Method eligible = ProfileActivity.class.getDeclaredMethod("canEditOwnTag", TLRPC.Chat.class);
            eligible.setAccessible(true);
            TLRPC.Chat chat = new TLRPC.TL_channel();
            chat.megagroup = true;
            assertTrue((boolean) eligible.invoke(profile, chat));
            chat.left = true;
            assertFalse((boolean) eligible.invoke(profile, chat));
            chat.left = false;
            chat.megagroup = false;
            assertFalse((boolean) eligible.invoke(profile, chat));
            return null;
        });
    }

    private static MessageObject topicMessage(int messageId, int topicId) {
        TLRPC.TL_message message = new TLRPC.TL_message();
        message.id = messageId;
        message.message = "message " + messageId;
        message.peer_id = message.from_id = peer(900041);
        message.unread = true;
        message.reply_to = new TLRPC.TL_messageReplyHeader();
        message.reply_to.forum_topic = true;
        message.reply_to.reply_to_top_id = topicId;
        return new MessageObject(0, message, false, false);
    }

    @Test
    public void chatHeaderKeepsKnownNamesAndRefreshesWhenTheContactIndexArrives() throws Exception {
        onUi(() -> {
            ChatActivity chat = headerOnlyChat();
            TLRPC.User user = new TLRPC.TL_user();
            user.id = 900051;
            user.first_name = "Fixture";
            user.phone = "12025550147";
            user.contact = true;
            chat.currentUser = user;
            field(ChatActivity.class, "dialog_id").setLong(chat, user.id);
            chat.avatarContainer = new ChatAvatarContainer(activity, chat, false);
            assertNull(chat.avatarContainer.getSharedMediaPreloader());
            ContactsController contacts = ContactsController.getInstance(0);
            Field loading = field(ContactsController.class, "loadingContacts");
            boolean before = loading.getBoolean(contacts);
            TLRPC.TL_contact entry = new TLRPC.TL_contact();
            entry.user_id = user.id;
            assertFalse(contacts.contactsDict.containsKey(user.id));
            try {
                loading.setBoolean(contacts, false);
                chat.updateTitle(false);
                assertEquals("Fixture", chat.avatarContainer.getTitleTextView().getText().toString());
                user.contact = false;
                chat.updateTitle(false);
                String number = chat.avatarContainer.getTitleTextView().getText().toString();
                assertEquals(user.phone, number.replaceAll("[^0-9]", ""));
                contacts.contactsDict.put(user.id, entry);
                chat.didReceivedNotification(NotificationCenter.contactsDidLoad, 0);
                assertEquals("Fixture", chat.avatarContainer.getTitleTextView().getText().toString());
            } finally {
                contacts.contactsDict.remove(user.id);
                loading.setBoolean(contacts, before);
            }
            return null;
        });
    }

    @Test
    public void combinedForumListIsolatesReadsDuringTopicSwitches() throws Exception {
        onUi(() -> {
            ChatActivity chat = new ChatActivity(new Bundle());
            chat.currentUser = new TLRPC.TL_user();
            chat.currentUser.bot = chat.currentUser.bot_forum_view = true;
            chat.currentUser.id = 900041;
            field(ChatActivity.class, "dialog_id").setLong(chat, 900041);
            MessageObject first = topicMessage(91, 11);
            MessageObject other = topicMessage(92, 12);
            chat.messages.add(other);
            chat.messages.add(first);
            chat.didReceivedNotification(NotificationCenter.threadMessagesRead, 0, 900041L, 11, 150, 0);
            assertFalse(first.isUnread());
            assertTrue(other.isUnread());
            assertEquals(0, field(ChatActivity.class, "threadMaxInboxReadId").getInt(chat));
            field(ChatActivity.class, "threadMessageId").setLong(chat, 13);
            field(ChatActivity.class, "clearOnLoad").setBoolean(chat, true);
            chat.didReceivedNotification(NotificationCenter.threadMessagesRead, 0, 900041L, 13, 160, 0);
            assertTrue(other.isUnread());
            assertEquals(160, field(ChatActivity.class, "threadMaxInboxReadId").getInt(chat));
            return null;
        });
    }

    @Test
    public void multiSelectSnapshotIncludesBothHistoryBuckets() throws Exception {
        onUi(() -> {
            ChatActivity chat = new ChatActivity(new Bundle());
            ArrayList<MessageObject> expected = new ArrayList<>();
            for (int bucket : new int[]{1, 0}) {
                for (int id : new int[]{41, 44, 47}) {
                    MessageObject item = topicMessage(id, 11);
                    chat.selectedMessagesIds[bucket].put(id, item);
                    expected.add(item);
                }
            }
            Method snapshot = ChatActivity.class.getDeclaredMethod("getSelectedMessages1");
            snapshot.setAccessible(true);
            Object selected = snapshot.invoke(chat);
            chat.selectedMessagesIds[0].clear();
            chat.selectedMessagesIds[1].clear();
            assertEquals(expected, selected);
            return null;
        });
    }

    @Test
    public void skippedItemsAreNotTerminalForwardingFailures() throws Exception {
        onUi(() -> {
            ArrayList<String> events = new ArrayList<>();
            SendMessagesHelper.ForwardFeedback feedback = new SendMessagesHelper.ForwardFeedback() {
                @Override public void run(Integer error, String reason) { events.add("failure"); }
                @Override public void onSkipped(String reason) { events.add(reason); }
            };
            Method report = SendMessagesHelper.class.getDeclaredMethod("reportForwardResult", Utilities.Callback2.class, boolean.class, String.class);
            report.setAccessible(true);
            SendMessagesHelper helper = SendMessagesHelper.getInstance(0);
            report.invoke(helper, feedback, true, null);
            report.invoke(helper, (Utilities.Callback2<Integer, String>) (error, reason) -> events.add("cleanup"), true, "partial");
            report.invoke(helper, feedback, true, "partial");
            assertEquals(Collections.singletonList("partial"), events);
            return null;
        });
    }

    private static TL_update.TL_updateReadHistoryInbox read(long did, int topic, int max) {
        TL_update.TL_updateReadHistoryInbox update = new TL_update.TL_updateReadHistoryInbox();
        update.peer = peer(did);
        update.flags = topic == 0 ? 0 : TLObject.FLAG_1;
        update.top_msg_id = topic;
        update.max_id = max;
        return update;
    }

    private static MessageObject pinNotice(TLRPC.Chat group, int id) {
        TLRPC.TL_messageService msg = new TLRPC.TL_messageService();
        msg.id = id;
        msg.peer_id = new TLRPC.TL_peerChannel();
        msg.peer_id.channel_id = group.id;
        msg.dialog_id = -group.id;
        msg.from_id = peer(900062);
        msg.date = ConnectionsManager.getInstance(0).getCurrentTime();
        msg.action = new TLRPC.TL_messageActionPinMessage();
        msg.reply_to = new TLRPC.TL_messageReplyHeader();
        msg.reply_to.reply_to_msg_id = 60;
        MessageObject notice = new MessageObject(0, msg, false, false);
        TLRPC.User author = new TLRPC.TL_user();
        author.id = 900062;
        author.first_name = "Fixture";
        notice.generatePinMessageText(author, group);
        return notice;
    }

    private static BaseFragment blankPage() {
        return new BaseFragment() {
            @Override public View createView(Context context) {
                return fragmentView = new FrameLayout(context);
            }
        };
    }

    @Test
    public void alternateSplashThemesMatchTheirLauncherIconsInDayAndNightMode() throws Exception {
        onUi(() -> {
            PackageManager pm = activity.getPackageManager();
            for (int night : new int[]{Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES}) {
                Configuration config = new Configuration(activity.getResources().getConfiguration());
                config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night;
                Resources res = activity.createConfigurationContext(config).getResources();
                for (LauncherIcon icon : LauncherIcon.values()) {
                    if (icon == LauncherIcon.BRAND) {
                        assertEquals(0, icon.splashTheme());
                        continue;
                    }
                    ActivityInfo alias = pm.getActivityInfo(icon.getComponentName(activity), PackageManager.MATCH_DISABLED_COMPONENTS);
                    Resources.Theme theme = res.newTheme();
                    theme.applyStyle(icon.splashTheme(), true);
                    TypedValue value = new TypedValue();
                    assertTrue(theme.resolveAttribute(android.R.attr.windowSplashScreenAnimatedIcon, value, true));
                    assertEquals(icon.key, res.getResourceEntryName(alias.icon).replaceFirst("_round$", ""), res.getResourceEntryName(value.resourceId));
                }
            }
            assertTrue(LauncherIconController.isEnabled(LauncherIcon.BRAND));
            try {
                for (LauncherIcon choice : new LauncherIcon[]{LauncherIcon.COURIER, LauncherIcon.BRAND}) {
                    LauncherIconController.setIcon(choice);
                    for (LauncherIcon icon : LauncherIcon.values()) {
                        assertEquals(icon.key, choice == icon, LauncherIconController.isEnabled(icon));
                    }
                    assertNull(field(LauncherIconController.class, "pendingSplashIcon").get(null));
                    instrumentation.checkpoint("launcher=" + choice + " theme=" + (choice == LauncherIcon.BRAND
                            ? "manifest" : activity.getResources().getResourceEntryName(choice.splashTheme())));
                }
            } finally {
                if (!LauncherIconController.isEnabled(LauncherIcon.BRAND)) LauncherIconController.setIcon(LauncherIcon.BRAND);
            }
            return null;
        });
    }

    private static INavigationLayout attachStack(BaseFragment page) {
        INavigationLayout stack = INavigationLayout.newLayout(activity, false);
        stack.setFragmentStack(new ArrayList<>());
        activity.addContentView(stack.getView(), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        try {
            assertTrue(stack.addFragmentToStack(page));
            return stack;
        } catch (RuntimeException | Error error) {
            removeStack(stack);
            throw error;
        }
    }

    private static void removeStack(INavigationLayout stack) {
        try {
            stack.removeAllFragments();
        } finally {
            AndroidUtilities.removeFromParent(stack.getView());
        }
    }

    @Test
    public void changingThemeWhileMovingBetweenTabsKeepsTheIncomingPageAttached() throws Exception {
        BaseFragment[] pages = new BaseFragment[3];
        ViewPagerActivity tabs = onUi(() -> new ViewPagerActivity() {
            @Override protected int getStartPosition() { return 0; }
            @Override protected int getFragmentsCount() { return pages.length; }
            @Override protected BaseFragment createBaseFragmentAt(int position) { return pages[position] = blankPage(); }
        });
        INavigationLayout stack = onUi(() -> attachStack(tabs));
        try {
            awaitStableFrames("first tab laid out", () -> tabs.viewPager.getWidth() > 0 && pages[0].fragmentView.isShown());
            onUi(() -> {
                assertTrue(tabs.viewPager.scrollToPosition(1));
                return null;
            });
            awaitStableFrames("normal tab change", () -> tabs.viewPager.getCurrentPosition() == 1);
            View target = onUi(() -> {
                assertTrue(pages[1].fragmentView.isShown());
                assertTrue(tabs.viewPager.scrollToPosition(2));
                assertEquals(1, tabs.viewPager.getCurrentPosition());
                View incoming = pages[2].fragmentView;
                assertNotNull(incoming);
                assertEquals(tabs.viewPager.getViewPages()[1], incoming.getParent());
                tabs.clearAllHiddenFragments();
                instrumentation.checkpoint("tabs current=1 next=2 after clear: hidden=" + (pages[0].fragmentView != null)
                        + " outgoing=" + (pages[1].fragmentView != null) + " incoming=" + (pages[2].fragmentView != null));
                assertNull(pages[0].fragmentView);
                assertNotNull(pages[1].fragmentView);
                return incoming;
            });
            awaitStableFrames("setting tab selected", () -> tabs.viewPager.getCurrentPosition() == 2);
            onUi(() -> {
                assertEquals(pages[2], tabs.getCurrentVisibleFragment());
                instrumentation.checkpoint("tabs selected=2 target attached=" + target.isAttachedToWindow()
                        + " visible=" + target.isShown() + " root=" + (pages[2].getFragmentView() != null));
                assertEquals(target, pages[2].getFragmentView());
                assertEquals(tabs.viewPager.getCurrentView(), target.getParent());
                assertTrue(target.isShown());
                tabs.clearAllHiddenFragments();
                assertNull(pages[1].fragmentView);
                assertEquals(target, pages[2].getFragmentView());
                return null;
            });
        } finally {
            onUi(() -> { removeStack(stack); return null; });
        }
    }

    private static TLRPC.TL_message revision(long dialog, String body, boolean edited) {
        TLRPC.TL_message message = new TLRPC.TL_message();
        message.id = 84;
        message.dialog_id = dialog;
        message.from_id = message.peer_id = peer(dialog);
        message.date = 1700000000;
        message.message = body;
        if (edited) {
            message.flags |= TLRPC.MESSAGE_FLAG_EDITED;
            message.edit_date = message.date + 3600;
        }
        return message;
    }

    @Test
    public void archiveInjectionDistinguishesMissingRowsFromLiveDuplicates() {
        long dialog = 900183;
        long user = UserConfig.getInstance(0).getClientUserId();
        assertEquals(0L, user);
        var dao = AyuData.getDeletedMessageDao();
        AyuMessagesController archive = AyuMessagesController.getInstance();
        assertEquals(0, archive.getDeletedCount(user, dialog, 0, ""));
        try {
            for (int id : new int[]{41, 42}) {
                DeletedMessage row = new DeletedMessage();
                row.userId = user;
                row.dialogId = row.fromId = row.peerId = dialog;
                row.messageId = id;
                row.text = "Synthetic " + id;
                row.date = 1700000000 + id;
                row.entityCreateDate = row.date + 600;
                assertTrue(dao.insert(row) > 0);
            }
            assertEquals(2, archive.getDeletedCount(user, dialog, 0, ""));
            for (boolean cache : new boolean[]{false, true}) {
                for (int supplied : new int[]{0, 1, 2}) {
                    TLRPC.TL_messages_messages response = new TLRPC.TL_messages_messages();
                    for (int id = 40 + supplied; id >= 41; id--) {
                        TLRPC.TL_message existing = revision(dialog, "Synthetic " + id, false);
                        existing.id = id;
                        existing.date += id;
                        response.messages.add(existing);
                    }
                    AyuHistoryHook.doHookSync(0, response, new LongSparseArray<>(), new LongSparseArray<>(),
                            dialog, 0, MessagesController.LOAD_BACKWARD, 20, 0, 0, cache, false, 0, false);
                    ArrayList<Integer> marked = new ArrayList<>();
                    assertEquals(cache && supplied == 0 ? 0 : 2, response.messages.size());
                    for (int i = 0; i < response.messages.size(); i++) {
                        TLRPC.Message row = response.messages.get(i);
                        assertEquals(42 - i, row.id);
                        assertEquals("Synthetic " + row.id, row.message);
                        boolean deleted = new MessageObject(0, row, false, false).isAyuDeleted();
                        if (deleted) {
                            marked.add(row.id);
                            assertEquals(row.date + 600, row.ayuDeleteDate);
                        }
                        if (row.id > 40 + supplied) assertTrue("injected archive row", deleted);
                        else if (!cache) assertFalse("a live server row takes precedence", deleted);
                    }
                    instrumentation.checkpoint("archive cache=" + cache + " supplied=" + supplied
                            + " rows=" + response.messages.size() + " marked=" + marked);
                }
            }
        } finally {
            dao.delete(user, dialog, 41);
            dao.delete(user, dialog, 42);
        }
    }

    @Test
    public void editDateIsInformationalAndTheHistoryActionOpensTheSavedRevision() throws Exception {
        long did = 900084;
        TLRPC.TL_message first = revision(did, "First local version", false);
        TLRPC.TL_message second = revision(did, "Updated version", true);
        AyuMessagesController controller = AyuMessagesController.getInstance();
        long user = UserConfig.getInstance(0).getClientUserId();
        NotificationCenter center = NotificationCenter.getInstance(0);
        CountDownLatch stored = new CountDownLatch(1);
        NotificationCenter.NotificationCenterDelegate observer = (event, account, args) -> {
            if (Arrays.equals(args, new Object[]{did, first.id})) stored.countDown();
        };
        boolean enabled = NaConfig.INSTANCE.getEnableSaveEditsHistory().Bool();
        instrumentation.runOnMainSync(() -> center.addObserver(observer, AyuConstants.MESSAGE_EDITED_NOTIFICATION));
        INavigationLayout stack = null;
        try {
            assertFalse(controller.hasAnyRevisions(user, did, first.id));
            assertFalse(AyuMessagesController.shouldSaveEdit(first, revision(did, first.message, true), true));
            assertTrue(AyuMessagesController.shouldSaveEdit(first, second, true));
            NaConfig.INSTANCE.getEnableSaveEditsHistory().setConfigBool(false);
            assertFalse(AyuSavePreferences.saveEditedMessageFor(0, did, did));
            NaConfig.INSTANCE.getEnableSaveEditsHistory().setConfigBool(true);
            assertTrue(AyuSavePreferences.saveEditedMessageFor(0, did, did));
            controller.onMessageEdited(new AyuSavePreferences(first, 0), second);
            assertTrue("local edit notification", stored.await(12, TimeUnit.SECONDS));
            assertTrue(controller.hasAnyRevisions(user, did, first.id));
            assertFalse(controller.hasAnyRevisions(user, did + 1, first.id));
            assertFalse(controller.hasAnyRevisions(user, did, first.id + 1));
            assertFalse(controller.hasAnyRevisions(user + 1, did, first.id));
            assertEquals(1, controller.getRevisions(user, did, first.id).size());
            assertEquals(first.message, controller.getRevisions(user, did, first.id).get(0).text);
            instrumentation.checkpoint("history stored=1 same id in another dialog=0 unchanged content skipped");
            stack = onUi(() -> attachStack(blankPage()));
            INavigationLayout nav = stack;
            RecyclerView list = onUi(() -> {
                Theme.createChatResources(activity, false);
                MessageObject current = new MessageObject(0, second, true, false);
                assertTrue(current.isEdited());
                MessagePrivateSeenView date = new MessagePrivateSeenView(activity, MessagePrivateSeenView.TYPE_EDIT, current, () -> {}, null);
                assertFalse(date.hasOnClickListeners());
                assertFalse(date.performClick());
                ChatActivity chat = new ChatActivity(new Bundle());
                chat.setParentLayout(nav);
                try {
                    field(ChatActivity.class, "selectedObject").set(chat, current);
                    chat.processSelectedOption(AyuConstants.OPTION_HISTORY);
                } finally {
                    chat.setParentLayout(null);
                }
                assertTrue(nav.getLastFragment() instanceof AyuMessageHistory);
                return (RecyclerView) field(AyuMessageHistory.class, "listView").get(nav.getLastFragment());
            });
            awaitStableFrames("revision row attached", () -> !nav.isTransitionAnimationInProgress()
                    && list.isShown() && list.getChildCount() == 1 && list.getChildAt(0).getHeight() > 0);
            onUi(() -> {
                assertEquals(1, list.getAdapter().getItemCount());
                ChatMessageCell cell = (ChatMessageCell) list.getChildAt(0);
                assertEquals(first.message, cell.getMessageObject().messageOwner.message);
                assertEquals("Updated version", second.message);
                instrumentation.checkpoint("history date click=false option=history rows=1 previous text visible");
                return null;
            });
        } finally {
            INavigationLayout nav = stack;
            instrumentation.runOnMainSync(() -> {
                center.removeObserver(observer, AyuConstants.MESSAGE_EDITED_NOTIFICATION);
                NaConfig.INSTANCE.getEnableSaveEditsHistory().setConfigBool(enabled);
                if (nav != null) removeStack(nav);
            });
        }
    }

    @Test
    public void editedTimestampRespectsTheIconSettingForBothDatePolicies() throws Exception {
        onUi(() -> {
            Theme.createChatResources(activity, false);
            MessageObject edited = new MessageObject(0, revision(900085, "Updated", true), true, false);
            Method timestamp = ChatMessageCell.class.getDeclaredMethod("timestampString", MessageObject.class, MessageObject.class,
                    boolean.class, boolean.class, boolean.class, boolean.class, int.class, int.class);
            timestamp.setAccessible(true);
            var primary = AppGlobalConfig.getInstance(0).messagePrimaryEditedDate;
            Field policy = field(primary.getClass(), "value");
            boolean originalPolicy = primary.get();
            boolean originalIcon = NaConfig.INSTANCE.getUseEditedIcon().Bool();
            ArrayList<String> mismatches = new ArrayList<>();
            try {
                for (boolean byEditDate : new boolean[]{false, true}) {
                    policy.setBoolean(primary, byEditDate);
                    assertEquals(byEditDate, primary.get());
                    MessagePrivateSeenView date = new MessagePrivateSeenView(activity, MessagePrivateSeenView.TYPE_EDIT, edited, () -> {}, null);
                    TextView value = (TextView) field(MessagePrivateSeenView.class, "valueTextView").get(date);
                    assertEquals(byEditDate ? LocaleController.formatPmSentDate(edited.messageOwner.date)
                            : LocaleController.formatPmEditedDate(edited.messageOwner.edit_date), value.getText().toString());
                    for (boolean icon : new boolean[]{false, true}) {
                        NaConfig.INSTANCE.getUseEditedIcon().setConfigBool(icon);
                        Spanned text = (Spanned) timestamp.invoke(null, edited, edited, true, false, false, false, 0, edited.messageOwner.edit_date);
                        int spans = text.getSpans(0, text.length(), ColoredImageSpan.class).length;
                        boolean containsEditLabel = text.toString().contains(LocaleController.getString(R.string.EditedMessage));
                        String data = "primaryEditDate=" + byEditDate + " icon=" + icon + " spans=" + spans + " label=" + containsEditLabel;
                        instrumentation.checkpoint(data);
                        if (spans != (icon ? 1 : 0) || icon && containsEditLabel) mismatches.add(data);
                        if (byEditDate) {
                            int now = (int) (System.currentTimeMillis() / 1000L);
                            String sent = LocaleController.getInstance().getFormatterDay().format(edited.messageOwner.date * 1000L);
                            for (int when : new int[]{now, now - 86400, now - 10 * 86400, edited.messageOwner.edit_date}) {
                                String expected = icon ? LocaleController.formatDateAudio(when, true) : LocaleController.formatPmEditedDate(when);
                                assertFalse(expected.equals("LOC_ERR"));
                                Spanned regular = (Spanned) timestamp.invoke(null, edited, edited, true, false, false, false, 0, when);
                                Spanned deleted = (Spanned) timestamp.invoke(null, edited, edited, true, true, false, false, 0, when);
                                Spanned unedited = (Spanned) timestamp.invoke(null, edited, edited, false, true, false, false, 0, when);
                                assertTrue(regular.toString().endsWith(expected + "  " + sent));
                                assertTrue(deleted.toString().endsWith("  " + regular));
                                int deletionSpans = unedited.getSpans(0, unedited.length(), ColoredImageSpan.class).length;
                                assertEquals(deletionSpans + (icon ? 1 : 0), deleted.getSpans(0, deleted.length(), ColoredImageSpan.class).length);
                            }
                            instrumentation.checkpoint("edit date icon=" + icon + " dates=4 regular+deleted sent time retained");
                        }
                    }
                }
                assertTrue(mismatches.toString(), mismatches.isEmpty());
            } finally {
                policy.setBoolean(primary, originalPolicy);
                NaConfig.INSTANCE.getUseEditedIcon().setConfigBool(originalIcon);
            }
            return null;
        });
    }

    private static MessageObject article(String body, boolean edited) {
        TLRPC.TL_message message = new TLRPC.TL_message();
        message.id = 72;
        message.out = true;
        message.from_id = peer(900071);
        message.peer_id = peer(900072);
        message.message = "";
        message.date = 1700000000;
        if (edited) {
            message.flags |= TLRPC.MESSAGE_FLAG_EDITED;
            message.edit_date = message.date + 20;
        }
        message.flags2 |= TLObject.FLAG_13;
        message.rich_message = new TL_iv.RichMessage();
        for (TL_iv.PageBlock block : new TL_iv.PageBlock[]{new TL_iv.pageBlockTitle(), new TL_iv.pageBlockParagraph()}) {
            TL_iv.textPlain text = new TL_iv.textPlain();
            text.text = block instanceof TL_iv.pageBlockTitle ? "Heading" : body;
            block.text = text;
            message.rich_message.blocks.add(block);
        }
        return new MessageObject(0, message, true, false);
    }

    private static RichTextCell articleParagraph(RichEditorListView list) {
        for (int i = 0; i < list.getChildCount(); i++) {
            if (list.getChildAt(i) instanceof RichTextCell cell && cell.getRow() != null
                    && cell.getRow().block instanceof TL_iv.pageBlockParagraph) return cell;
        }
        return null;
    }

    @Test
    public void reeditingAnArticleKeepsUncommittedTextLocalAndSurvivesMessageRebind() throws Exception {
        int[] drawings = {0};
        ChatMessageCell row = onUi(() -> {
            Theme.createChatResources(activity, false);
            ChatMessageCell cell = new ChatMessageCell(activity, 0) {
                @Override protected void onDraw(Canvas canvas) {
                    super.onDraw(canvas);
                    drawings[0]++;
                }
            };
            cell.setDelegate(new ChatMessageCell.ChatMessageCellDelegate() {});
            cell.setFullyDraw(true);
            cell.setMessageObject(article("First", false), null, false, false, false);
            activity.addContentView(cell, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return cell;
        });
        INavigationLayout stack = null;
        try {
            awaitStableFrames("article rendered", () -> drawings[0] > 0 && row.isCellAttachedToWindow());
            stack = onUi(() -> attachStack(blankPage()));
            INavigationLayout nav = stack;
            String original = "First";
            ArrayList<String> unexpectedChanges = new ArrayList<>();
            for (String edited : new String[]{"Second", "Third"}) {
                MessageObject current = onUi(row::getMessageObject);
                RichEditor editor = onUi(() -> {
                    assertEquals(MessageObject.TYPE_ARTICLE, current.type);
                    assertTrue(current.richLayout.isAttached());
                    RichEditor screen = new RichEditor(current.messageOwner.rich_message).setEditing(current);
                    assertTrue(nav.presentFragment(screen));
                    return screen;
                });
                RichEditorListView list = onUi(() -> (RichEditorListView) field(RichEditor.class, "listView").get(editor));
                awaitStableFrames("visible editor paragraph", () -> !nav.isTransitionAnimationInProgress() && articleParagraph(list) != null);
                String previous = original;
                int frame = onUi(() -> {
                    RichTextCell body = articleParagraph(list);
                    assertEquals(previous, body.getEditText().getText().toString());
                    body.getEditText().setText(edited);
                    String beforeCommit = RichTextStyle.plainOf(current.messageOwner.rich_message.blocks.get(1).text);
                    instrumentation.checkpoint("article before commit: same block=" + (body.getRow().block == current.messageOwner.rich_message.blocks.get(1))
                            + " source=" + beforeCommit + " expected=" + previous);
                    if (!previous.equals(beforeCommit)) unexpectedChanges.add(previous + " -> " + beforeCommit);
                    Method build = RichEditorListView.class.getDeclaredMethod("buildDraftRichMessage");
                    build.setAccessible(true);
                    TL_iv.RichMessage draft = (TL_iv.RichMessage) build.invoke(list);
                    assertNotNull(draft);
                    assertEquals(edited, RichTextStyle.plainOf(draft.blocks.get(1).text));
                    // Replay local binding and a same-id replacement, never dispatch an edit request.
                    current.messageOwner.rich_message = draft;
                    current.messageOwner.send_state = MessageObject.MESSAGE_SEND_STATE_EDITING;
                    row.setMessageObject(current, null, false, false, false);
                    assertTrue(current.isEditing());
                    var observers = (ConcurrentHashMap<?, ?>) field(DownloadController.class, "observersByTag").get(DownloadController.getInstance(0));
                    assertFalse(observers.containsKey(row.getObserverTag()));
                    instrumentation.checkpoint("article editing: no file observer registered");
                    editor.finishFragment();
                    row.invalidate();
                    return drawings[0];
                });
                if (edited.equals("Third")) {
                    awaitStableFrames("editing frame after return", () -> nav.getLastFragment() != editor
                            && !nav.isTransitionAnimationInProgress() && drawings[0] > frame);
                }
                int rebound = onUi(() -> {
                    instrumentation.checkpoint("article replacement during transition=" + nav.isTransitionAnimationInProgress()
                            + " editing frames=" + (drawings[0] - frame));
                    row.setMessageObject(article(edited, true), null, false, false, false);
                    row.invalidate();
                    return drawings[0];
                });
                awaitStableFrames("article rebound", () -> editor.isFinished && drawings[0] > rebound && row.getMessageObject() != current);
                onUi(() -> {
                    assertTrue(row.getMessageObject().richLayout.isAttached());
                    assertEquals(edited, RichTextStyle.plainOf(row.getMessageObject().richLayout.richMessage.blocks.get(1).text));
                    instrumentation.checkpoint("article rebound after " + edited + ", precommit changes=" + unexpectedChanges.size());
                    return null;
                });
                original = edited;
            }
            long deadline = SystemClock.uptimeMillis() + 1200;
            awaitStableFrames("editor teardown", () -> SystemClock.uptimeMillis() >= deadline && row.isAttachedToWindow());
            assertTrue("Source changed before commit: " + unexpectedChanges, unexpectedChanges.isEmpty());
        } finally {
            INavigationLayout nav = stack;
            onUi(() -> {
                if (nav != null) removeStack(nav);
                AndroidUtilities.removeFromParent(row);
                return null;
            });
        }
    }

    @Test
    public void pinNoticeTogglesOnlyWithDeleteRightsAndDoesNotSelectTheOriginal() throws Exception {
        onUi(() -> {
            Theme.createChatResources(activity, false);
            ChatActivity chat = new ChatActivity(new Bundle());
            TLRPC.Chat group = chat.currentChat = new TLRPC.TL_channel();
            group.megagroup = true;
            group.id = 900061;
            group.admin_rights = new TLRPC.TL_chatAdminRights();
            field(ChatActivity.class, "dialog_id").setLong(chat, -group.id);
            ActionBar bar = new ActionBar(activity);
            field(BaseFragment.class, "actionBar").set(chat, bar);
            bar.createActionMode();
            bar.showActionMode(false);
            assertTrue(bar.isActionModeShowed());
            chat.selectedMessagesIds[0].put(59, topicMessage(59, 0));
            ChatActionCell cell = new ChatActionCell(activity);
            MessageObject notice = pinNotice(group, 61);
            cell.setMessageObject(notice);
            Method refresh = ChatActivity.class.getDeclaredMethod("updatePinSelection", ChatActionCell.class);
            refresh.setAccessible(true);
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            chat.onItemClickListener.onItemClick(cell, 1, 0f, 0f);
            assertEquals(1, chat.selectedMessagesIds[0].size());
            group.admin_rights.delete_messages = true;
            refresh.invoke(chat, cell);
            assertTrue(cell.createAccessibilityNodeInfo().isCheckable());
            chat.onItemClickListener.onItemClick(cell, 1, 0f, 0f);
            refresh.invoke(chat, cell);
            assertEquals(2, chat.selectedMessagesIds[0].size());
            assertEquals(notice, chat.selectedMessagesIds[0].get(61));
            assertNull(chat.selectedMessagesIds[0].get(60));
            assertTrue(cell.createAccessibilityNodeInfo().isChecked());
            assertEquals(1, field(ChatActivity.class, "cantForwardMessagesCount").getInt(chat));
            assertEquals(0, field(ChatActivity.class, "cantDeleteMessagesCount").getInt(chat));
            chat.onItemClickListener.onItemClick(cell, 1, 0f, 0f);
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isChecked());
            assertEquals(1, chat.selectedMessagesIds[0].size());
            group.left = true;
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            group.left = false;
            field(ChatActivity.class, "reportTitle").set(chat, "report");
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            field(ChatActivity.class, "reportTitle").set(chat, null);
            refresh.invoke(chat, cell);
            assertTrue(cell.createAccessibilityNodeInfo().isCheckable());
            cell.setMessageObject(pinNotice(group, 1));
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            MessageObject otherAction = pinNotice(group, 63);
            otherAction.messageOwner.action = new TLRPC.TL_messageActionChatEditTitle();
            cell.setMessageObject(otherAction);
            refresh.invoke(chat, cell);
            assertFalse(cell.createAccessibilityNodeInfo().isCheckable());
            return null;
        });
    }

    @Test
    public void longPressOnPinAuthorIsNotAlsoAShortTap() throws Exception {
        CountDownLatch longPress = new CountDownLatch(1);
        ArrayList<Long> profiles = new ArrayList<>();
        ChatActionCell cell = onUi(() -> {
            Theme.createChatResources(activity, false);
            TLRPC.Chat group = new TLRPC.TL_channel();
            group.megagroup = true;
            group.id = 900061;
            MessageObject notice = pinNotice(group, 61);
            SpannableString text = new SpannableString("Fixture pinned a message");
            text.setSpan(new URLSpan("900062"), 0, 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            notice.messageText = text;
            ChatActionCell row = new ChatActionCell(activity);
            row.setDelegate(new ChatActionCell.ChatActionCellDelegate() {
                @Override public boolean didLongPress(ChatActionCell row, float x, float y) {
                    longPress.countDown();
                    return true;
                }
                @Override public void needOpenUserProfile(long uid) { profiles.add(uid); }
            });
            row.setMessageObject(notice);
            activity.addContentView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return row;
        });
        try {
            awaitStableFrames("pin notice attached", () -> cell.isAttachedToWindow() && cell.getHeight() > 0);
            onUi(() -> {
                assertTrue(cell.isAttachedToWindow());
                assertTrue(touchPinAuthor(cell, MotionEvent.ACTION_DOWN));
                return null;
            });
            assertTrue(longPress.await(5, TimeUnit.SECONDS));
            onUi(() -> {
                touchPinAuthor(cell, MotionEvent.ACTION_UP);
                assertTrue(profiles.isEmpty());
                assertTrue(touchPinAuthor(cell, MotionEvent.ACTION_DOWN));
                touchPinAuthor(cell, MotionEvent.ACTION_UP);
                assertEquals(Collections.singletonList(900062L), profiles);
                cell.setPinSelection(true, false);
                assertFalse(touchPinAuthor(cell, MotionEvent.ACTION_DOWN));
                return null;
            });
        } finally {
            onUi(() -> {
                if (cell.getParent() instanceof ViewGroup parent) parent.removeView(cell);
                return null;
            });
        }
    }

    private static boolean touchPinAuthor(ChatActionCell cell, int action) throws Exception {
        Layout text = (Layout) field(ChatActionCell.class, "textLayout").get(cell);
        float x = field(ChatActionCell.class, "textXLeft").getInt(cell) + text.getPrimaryHorizontal(3);
        float y = field(ChatActionCell.class, "textY").getInt(cell) + text.getLineBottom(0) * 0.5f;
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, y, 0);
        try { return cell.onTouchEvent(event); } finally { event.recycle(); }
    }

    private static void awaitStableFrames(String label, BooleanSupplier ready) throws Exception {
        CountDownLatch settled = new CountDownLatch(1);
        long deadline = SystemClock.uptimeMillis() + 10000;
        onUi(() -> {
            Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
                int frames;
                @Override public void doFrame(long time) {
                    if (SystemClock.uptimeMillis() > deadline) return;
                    frames = ready.getAsBoolean() ? frames + 1 : 0;
                    if (frames >= 4) settled.countDown();
                    else Choreographer.getInstance().postFrameCallback(this);
                }
            });
            return null;
        });
        assertTrue(label, settled.await(11, TimeUnit.SECONDS));
    }

    private static float[] sliderTextSizes(ViewGroup slider, int labelRow) {
        ViewGroup header = (ViewGroup) slider.getChildAt(0);
        ViewGroup labels = (ViewGroup) slider.getChildAt(labelRow);
        return new float[]{((TextView) header.getChildAt(0)).getTextSize(),
                ((TextView) labels.getChildAt(0)).getTextSize(), ((TextView) labels.getChildAt(1)).getTextSize()};
    }

    @Test
    public void stickerSizeAndAvatarSlidersUseConsistentTextSizesAtReducedScale() throws Exception {
        onUi(() -> {
            Theme.createChatResources(activity, false);
            NekoChatSettingsActivity chat = new NekoChatSettingsActivity();
            Class<?> type = Class.forName(NekoChatSettingsActivity.class.getName() + "$StickerSizeCell");
            var constructor = type.getDeclaredConstructor(NekoChatSettingsActivity.class, Context.class);
            constructor.setAccessible(true);
            for (float scale : new float[]{1f, 0.8f, 1.25f}) {
                Configuration config = new Configuration(activity.getResources().getConfiguration());
                config.fontScale = scale;
                Context context = activity.createConfigurationContext(config);
                AvatarCornersPreviewCell avatar = new AvatarCornersPreviewCell(context, null);
                float[] reference = sliderTextSizes((ViewGroup) avatar.getChildAt(0), 2);
                float[] sticker = sliderTextSizes((ViewGroup) constructor.newInstance(chat, context), 1);
                instrumentation.checkpoint("slider scale=" + scale + " appearance=" + Arrays.toString(reference) + " chat=" + Arrays.toString(sticker));
                for (int i = 0; i < reference.length; i++) {
                    if (scale <= 1f) assertEquals(reference[i], sticker[i], 0.5f);
                    else assertTrue("preserve enlarged text", sticker[i] > reference[i]);
                }
            }
            return null;
        });
    }

    @Test
    public void slowModeCountdownIsCenteredWithinTheSeparateInputButton() throws Exception {
        onUi(() -> {
            Class<?> type = Class.forName("org.telegram.ui.Components.ChatActivityEnterView$SlowModeBtn");
            var constructor = type.getDeclaredConstructor(Context.class);
            constructor.setAccessible(true);
            FrameLayout button = (FrameLayout) constructor.newInstance(activity);
            int width = AndroidUtilities.dp(74), height = AndroidUtilities.dp(44), pad = AndroidUtilities.dp(14);
            button.setPadding(pad, 0, pad, 0);
            Method premium = type.getDeclaredMethod("setPremiumMode", boolean.class);
            Method style = type.getDeclaredMethod("setIOSInputStyle", boolean.class);
            Method text = type.getDeclaredMethod("setText", CharSequence.class);
            Method size = type.getDeclaredMethod("setTextSize", int.class);
            Method gravity = type.getDeclaredMethod("setGravity", int.class);
            for (Method method : new Method[]{premium, style, text, size, gravity}) method.setAccessible(true);
            premium.invoke(button, true);
            size.invoke(button, 16);
            gravity.invoke(button, android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL);
            text.invoke(button, "0:05");
            button.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            button.layout(0, 0, width, height);
            for (boolean separate : new boolean[]{false, true}) {
                style.invoke(button, separate);
                Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                try {
                    button.draw(new Canvas(bitmap));
                    int left = 0, right = 0;
                    while (left < width && (bitmap.getPixel(left, height / 2) >>> 24) < 128) left++;
                    while (right < width && (bitmap.getPixel(width - 1 - right, height / 2) >>> 24) < 128) right++;
                    instrumentation.checkpoint("slow mode separate=" + separate + " width=" + width + " left=" + left + " right=" + right);
                    assertTrue(left + right < width / 2);
                    if (separate) {
                        assertTrue(left > 0 && right > 0);
                        assertTrue(Math.abs(left - right) <= AndroidUtilities.dp(1) + 1);
                    }
                } finally {
                    bitmap.recycle();
                }
            }
            return null;
        });
    }

    private static int[] tabPixels(View tab) throws Exception {
        Rect area = onUi(() -> {
            int[] pos = new int[2];
            tab.getLocationInWindow(pos);
            return new Rect(pos[0], pos[1], pos[0] + tab.getWidth(), pos[1] + tab.getHeight());
        });
        Bitmap pixels = Bitmap.createBitmap(area.width(), area.height(), Bitmap.Config.ARGB_8888);
        try {
            CompletableFuture<Integer> status = new CompletableFuture<>();
            PixelCopy.request(activity.getWindow(), area, pixels, status::complete, new Handler(activity.getMainLooper()));
            assertEquals(Integer.valueOf(PixelCopy.SUCCESS), status.get(5, TimeUnit.SECONDS));
            int[] sample = new int[pixels.getWidth() * pixels.getHeight()];
            pixels.getPixels(sample, 0, pixels.getWidth(), 0, 0, pixels.getWidth(), pixels.getHeight());
            return sample;
        } finally {
            pixels.recycle();
        }
    }

    @Test
    public void changingANonzeroTabCounterRepaintsWithoutAnUnrelatedInvalidation() throws Exception {
        int[] draws = {0};
        GlassTabView tab = onUi(() -> {
            GlassTabView view = new GlassTabView(activity) {
                @Override protected void dispatchDraw(Canvas canvas) {
                    super.dispatchDraw(canvas);
                    draws[0]++;
                }
            };
            view.setBackgroundColor(0xff343434);
            view.setCounter("1", false, false);
            activity.addContentView(view, new FrameLayout.LayoutParams(AndroidUtilities.dp(80), AndroidUtilities.dp(48), android.view.Gravity.CENTER));
            return view;
        });
        try {
            awaitStableFrames("initial tab counter", () -> tab.isShown() && draws[0] > 0);
            int[] initial = tabPixels(tab);
            CountDownLatch finished = new CountDownLatch(1);
            int start = onUi(() -> {
                var counter = (AnimatedTextView.AnimatedTextDrawable) field(GlassTabView.class, "counter").get(tab);
                counter.setOnAnimationFinishListener(finished::countDown);
                tab.setCounter("7", false, true);
                return draws[0];
            });
            assertTrue("counter animation finished", finished.await(6, TimeUnit.SECONDS));
            awaitStableFrames("settled counter", tab::isShown);
            int[] settled = tabPixels(tab);
            int end = onUi(() -> {
                tab.invalidate();
                return draws[0];
            });
            awaitStableFrames("forced redraw control", () -> draws[0] > end);
            int[] forced = tabPixels(tab);
            instrumentation.checkpoint("counter 1->7 draws=" + (end - start) + " unchanged=" + Arrays.equals(initial, settled)
                    + " stableAfterRedraw=" + Arrays.equals(settled, forced));
            assertFalse("control must distinguish 1 from 7", Arrays.equals(initial, forced));
            assertTrue("settled counter differs after explicit invalidation", Arrays.equals(settled, forced));
            int baseline = onUi(() -> {
                tab.setCounter("1", false, false);
                return draws[0];
            });
            awaitStableFrames("non-animated counter update", () -> draws[0] > baseline);
            assertTrue("immediate counter should restore 1", Arrays.equals(initial, tabPixels(tab)));
        } finally {
            onUi(() -> { AndroidUtilities.removeFromParent(tab); return null; });
        }
    }

    @Test
    public void stickerPreviewShowsTheSelectedShapeWithAnOpaqueControl() throws Exception {
        onUi(() -> {
            Theme.createChatResources(activity, false);
            int saved = NaConfig.INSTANCE.getStickerShape().Int();
            BaseFragment page = blankPage();
            INavigationLayout nav = attachStack(page);
            try {
                StickerSizePreviewMessagesCell preview = new StickerSizePreviewMessagesCell(activity, page);
                ((FrameLayout) page.getFragmentView()).addView(preview);
                StickerShapePreviewCell options = new StickerShapePreviewCell(activity, preview::invalidate);
                ChatMessageCell sticker = (ChatMessageCell) preview.getChildAt(0);
                assertTrue(sticker.isAttachedToWindow());
                assertTrue(sticker.getMessageObject().isAnyKindOfSticker());
                int side = AndroidUtilities.dp(120);
                Bitmap opaque = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
                opaque.eraseColor(0xff3399ff);
                ImageReceiver control = new ImageReceiver(sticker);
                control.setImageBitmap(opaque);
                int[] sampleCorners = new int[3], controlCorners = new int[3];
                int[] bottom = new int[3];
                for (int shape : new int[]{0, 1, 2}) {
                    assertTrue(options.getChildAt(shape).performClick());
                    assertEquals(shape, NaConfig.INSTANCE.getStickerShape().Int());
                    ImageReceiver sample = sticker.getPhotoImage();
                    int[] radii = sample.getRoundRadius().clone();
                    control.setRoundRadius(radii);
                    for (ImageReceiver image : new ImageReceiver[]{sample, control}) {
                        image.setImageCoords(0, 0, side, side);
                        Bitmap frame = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
                        try {
                            assertTrue(image.draw(new Canvas(frame)));
                            assertTrue((frame.getPixel(side / 2, side / 2) >>> 24) > 0);
                            (image == sample ? sampleCorners : controlCorners)[shape] = frame.getPixel(1, 1) >>> 24;
                            if (image == sample) {
                                int probe = side - 1 - AndroidUtilities.dp(3);
                                bottom[shape] = frame.getPixel(probe, probe) >>> 24;
                            }
                        } finally {
                            frame.recycle();
                        }
                    }
                    instrumentation.checkpoint("sticker shape=" + shape + " radii=" + Arrays.toString(radii)
                            + " corner=" + sampleCorners[shape] + " opaqueControl=" + controlCorners[shape] + " lowerInset=" + bottom[shape]);
                }
                assertEquals(255, controlCorners[0]);
                assertEquals(0, controlCorners[1]);
                assertTrue("the example must show the difference between square and rounded", sampleCorners[0] > sampleCorners[1]);
                assertTrue(Arrays.equals(sampleCorners, controlCorners));
                assertTrue("bubble and uniform rounding must differ at the lower edge", bottom[1] > bottom[2]);
            } finally {
                NaConfig.INSTANCE.getStickerShape().setConfigInt(saved);
                removeStack(nav);
            }
            return null;
        });
    }

    @Test
    public void connectionOverlayRestoresANonemptyTitleDuringAFolderTransition() throws Exception {
        BaseFragment page = onUi(CanaryRegressionTest::blankPage);
        INavigationLayout stack = onUi(() -> attachStack(page));
        ConfigItem useName = NaConfig.INSTANCE.getCustomTitleUserName();
        boolean saved = onUi(useName::Bool);
        try {
            SpannableString name = new SpannableString("Sample Name");
            ActionBar bar = onUi(() -> {
                useName.changed(true);
                ActionBar header = page.getActionBar();
                header.setAllowOverlayTitle(true);
                header.setCenterTitleInAvailableSpace(true);
                header.setUseContainerForTitles();
                header.createAdditionalSubTitleOverlayContainer();
                header.setTitleScrollNonFitText(true);
                header.setTitle(name);
                return header;
            });
            awaitStableFrames("initial nonempty title", () -> bar.getTitleTextView().isShown()
                    && bar.getTitleTextView().getWidth() > 0 && bar.getTitleTextView().getAlpha() == 1f);
            for (String stage : new String[]{"direct", "settled", "interrupted", "partial", "vertical", "dimmed", "hidden", "adaptive"}) {
                float expectedAlpha = switch (stage) {
                    case "dimmed" -> 0.4f;
                    case "hidden", "adaptive" -> 0f;
                    default -> 1f;
                };
                if (stage.equals("settled")) {
                    onUi(() -> { bar.setTitleAnimatedX(name, null, false, 250); return null; });
                    awaitStableFrames("folder animation completed", () -> bar.getTitleTextView2() == null
                            && bar.getTitleTextView().getAlpha() == 1f);
                }
                onUi(() -> {
                    switch (stage) {
                        case "interrupted" -> bar.setTitleAnimatedX(name, null, false, 250);
                        case "partial" -> {
                            bar.setTitleAnimatedX(name, null, true, 250);
                            bar.getTitleTextView().setAlpha(0.4f);
                        }
                        case "vertical" -> bar.setTitleAnimated(name, true, 250);
                        case "dimmed", "hidden" -> bar.getTitleTextView().setAlpha(expectedAlpha);
                        case "adaptive" -> {
                            bar.setAdaptiveBackground(new RecyclerView(activity), true);
                            bar.setTitleAnimatedX(name, null, false, 250);
                        }
                    }
                    float initialAlpha = bar.getTitleTextView().getAlpha();
                    if (stage.equals("interrupted")) assertEquals(0f, initialAlpha, 0.001f);
                    page.setTitleOverlayText("Connecting", R.string.Connecting, null);
                    instrumentation.checkpoint("title stage=" + stage + " beforeOverlay=" + initialAlpha);
                    return null;
                });
                awaitStableFrames("connection overlay settled", () -> bar.getTitleTextView2() == null
                        && bar.getTitleTextView().getTranslationY() == 0);
                float overlayAlpha = onUi(() -> {
                    assertFalse(name.toString().equals(bar.getTitle()));
                    float alpha = bar.getTitleTextView().getAlpha();
                    page.setTitleOverlayText(null, 0, null);
                    return alpha;
                });
                awaitStableFrames("original title restored", () -> bar.getTitleTextView2() == null
                        && bar.getTitleTextView().getTranslationY() == 0);
                onUi(() -> {
                    View title = bar.getTitleTextView();
                    instrumentation.checkpoint("title stage=" + stage + " overlay=" + overlayAlpha + " restored=" + title.getAlpha()
                            + " chars=" + bar.getTitle().length() + " width=" + title.getWidth() + " visible=" + title.isShown());
                    assertEquals(name.toString(), bar.getTitle());
                    assertTrue(title.isShown() && title.getWidth() > 0);
                    assertEquals("restored " + stage, expectedAlpha, title.getAlpha(), 0.001f);
                    assertEquals("overlay " + stage, expectedAlpha, overlayAlpha, 0.001f);
                    return null;
                });
            }
        } finally {
            onUi(() -> { useName.changed(saved); removeStack(stack); return null; });
        }
    }

    private static final class SheetBand {
        final int control;
        final int[][] display, surface;

        SheetBand(int control, int[][] display, int[][] surface) {
            this.control = control;
            this.display = display;
            this.surface = surface;
        }
    }

    private static SheetBand sheetSamples(BottomSheet sheet, View backdrop, int color) throws Exception {
        onUi(() -> { backdrop.setBackgroundColor(color); return null; });
        awaitStableFrames("settled sheet", () -> sheet.getContainerView().getTranslationY() == 0
                && sheet.getContainerView().isShown() && sheet.getBottomInset() > 0);
        int[] position = onUi(() -> {
            View root = sheet.getContainer(), content = sheet.getContainerView();
            int[] screen = new int[2], window = new int[2], child = new int[2];
            root.getLocationOnScreen(screen);
            root.getLocationInWindow(window);
            content.getLocationOnScreen(child);
            int boundary = root.getHeight() - sheet.getBottomInset();
            int last = screen[1] + boundary - 1;
            instrumentation.checkpoint("sheet root=" + root.getWidth() + "x" + root.getHeight() + " inset=" + sheet.getBottomInset()
                    + " navTop=" + (last + 1) + " contentBottom=" + (child[1] + content.getHeight()));
            assertEquals(last + 1, child[1] + content.getHeight());
            return new int[]{screen[0], last, child[1] - AndroidUtilities.dp(32),
                    window[0], window[1] + boundary - 1, root.getWidth()};
        });
        // Compare only the three full-width rows straddling the navigation boundary.
        int width = position[5];
        Bitmap patch = Bitmap.createBitmap(width, 3, Bitmap.Config.ARGB_8888);
        try {
            CompletableFuture<Integer> status = new CompletableFuture<>();
            Rect area = new Rect(position[3], position[4] - 1, position[3] + width, position[4] + 2);
            PixelCopy.request(sheet.getWindow(), area, patch, status::complete, new Handler(activity.getMainLooper()));
            assertEquals(Integer.valueOf(PixelCopy.SUCCESS), status.get(5, TimeUnit.SECONDS));
            Bitmap capture = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_USE_ACCESSIBILITY).takeScreenshot();
            assertNotNull(capture);
            Bitmap screen = capture.getConfig() == Bitmap.Config.HARDWARE ? capture.copy(Bitmap.Config.ARGB_8888, false) : capture;
            if (capture != screen) capture.recycle();
            assertNotNull(screen);
            try {
                int x = width / 4;
                int[][] display = new int[3][width], surface = new int[3][width];
                for (int row = 0; row < 3; row++) {
                    screen.getPixels(display[row], 0, width, position[0], position[1] - 1 + row, width, 1);
                    patch.getPixels(surface[row], 0, width, 0, row, width, 1);
                }
                int control = screen.getPixel(position[0] + x, position[2]);
                int[] samples = {control, display[0][x], display[1][x], display[2][x], surface[0][x], surface[1][x], surface[2][x]};
                instrumentation.checkpoint("sheet backdrop/control, screen[-2,-1,0], surface[-2,-1,0]="
                        + Arrays.toString(Arrays.stream(samples).mapToObj(Integer::toHexString).toArray()));
                return new SheetBand(control, display, surface);
            } finally {
                screen.recycle();
            }
        } finally {
            patch.recycle();
        }
    }

    @Test
    public void profileStyleSheetLastRowDoesNotRevealTheBackdrop() throws Exception {
        View backdrop = onUi(() -> {
            View view = new View(activity);
            activity.addContentView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return view;
        });
        BottomSheet sheet = null;
        try {
            sheet = onUi(() -> {
                BottomBuilder builder = new BottomBuilder(activity);
                builder.addTitle("900086");
                builder.addItem("Copy", R.drawable.msg_copy, null);
                builder.addItem("Copy link", R.drawable.profile_link, null);
                builder.addItem("Datacenter", R.drawable.msg_stats, null);
                return builder.show();
            });
            SheetBand blue = sheetSamples(sheet, backdrop, 0xff0000ff);
            SheetBand red = sheetSamples(sheet, backdrop, 0xffff0000);
            assertTrue("control above the sheet must see the changed backdrop", blue.control != red.control);
            int width = blue.display[0].length;
            assertEquals(width, red.display[0].length);
            int[] visibleChanges = new int[3], windowChanges = new int[3], translucent = new int[3];
            for (int row = 0; row < 3; row++) {
                for (int x = 0; x < width; x++) {
                    if (blue.display[row][x] != red.display[row][x]) visibleChanges[row]++;
                    if (blue.surface[row][x] != red.surface[row][x]) windowChanges[row]++;
                    if ((blue.surface[row][x] >>> 24) < 255 || (red.surface[row][x] >>> 24) < 255) translucent[row]++;
                }
            }
            instrumentation.checkpoint("sheet width=" + width + " changes[-2,-1,0] display=" + Arrays.toString(visibleChanges)
                    + " window=" + Arrays.toString(windowChanges) + " translucent=" + Arrays.toString(translucent));
            assertEquals("row before last", 0, visibleChanges[0]);
            assertEquals("last row before navigation", 0, visibleChanges[1]);
            assertEquals("last surface row", 0, windowChanges[1]);
            assertEquals("last row opacity", 0, translucent[1]);
        } finally {
            BottomSheet shown = sheet;
            onUi(() -> {
                if (shown != null) {
                    shown.skipDismissAnimation();
                    shown.dismiss();
                }
                AndroidUtilities.removeFromParent(backdrop);
                return null;
            });
        }
    }

    private static String photoBounds(PhotoViewer viewer, String stage) throws Exception {
        return onUi(() -> {
            View frame = viewer.centerImage.getParentView();
            int w = frame.getWidth(), h = frame.getHeight();
            RectF image = new RectF(0, 0, viewer.centerImage.getImageWidth(), viewer.centerImage.getImageHeight());
            ((Matrix) field(PhotoViewer.class, "centerImageTransform").get(viewer)).mapRect(image);
            Method nominal = PhotoViewer.class.getDeclaredMethod("getContainerViewHeight", int.class);
            Method fitted = PhotoViewer.class.getDeclaredMethod("getContainerViewHeight");
            Method cap = PhotoViewer.class.getDeclaredMethod("limitToMeasuredHeight", int.class);
            for (Method method : new Method[]{nominal, fitted, cap}) method.setAccessible(true);
            int raw = (int) nominal.invoke(viewer, PhotoViewer.EDIT_MODE_NONE);
            int fit = (int) fitted.invoke(viewer);
            String data = stage + " view=" + w + "x" + h + " displayY=" + AndroidUtilities.displaySize.y
                    + " status=" + AndroidUtilities.statusBarHeight + " nav=" + AndroidUtilities.navigationBarHeight + " image=" + image
                    + " inset=" + ((Rect) field(PhotoViewer.class, "insets").get(viewer)).bottom + " raw=" + raw + " fit=" + fit;
            instrumentation.checkpoint(data);
            assertEquals(Math.min(raw, frame.getMeasuredHeight()), fit);
            assertEquals(h, (int) cap.invoke(viewer, h + AndroidUtilities.dp(56)));
            assertEquals(h - 1, (int) cap.invoke(viewer, h - 1));
            return image.width() > 0 && image.height() > 0 && image.left >= -1 && image.top >= -1
                    && image.right <= w + 1 && image.bottom <= h + 1 && Math.abs(image.centerX() - w / 2f) <= 1
                    && Math.abs(image.centerY() - h / 2f) <= 1 ? "" : data + "\n";
        });
    }

    private static void dragImage(PhotoViewer viewer, long down, int action, int offsetDp) throws Exception {
        View frame = viewer.centerImage.getParentView();
        Method touch = PhotoViewer.class.getDeclaredMethod("onTouchEvent", MotionEvent.class);
        touch.setAccessible(true);
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                frame.getWidth() / 2f, frame.getHeight() / 2f + AndroidUtilities.dp(offsetDp), 0);
        try { touch.invoke(viewer, event); } finally { event.recycle(); }
    }

    @Test
    public void swipingDownAfterFullscreenPlaybackReturnsToSensorOrientation() throws Exception {
        View root = activity.getWindow().getDecorView();
        int original = activity.getRequestedOrientation();
        try {
            onUi(() -> { activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR); return null; });
            awaitStableFrames("portrait under sensor policy", () -> root.getHeight() > root.getWidth());
            withLocalVideo(1, (viewer, other) -> {
                View frame = onUi(() -> {
                    View fullscreen = ((View[]) field(PhotoViewer.class, "fullscreenButton").get(viewer))[0];
                    assertTrue("fullscreen visible: " + videoViewState(fullscreen), fullscreen.isShown() && fullscreen.getAlpha() > 0);
                    assertTrue("fullscreen click", fullscreen.performClick());
                    return viewer.centerImage.getParentView();
                });
                awaitStableFrames("landscape video", () -> frame.isAttachedToWindow() && frame.getWidth() > frame.getHeight());
                onUi(() -> {
                    int active = activity.getRequestedOrientation();
                    assertTrue(active == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || active == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
                    Method fit = PhotoViewer.class.getDeclaredMethod("getVideoFitHeight");
                    fit.setAccessible(true);
                    int height = (int) fit.invoke(viewer);
                    int distance = 36 + Math.round(frame.getHeight() / (4f * AndroidUtilities.density));
                    long down = SystemClock.uptimeMillis();
                    dragImage(viewer, down, MotionEvent.ACTION_DOWN, 0);
                    dragImage(viewer, down, MotionEvent.ACTION_MOVE, 36);
                    dragImage(viewer, down, MotionEvent.ACTION_MOVE, distance);
                    assertTrue("viewer received vertical drag", field(PhotoViewer.class, "draggingDown").getBoolean(viewer));
                    dragImage(viewer, down, MotionEvent.ACTION_UP, distance);
                    instrumentation.checkpoint("viewer landscape=" + frame.getWidth() + "x" + frame.getHeight() + " fit=" + height
                            + " swipeDp=" + distance + " orientation=" + active + "->" + activity.getRequestedOrientation());
                    assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR, activity.getRequestedOrientation());
                    return null;
                });
                awaitStableFrames("viewer detached after swipe", () -> !frame.isAttachedToWindow() && !viewer.isVisible());
                awaitStableFrames("portrait after video", () -> root.getHeight() > root.getWidth());
                instrumentation.checkpoint("viewer restored=" + root.getWidth() + "x" + root.getHeight() + " policy=" + activity.getRequestedOrientation());
                assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR, activity.getRequestedOrientation());
            });
        } finally {
            onUi(() -> { activity.setRequestedOrientation(original); return null; });
        }
    }

    @Test
    public void fullScreenPhotoFitsAfterEachRotationBeforeAndAfterShortDrag() throws Exception {
        File file = File.createTempFile("viewer-border-", ".png", activity.getCacheDir());
        Bitmap source = Bitmap.createBitmap(480, 960, Bitmap.Config.ARGB_8888);
        source.eraseColor(0xffff8800);
        Canvas canvas = new Canvas(source);
        canvas.clipRect(10, 10, 470, 950);
        canvas.drawColor(0xff204482);
        try (FileOutputStream stream = new FileOutputStream(file)) {
            assertTrue(source.compress(Bitmap.CompressFormat.PNG, 100, stream));
        } finally {
            source.recycle();
        }
        LaunchActivity host = (LaunchActivity) activity;
        int original = host.getRequestedOrientation();
        PhotoViewer viewer = onUi(() -> {
            host.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            PhotoViewer result = new PhotoViewer();
            result.setParentActivity(host);
            return result;
        });
        try {
            onUi(() -> {
                MediaController.PhotoEntry photo = new MediaController.PhotoEntry(0, 2, 1L, file.getAbsolutePath(), 0, false, 480, 960, file.length());
                assertTrue(viewer.openPhotoForSelect(new ArrayList<>(Collections.singletonList(photo)), 0,
                        PhotoViewer.SELECT_TYPE_NO_SELECT, false, new PhotoViewer.EmptyPhotoViewerProvider(), null));
                return null;
            });
            StringBuilder failures = new StringBuilder();
            for (int direction : new int[]{ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT}) {
                boolean landscape = direction == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
                onUi(() -> { host.setRequestedOrientation(direction); return null; });
                BooleanSupplier stable = () -> {
                    View frame = viewer.centerImage.getParentView();
                    return frame != null && frame.isAttachedToWindow() && frame.getHeight() > 0
                            && (frame.getWidth() > frame.getHeight()) == landscape && viewer.centerImage.hasBitmapImage()
                            && viewer.centerImage.getImageHeight() > 0 && host.getMainContainerFrameLayout().getVisibility() == View.GONE;
                };
                awaitStableFrames("fullscreen image, direction=" + direction, stable);
                failures.append(photoBounds(viewer, "before drag"));
                long down = SystemClock.uptimeMillis();
                onUi(() -> {
                    dragImage(viewer, down, MotionEvent.ACTION_DOWN, 0);
                    dragImage(viewer, down, MotionEvent.ACTION_MOVE, 36);
                    dragImage(viewer, down, MotionEvent.ACTION_MOVE, 48);
                    return null;
                });
                awaitStableFrames("drag reveals main layout", () -> host.getMainContainerFrameLayout().getVisibility() == View.VISIBLE);
                onUi(() -> { dragImage(viewer, down, MotionEvent.ACTION_UP, 48); return null; });
                awaitStableFrames("image settles after drag", stable);
                failures.append(photoBounds(viewer, "after drag"));
            }
            assertEquals("", failures.toString());
        } finally {
            onUi(() -> {
                if (viewer.isVisible()) viewer.closePhoto(false, false);
                host.setRequestedOrientation(original);
                return null;
            });
            Files.deleteIfExists(file.toPath());
        }
    }

    @Test
    public void avatarCircleDistinguishesOnlineFromRecentlyOffline() throws Exception {
        onUi(() -> {
            boolean before = NaConfig.INSTANCE.getShowOnlineStatus().Bool();
            int size = AndroidUtilities.dp(48);
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            try {
                Theme.createChatResources(activity, false);
                NaConfig.INSTANCE.getShowOnlineStatus().setConfigBool(true);
                Theme.ResourcesProvider colors = key -> key == Theme.key_chats_onlineCircle ? 0xff00aa77 : Theme.getColor(key);
                ChatMessageCell cell = new ChatMessageCell(activity, 0, false, null, colors);
                TLRPC.User user = new TLRPC.TL_user();
                user.id = 900064;
                user.status = new TLRPC.TL_userStatusOnline();
                field(ChatMessageCell.class, "currentUser").set(cell, user);
                ImageReceiver receiver = new ImageReceiver(cell);
                receiver.setImageCoords(0, 0, size, size);
                receiver.setImageBitmap(new ColorDrawable(0xff202020));
                int radius = AndroidUtilities.dp(7);
                int[] seconds = {300, -60, -1200, -2400, -4000, 300};
                int[] expected = {0xff00aa77, 0xffeaea1e, 0xffea841e, 0xffea1e1e, 0xff202020, 0xff00aa77};
                for (int i = 0; i < seconds.length; i++) {
                    user.status.expires = ConnectionsManager.getInstance(0).getCurrentTime() + seconds[i];
                    bitmap.eraseColor(0);
                    cell.drawStatusWithImage(new Canvas(bitmap), receiver, radius);
                    assertEquals("expiry offset " + seconds[i], expected[i], bitmap.getPixel(size - radius, size - radius));
                }
            } finally {
                NaConfig.INSTANCE.getShowOnlineStatus().setConfigBool(before);
                bitmap.recycle();
            }
            return null;
        });
    }

    private static boolean pageReceivesDrag(View root, View page, int x, int y) {
        ArrayList<Integer> actions = new ArrayList<>();
        page.setOnTouchListener((v, event) -> {
            actions.add(event.getActionMasked());
            return true;
        });
        try {
            long down = SystemClock.uptimeMillis();
            for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_CANCEL}) {
                MotionEvent e = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x,
                        action == MotionEvent.ACTION_DOWN ? y : y - AndroidUtilities.dp(48), 0);
                try {
                    boolean handled = root.dispatchTouchEvent(e);
                    if (action == MotionEvent.ACTION_DOWN) assertTrue("touch must have a target", handled);
                } finally {
                    e.recycle();
                }
            }
            return actions.contains(MotionEvent.ACTION_DOWN) && actions.contains(MotionEvent.ACTION_MOVE);
        } finally {
            page.setOnTouchListener(null);
        }
    }

    @Test
    public void landscapeDragsBesideTheTabBarReachThePageWithAnUpdateStrip() throws Exception {
        onUi(() -> {
            MainTabsActivity tabs = new MainTabsActivity() {
                @Override public Activity getParentActivity() { return activity; }
                @Override protected BaseFragment createBaseFragmentAt(int position) { return blankPage(); }
            };
            try {
                assertTrue(tabs.onFragmentCreate());
                View root = tabs.createView(activity);
                View page = tabs.getCurrentVisibleFragment().getFragmentView();
                View wrapper = (View) field(MainTabsActivity.class, "tabsViewWrapper").get(tabs);
                View strip = (View) field(MainTabsActivity.class, "tabsBarContainer").get(tabs);
                UpdateLayoutWrapper updates = (UpdateLayoutWrapper) field(MainTabsActivity.class, "updateLayoutWrapper").get(tabs);
                if (updates.getChildCount() == 0) new UpdateLayout(activity, updates).createUpdateUI(0);
                View update = updates.getChildAt(0);
                update.setTranslationY(0);
                int w = AndroidUtilities.dp(792), h = AndroidUtilities.dp(360), nav = AndroidUtilities.dp(16);
                WindowInsetsCompat insets = new WindowInsetsCompat.Builder(WindowInsetsCompat.CONSUMED)
                        .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, nav)).build();
                int x = AndroidUtilities.dp(80), y = AndroidUtilities.dp(238);
                boolean[] received = new boolean[2];
                for (int i = 0; i < 2; i++) {
                    update.setVisibility(i == 0 ? View.GONE : View.VISIBLE);
                    tabs.onApplyWindowInsets(root, insets);
                    root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
                    root.layout(0, 0, w, h);
                    assertEquals(View.VISIBLE, wrapper.getVisibility());
                    assertTrue(strip.getWidth() > 0 && x < strip.getX());
                    assertTrue(y < page.getHeight() && y < updates.getTop());
                    assertTrue(pageReceivesDrag(root, page, x, AndroidUtilities.dp(180)));
                    received[i] = pageReceivesDrag(root, page, x, y);
                    int barY = Math.round(wrapper.getY() + strip.getY() + strip.getHeight() / 2f);
                    boolean right = pageReceivesDrag(root, page, w - x, barY);
                    boolean throughTabs = pageReceivesDrag(root, page, w / 2, barY);
                    instrumentation.checkpoint("contacts update=" + updates.isUpdateLayoutVisible() + " pageHeight=" + page.getHeight()
                            + " wrapperTop=" + wrapper.getY() + " stripLeft=" + strip.getX() + " outsideDrag=" + received[i]
                            + " rightDrag=" + right + " throughTabs=" + throughTabs);
                    assertTrue("right of the tab bar", right);
                    assertFalse("the bar itself must still intercept", throughTabs);
                    assertTrue("left of the tab bar", pageReceivesDrag(root, page, x, barY));
                    if (updates.isUpdateLayoutVisible()) {
                        assertFalse("update strip itself must still intercept", pageReceivesDrag(root, page, x, updates.getTop() + AndroidUtilities.dp(12)));
                    }
                }
                assertTrue("side drag without update", received[0]);
                assertTrue("side drag with update", received[1]);
            } finally {
                tabs.onFragmentDestroy();
            }
            return null;
        });
    }

    @Test
    public void draggingContactsFastScrollToTheEndReachesTheLastRow() throws Exception {
        onUi(() -> {
            int[] target = new int[2];
            float[] fractions = {0f, 0.5f, 0.999f, 1f};
            for (int sampleSize : new int[]{0, 1, 100}) {
                ContactsAdapter probe = new ContactsAdapter(activity, null, 0, true, null, null, 0) {
                    @Override public int getItemCount() { return sampleSize; }
                };
                int[] expected = sampleSize == 100 ? new int[]{0, 50, 99, 99} : new int[]{0, 0, 0, 0};
                for (int i = 0; i < fractions.length; i++) {
                    probe.getPositionForScrollProgress(null, fractions[i], target);
                    assertEquals(expected[i], target[0]);
                    assertEquals(0, target[1]);
                }
            }
            ArrayList<Integer> failures = new ArrayList<>();
            for (int heightDp : new int[]{80, 124, 360}) {
                RecyclerListView list = new RecyclerListView(activity);
                var manager = new LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false) {
                    int requested = RecyclerView.NO_POSITION;
                    @Override public void scrollToPositionWithOffset(int position, int offset) {
                        requested = position;
                        super.scrollToPositionWithOffset(position, offset);
                    }
                };
                list.setLayoutManager(manager);
                var contacts = new ContactsAdapter(activity, null, 0, true, null, null, 0) {
                    float progress;
                    @Override public void getPositionForScrollProgress(RecyclerListView view, float fraction, int[] position) {
                        progress = fraction;
                        super.getPositionForScrollProgress(view, fraction, position);
                    }
                    @Override public int getSectionCount() { return 1; }
                    @Override public int getCountForSection(int section) { return 100; }
                    @Override public int getItemViewType(int section, int position) { return 0; }
                    @Override public boolean isEnabled(RecyclerView.ViewHolder holder, int section, int row) { return true; }
                    @Override public String getLetter(int position) { return null; }
                    @Override public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int type) {
                        View row = new View(activity);
                        row.setLayoutParams(new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(48)));
                        return new RecyclerListView.Holder(row);
                    }
                    @Override public void onBindViewHolder(int section, int position, RecyclerView.ViewHolder holder) {}
                };
                list.setAdapter(contacts);
                int width = AndroidUtilities.dp(720), height = AndroidUtilities.dp(heightDp);
                int wSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
                int hSpec = View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY);
                list.measure(wSpec, hSpec);
                list.layout(0, 0, width, height);
                assertEquals(0, manager.findFirstVisibleItemPosition());
                list.setFastScrollEnabled(RecyclerListView.FastScroll.LETTER_TYPE);
                list.setFastScrollVisible(true);
                RecyclerListView.FastScroll thumb = list.getFastScroll();
                thumb.measure(wSpec, hSpec);
                thumb.setProgress(0f);
                long down = SystemClock.uptimeMillis();
                for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP}) {
                    MotionEvent e = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, AndroidUtilities.dp(LocaleController.isRTL ? 7 : 125),
                            action == MotionEvent.ACTION_DOWN ? AndroidUtilities.dp(27) : height - AndroidUtilities.dp(10), 0);
                    try { assertTrue(thumb.onTouchEvent(e)); } finally { e.recycle(); }
                }
                assertEquals(1f, contacts.progress, 0.001f);
                list.measure(wSpec, hSpec);
                list.layout(0, 0, width, height);
                int last = manager.findLastVisibleItemPosition();
                instrumentation.checkpoint("contacts trackDp=" + heightDp + " requested=" + manager.requested + " lastVisible=" + last);
                if (manager.requested != 99 || last != 99) failures.add(heightDp);
            }
            assertTrue("Missed the last contact for tracks " + failures, failures.isEmpty());
            return null;
        });
    }

    @Test
    public void cachedNotificationAvatarSurvivesMessagingStyleWithoutPosting() throws Exception {
        File file = File.createTempFile("sender-avatar-", ".png", activity.getCacheDir());
        try {
            Bitmap source = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
            source.eraseColor(0xff2468ac);
            try (FileOutputStream stream = new FileOutputStream(file)) {
                assertTrue(source.compress(Bitmap.CompressFormat.PNG, 100, stream));
            } finally {
                source.recycle();
            }
            for (File input : new File[]{file, null, new File(file.getPath() + ".missing")}) {
                Person sender = NotificationsController.loadRoundAvatar(900160L, input, new Person.Builder().setName("Sender")).build();
                boolean cached = input == file;
                assertEquals(cached, sender.getIcon() != null);
                NotificationCompat.MessagingStyle style = new NotificationCompat.MessagingStyle(new Person.Builder().setName("Me").build());
                style.addMessage("Text", 1700000000000L, sender);
                Notification notification = new NotificationCompat.Builder(activity).setSmallIcon(R.mipmap.ic_launcher_dr).setStyle(style).build();
                Notification.MessagingStyle recovered = (Notification.MessagingStyle) Notification.Builder.recoverBuilder(activity, notification).getStyle();
                assertEquals(1, recovered.getMessages().size());
                android.app.Person restored = recovered.getMessages().get(0).getSenderPerson();
                assertNotNull(restored);
                assertEquals(cached, restored.getIcon() != null);
                instrumentation.checkpoint("avatar input=" + (cached ? "cached" : input == null ? "absent" : "missing")
                        + " person=" + (sender.getIcon() != null) + " recovered=" + (restored.getIcon() != null));
                if (cached) {
                    Bitmap bitmap = sender.getIcon().getBitmap().copy(Bitmap.Config.ARGB_8888, false);
                    try {
                        assertEquals(0, bitmap.getPixel(0, 0) >>> 24);
                        assertEquals(0xff2468ac, bitmap.getPixel(48, 48));
                    } finally {
                        bitmap.recycle();
                    }
                }
            }
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    @Test
    public void plainMessageTapKeepsGroupedActionsWhenAllExtraRowsAreOff() throws Exception {
        onUi(() -> {
            Theme.createChatResources(activity, false);
            NaConfig config = NaConfig.INSTANCE;
            ConfigItem[] flags = {config.getGroupedMessageMenu(), config.getShowReactions(), config.getHideReactions(),
                    config.getEnableSaveEditsHistory(), config.getShowReplyInPrivate(), config.getShowCopyLink(), config.getShowCopyFrame(),
                    config.getShowCopyPhoto(), config.getShowCopyAsSticker(), config.getShowAddToStickers(), config.getShowAddToFavorites(),
                    config.getShowNoQuoteForward(), config.getShowSetReminder(), NekoConfig.showAddToSavedMessages, config.getShowAddToBookmark(),
                    NekoConfig.showRepeat, config.getShowRepeatAsCopy(), NekoConfig.showDeleteDownloadedFile, NekoConfig.showOpenFileInOtherApp,
                    NekoConfig.showViewHistory, NekoConfig.showTranslate, config.getShowTranslateMessageLLM(), NekoConfig.showShareMessages,
                    NekoConfig.showMessageHide, NekoConfig.showReport, NekoConfig.showAdminActions, NekoConfig.showChangePermissions, NekoConfig.showMessageDetails};
            boolean[] saved = new boolean[flags.length];
            for (int i = 0; i < flags.length; i++) saved[i] = flags[i].Bool();
            try {
                for (ConfigItem flag : flags) flag.changed(false);
                config.getGroupedMessageMenu().changed(true);
                config.getShowReactions().changed(true);
                TLRPC.User user = new TLRPC.TL_user();
                user.id = 900161;
                user.first_name = "Test";
                MessageObject message = new MessageObject(0, revision(user.id, "Plain", false), true, false);
                assertEquals(MessageObject.TYPE_TEXT, message.type);
                assertFalse(message.canEditMessage(null));
                ChatMessageCell cell = new ChatMessageCell(activity, 0) {
                    @Override public MessageObject getMessageObject() { return message; }
                    @Override public MessageObject getPrimaryMessageObject() { return message; }
                };
                var chat = new ChatActivity(new Bundle()) {
                    boolean omitActions;
                    ArrayList<Integer> rows;
                    int passed;
                    @Override public Activity getParentActivity() { return activity; }
                    @Override public void fillMessageMenu(MessageObject primary, ArrayList<Integer> icons, ArrayList<CharSequence> items, ArrayList<Integer> options) {
                        if (!omitActions) super.fillMessageMenu(primary, icons, items, options);
                        rows = options;
                    }
                    @Override public void closeMenu() { passed++; }
                };
                field(BaseFragment.class, "actionBar").set(chat, new ActionBar(activity));
                field(ChatActivity.class, "dialog_id").setLong(chat, user.id);
                chat.currentUser = user;
                // An existing popup stops dispatch immediately after the empty-menu check, before loading reactions.
                chat.scrimPopupWindow = new ActionBarPopupWindow(new FrameLayout(activity), 1, 1);
                chat.onItemClickListener.onItemClick(cell, 0, 0f, 0f);
                Object status = field(ChatActivity.class, "lastMessageMenuStatus").get(chat);
                assertNotNull(status);
                assertTrue(field(status.getClass(), "allowCopy").getBoolean(status));
                instrumentation.checkpoint("menu grouped rows=" + chat.rows + " copy=true passed=" + chat.passed);
                assertTrue(chat.rows.isEmpty());
                assertEquals(1, chat.passed);
                chat.omitActions = true;
                chat.onItemClickListener.onItemClick(cell, 0, 0f, 0f);
                assertNull(field(ChatActivity.class, "lastMessageMenuStatus").get(chat));
                assertTrue(chat.rows.isEmpty());
                assertEquals(1, chat.passed);
                chat.omitActions = false;
                config.getShowAddToBookmark().changed(true);
                chat.onItemClickListener.onItemClick(cell, 0, 0f, 0f);
                assertEquals(1, chat.rows.size());
                assertEquals(2, chat.passed);
                config.getShowAddToBookmark().changed(false);
                config.getGroupedMessageMenu().changed(false);
                chat.onItemClickListener.onItemClick(cell, 0, 0f, 0f);
                assertFalse(chat.rows.isEmpty());
                assertEquals(3, chat.passed);
                instrumentation.checkpoint("menu no actions blocked, bookmark rows=1, ungrouped rows=" + chat.rows.size());
            } finally {
                for (int i = 0; i < flags.length; i++) flags[i].changed(saved[i]);
            }
            return null;
        });
    }

    @Test
    public void pageDownRestoresStackedRepliesAndLongPressGoesToTheEnd() throws Exception {
        onUi(() -> {
            ArrayList<Integer> destinations = new ArrayList<>();
            ChatActivity chat = new ChatActivity(new Bundle()) {
                @Override public void scrollToMessageId(int id, int from, boolean select, int index, boolean force, int pinned, Integer task, Runnable loading) {
                    destinations.add(id);
                }

                @Override public void scrollToLastMessage(boolean skipSponsored, boolean top, Runnable loading) {
                    destinations.add(0);
                }
            };
            Field helper = field(ChatActivity.class, "textSelectionHelper");
            var constructor = helper.getType().getDeclaredConstructor();
            constructor.setAccessible(true);
            helper.set(chat, constructor.newInstance());
            @SuppressWarnings("unchecked")
            Stack<Integer> stack = (Stack<Integer>) field(ChatActivity.class, "returnToMessageIdsStack").get(chat);
            stack.addAll(Arrays.asList(180, 150, 110));
            Method longPress = ChatActivity.class.getDeclaredMethod("onSideControlButtonOnLongClick", int.class, View.class);
            longPress.setAccessible(true);
            boolean saved = NekoConfig.rememberAllBackMessages.Bool();
            try {
                NekoConfig.rememberAllBackMessages.setConfigBool(true);
                chat.onPageDownClicked();
                chat.onPageDownClicked();
                assertEquals(Arrays.asList(110, 150), destinations);
                assertEquals(Collections.singletonList(180), stack);
                assertEquals(Boolean.TRUE, longPress.invoke(chat, ChatActivitySideControlsButtonsLayout.BUTTON_PAGE_DOWN, new View(activity)));
                assertTrue(stack.empty());
                assertEquals(Arrays.asList(110, 150, 0), destinations);
                instrumentation.checkpoint("position seeded reply stack: short=110,150 long=latest remaining=" + stack.size());
            } finally {
                NekoConfig.rememberAllBackMessages.setConfigBool(saved);
            }
            return null;
        });
    }

    @Test
    public void savedPositionKeysStayDistinctForDifferentGroupsAndTopics() throws Exception {
        onUi(() -> {
            ArrayList<String> mismatches = new ArrayList<>();
            for (boolean topicFirst : new boolean[]{false, true}) {
                long group = topicFirst ? -900151L : -900152L;
                long otherGroup = group - (11L << 12);
                for (boolean topic : new boolean[]{topicFirst, !topicFirst, topicFirst}) {
                    long did = topic ? otherGroup : group, tid = topic ? 11L : 0L;
                    String expected = topic ? otherGroup + "_11" : String.valueOf(group);
                    assertEquals(expected, NotificationsController.getSharedPrefKey(did, tid, true));
                    String actual = NotificationsController.getSharedPrefKey(did, tid);
                    instrumentation.checkpoint("position topicFirst=" + topicFirst + " expected=" + expected + " actual=" + actual);
                    if (!expected.equals(actual)) mismatches.add(expected + " became " + actual);
                }
            }
            assertTrue(mismatches.toString(), mismatches.isEmpty());
            for (long topic : new long[]{0, 99, (1L << 52) + 99}) {
                String key = topic == 0 ? "900150" : "900150_" + topic;
                assertEquals(key, NotificationsController.getSharedPrefKey(900150, topic));
                assertEquals(key, NotificationsController.getSharedPrefKey(900150, topic, true));
            }
            return null;
        });
    }

    @Test
    public void archiveMergeKeepsPendingRepliesAndForwardsAtTheNewestEnd() throws Exception {
        Method merge = AyuHistoryHook.class.getDeclaredMethod("mergeInjected", ArrayList.class, ArrayList.class, boolean.class);
        merge.setAccessible(true);
        for (boolean forward : new boolean[]{false, true}) {
            for (int offset : new int[]{-1, 0, 1}) {
                TLRPC.TL_messages_messages response = new TLRPC.TL_messages_messages();
                ArrayList<TLRPC.Message> page = response.messages, extra = new ArrayList<>();
                TLRPC.TL_message local = revision(900155, "Pending", false);
                local.out = true;
                local.id = -5;
                local.send_state = MessageObject.MESSAGE_SEND_STATE_SENDING;
                if (forward) {
                    local.flags |= TLRPC.MESSAGE_FLAG_FWD;
                    local.fwd_from = new TLRPC.TL_messageFwdHeader();
                    local.fwd_from.date = local.date - 3600;
                } else {
                    local.flags |= TLRPC.MESSAGE_FLAG_REPLY;
                    local.reply_to = new TLRPC.TL_messageReplyHeader();
                    local.reply_to.reply_to_msg_id = 20;
                }
                page.add(local);
                for (int i = 1; i < 30; i++) {
                    TLRPC.TL_message item = revision(900155, "Earlier", false);
                    item.id = 51 - i;
                    item.date -= i + 5;
                    page.add(item);
                }
                TLRPC.TL_message archived = revision(900155, "Archived", false);
                archived.id = 60;
                archived.date += offset;
                if (offset == -1) {
                    assertNull(AyuHistoryHook.doHookSync(0, response, new androidx.collection.LongSparseArray<>(),
                            new androidx.collection.LongSparseArray<>(), 900155, 0, MessagesController.LOAD_BACKWARD,
                            30, 0, 0, true, false, 0, false));
                    assertEquals(30, page.size());
                    assertEquals(local, page.get(0));
                }
                extra.add(archived);
                merge.invoke(null, page, extra, false);
                assertEquals(31, page.size());
                assertEquals(local, page.get(offset > 0 ? 1 : 0));
                assertEquals(archived, page.get(offset > 0 ? 0 : 1));
                for (int i = 2; i < page.size(); i++) assertEquals(52 - i, page.get(i).id);
                instrumentation.checkpoint("merge forward=" + forward + " archiveDelta=" + offset + " pendingIndex=" + page.indexOf(local));
            }
        }
    }

    @Test
    public void aSingleTallPhotoBetweenTextRowsOnlyHidesWithTheSenderFilter() throws Exception {
        onUi(() -> {
            ChatActivity chat = new ChatActivity(new Bundle());
            TLRPC.Chat group = chat.currentChat = new TLRPC.TL_channel();
            group.id = 900184;
            group.megagroup = true;
            field(ChatActivity.class, "dialog_id").setLong(chat, -group.id);
            long sender = 900185;
            for (int id = 103; id >= 101; id--) {
                TLRPC.TL_message row = revision(id == 102 ? sender : 900186, "Row " + id, false);
                row.id = id;
                row.peer_id = new TLRPC.TL_peerChannel();
                row.peer_id.channel_id = group.id;
                row.dialog_id = -group.id;
                row.flags |= TLRPC.MESSAGE_FLAG_HAS_FROM_ID;
                if (id == 102) {
                    row.message = "";
                    row.flags |= TLRPC.MESSAGE_FLAG_HAS_MEDIA;
                    row.media = new TLRPC.TL_messageMediaPhoto();
                    row.media.flags = 1;
                    row.media.photo = new TLRPC.TL_photo();
                    row.media.photo.id = 900187;
                    TLRPC.TL_photoSize size = new TLRPC.TL_photoSize();
                    size.type = "y";
                    size.w = 540;
                    size.h = 1200;
                    row.media.photo.sizes.add(size);
                }
                chat.messages.add(new MessageObject(0, row, false, false));
            }
            assertEquals(MessageObject.TYPE_PHOTO, chat.messages.get(1).type);
            ChatActivity.ChatActivityAdapter adapter = chat.chatAdapter = chat.new ChatActivityAdapter(activity);
            Method update = ChatActivity.ChatActivityAdapter.class.getDeclaredMethod("updateRowsInternal");
            update.setAccessible(true);
            update.invoke(adapter);
            int first = adapter.messagesStartRow;
            var blocked = MessagesController.getInstance(0).blockePeers;
            assertTrue(blocked.indexOfKey(sender) < 0);
            ConfigItem filters = NaConfig.INSTANCE.getRegexFiltersEnabled();
            ConfigItem mask = NaConfig.INSTANCE.getRegexFiltersMaskMessages();
            ConfigItem ignore = NekoConfig.ignoreBlocked;
            boolean wasEnabled = filters.Bool(), wasMasked = mask.Bool(), wasIgnored = ignore.Bool();
            try {
                for (String mode : new String[]{"default", "senderOnly", "filterOnly", "hide", "mask", "show"}) {
                    if (mode.equals("senderOnly")) blocked.put(sender, 1);
                    filters.changed(!mode.equals("default") && !mode.equals("senderOnly"));
                    ignore.changed(!mode.equals("default") && !mode.equals("filterOnly"));
                    mask.changed(mode.equals("mask"));
                    if (mode.equals("show")) field(ChatActivity.class, "hideFilteredMessages").setBoolean(chat, false);
                    int middle = adapter.getItemViewType(first + 1);
                    instrumentation.checkpoint("photo mode=" + mode + " middle=" + middle + " rows=" + chat.messages.size());
                    assertEquals(0, adapter.getItemViewType(first));
                    assertEquals(mode.equals("hide") ? -1000 : 0, middle);
                    assertEquals(0, adapter.getItemViewType(first + 2));
                    assertEquals(3, chat.messages.size());
                }
            } finally {
                blocked.delete(sender);
                filters.changed(wasEnabled);
                mask.changed(wasMasked);
                ignore.changed(wasIgnored);
            }
            return null;
        });
    }

    private static void cacheGroupRow(SQLiteDatabase db, int id) throws Exception {
        TLRPC.TL_message message = revision(900157, "Row " + id, false);
        message.peer_id = new TLRPC.TL_peerChannel();
        message.peer_id.channel_id = 900156;
        message.dialog_id = -900156;
        message.id = id;
        message.date += id;
        message.flags |= TLRPC.MESSAGE_FLAG_HAS_FROM_ID;
        if (id == 100) {
            message.flags |= TLRPC.MESSAGE_FLAG_FWD;
            message.from_id = new TLRPC.TL_peerChannel();
            message.from_id.channel_id = 900158;
            message.fwd_from = new TLRPC.TL_messageFwdHeader();
            message.fwd_from.flags = 1 | 4;
            message.fwd_from.date = message.date - 60;
            message.fwd_from.from_id = message.from_id;
            message.fwd_from.channel_post = 79;
        } else if (id == 102) {
            message.flags |= TLRPC.MESSAGE_FLAG_REPLY;
            message.reply_to = new TLRPC.TL_messageReplyHeader();
            message.reply_to.flags = 1 << 4;
            message.reply_to.reply_to_msg_id = 100;
        }
        NativeByteBuffer data = new NativeByteBuffer(message.getObjectSize());
        try {
            message.serializeToStream(data);
            var statement = db.executeFast("INSERT INTO messages_v2(uid,mid,read_state,send_state,date,data,out) VALUES(-900156,?,3,0,?,?,0)");
            try {
                statement.bindInteger(1, id);
                statement.bindInteger(2, message.date);
                statement.bindByteBuffer(3, data);
                statement.step();
            } finally {
                statement.dispose();
            }
        } finally {
            data.reuse();
        }
    }

    // Inspect the prepared cache result without dispatching its controller callback or starting a network load.
    private static Runnable cachedHistory(int anchor, boolean process) {
        return MessagesStorage.getInstance(0).getMessagesInternal(-900156, 0, 20, anchor, 0, 0, 801,
                anchor == 0 ? MessagesController.LOAD_BACKWARD : MessagesController.LOAD_AROUND_MESSAGE,
                ChatActivity.MODE_DEFAULT, 0, 55, process, false, null);
    }

    private static ArrayList<TLRPC.Message> cachedRows(Runnable delivery) throws Exception {
        for (Field captured : delivery.getClass().getDeclaredFields()) {
            if (!TLRPC.messages_Messages.class.isAssignableFrom(captured.getType())) continue;
            captured.setAccessible(true);
            return ((TLRPC.messages_Messages) captured.get(delivery)).messages;
        }
        throw new AssertionError("No prepared history page");
    }

    @Test
    public void discardedSingleRowReplyWindowDoesNotSuppressAnchorReload() throws Exception {
        storage(() -> {
            SQLiteDatabase db = MessagesStorage.getInstance(0).getDatabase();
            cacheGroupRow(db, 100);
            cacheGroupRow(db, 102);
            db.executeFast("INSERT INTO messages_holes(uid,start,end) VALUES(-900156,0,100),(-900156,100,102)").stepThis().dispose();
            Runnable tail = cachedHistory(0, true);
            ArrayList<TLRPC.Message> latest = cachedRows(tail);
            assertEquals(1, latest.size());
            assertEquals(102, latest.get(0).id);
            assertNotNull(latest.get(0).replyMessage);
            assertEquals(100, latest.get(0).replyMessage.id);
            assertEquals(79, latest.get(0).replyMessage.fwd_from.channel_post);
            Runnable raw = cachedHistory(100, false), isolated = cachedHistory(100, true);
            assertTrue(cachedRows(isolated).isEmpty());
            cacheGroupRow(db, 99);
            db.executeFast("UPDATE messages_holes SET end=99 WHERE uid=-900156 AND start=0").stepThis().dispose();
            Runnable pair = cachedHistory(100, true);
            assertEquals(2, cachedRows(pair).size());
            assertEquals(100, cachedRows(pair).get(0).id);
            cacheGroupRow(db, 98);
            db.executeFast("UPDATE messages_holes SET end=98 WHERE uid=-900156 AND start=0").stepThis().dispose();
            Runnable three = cachedHistory(100, true);
            assertEquals(3, cachedRows(three).size());
            // Identify the count by varying only the window size, independent of generated field names.
            Field count = null;
            for (Field captured : pair.getClass().getDeclaredFields()) {
                if (captured.getType() != int.class) continue;
                captured.setAccessible(true);
                if (captured.getInt(pair) == 2 && captured.getInt(three) == 3) {
                    assertNull(count);
                    count = captured;
                }
            }
            assertNotNull(count);
            instrumentation.checkpoint("anchor reply=100 channelPost=79 raw=" + count.getInt(raw)
                    + " isolatedRows=0 resultCount=" + count.getInt(isolated) + " controls=2,3");
            assertEquals(1, count.getInt(raw));
            assertEquals(0, count.getInt(isolated));
            assertEquals(1, count.getInt(tail));
            assertEquals(0, count.getInt(cachedHistory(101, true)));
            cacheGroupRow(db, 103);
            Runnable outside = cachedHistory(104, true);
            assertTrue(cachedRows(outside).isEmpty());
            assertEquals(2, count.getInt(cachedHistory(104, false)));
            assertEquals(0, count.getInt(outside));
            instrumentation.checkpoint("anchor tail=1 hole=0 outside raw=2 processed=0");
            return null;
        });
    }

    @Test
    public void remoteBotReadOnlyClearsTheMatchingTopicAndPushes() throws Exception {
        long did = 900011;
        MessagesController controller = MessagesController.getInstance(0);
        MessagesStorage store = MessagesStorage.getInstance(0);
        storage(() -> {
            TLRPC.TL_user bot = new TLRPC.TL_user();
            bot.id = did;
            bot.bot = bot.bot_forum_view = true;
            store.putUsersAndChats(Collections.singletonList(bot), null, false, false);
            SQLiteDatabase db = store.getDatabase();
            for (int topic : new int[]{11, 12}) {
                db.executeFast("INSERT INTO topics(did,topic_id,max_read_id,unread_count,unread_mentions) VALUES(" + did + "," + topic + ",1,1,0)").stepThis().dispose();
                db.executeFast("INSERT INTO messages_topics(uid,topic_id,mid,read_state,out) VALUES(" + did + "," + topic + "," + (100 + topic) + ",0,0)").stepThis().dispose();
                db.executeFast("INSERT INTO unread_push_messages(uid,topicId,mid,is_reaction) VALUES(" + did + "," + topic + "," + (100 + topic) + ",0)").stepThis().dispose();
            }
            return null;
        });
        NotificationCenter center = NotificationCenter.getInstance(0);
        CountDownLatch notified = new CountDownLatch(1);
        NotificationCenter.NotificationCenterDelegate observer = (id, account, args) -> {
            if (Arrays.equals(args, new Object[]{did, 11, 150, 0})) notified.countDown();
        };
        instrumentation.runOnMainSync(() -> center.addObserver(observer, NotificationCenter.threadMessagesRead));
        try {
            controller.dialogs_read_inbox_max.put(did, 1);
            ArrayList<TLRPC.Update> updates = new ArrayList<>();
            updates.add(read(did, 11, 150));
            updates.add(read(did, 11, 120));
            updates.add(read(900012, 0, 25));
            assertTrue(controller.processUpdateArray(updates, null, null, false, 0));
            assertEquals(Integer.valueOf(1), controller.dialogs_read_inbox_max.get(did));
            assertEquals(Integer.valueOf(25), controller.dialogs_read_inbox_max.get(900012L));
            assertTrue(notified.await(12, TimeUnit.SECONDS));
            storage(() -> {
                SQLiteDatabase db = store.getDatabase();
                assertEquals(Integer.valueOf(150), db.executeInt("SELECT max_read_id FROM topics WHERE did=900011 AND topic_id=11"));
                assertEquals(Integer.valueOf(1), db.executeInt("SELECT unread_count FROM topics WHERE did=900011 AND topic_id=12"));
                assertEquals(Integer.valueOf(0), db.executeInt("SELECT read_state FROM messages_topics WHERE uid=900011 AND topic_id=12"));
                assertEquals(Integer.valueOf(0), db.executeInt("SELECT count(*) FROM unread_push_messages WHERE uid=900011 AND topicId=11"));
                assertEquals(Integer.valueOf(1), db.executeInt("SELECT count(*) FROM unread_push_messages WHERE uid=900011 AND topicId=12"));
                return null;
            });
        } finally {
            instrumentation.runOnMainSync(() -> center.removeObserver(observer, NotificationCenter.threadMessagesRead));
        }
    }

    @Test
    public void directMessageReadKeepsAll64PeerBitsAndLaterUnreadMessages() throws Exception {
        final long peerId = (1L << 32) + 91;
        storage(() -> {
            SQLiteDatabase db = MessagesStorage.getInstance(0).getDatabase();
            for (long topic : new long[]{peerId, 91}) {
                db.executeFast("INSERT INTO topics(did,topic_id,max_read_id,unread_count,unread_mentions) VALUES(-900021," + topic + ",1,1,0)").stepThis().dispose();
                db.executeFast("INSERT INTO messages_topics(uid,topic_id,mid,read_state,out) VALUES(-900021," + topic + ",240,0,0)").stepThis().dispose();
            }
            return null;
        });
        TL_update.TL_updateReadMonoForumInbox update = new TL_update.TL_updateReadMonoForumInbox();
        update.channel_id = 900021;
        update.saved_peer_id = peer(peerId);
        update.read_max_id = 200;
        assertTrue(MessagesController.getInstance(0).processUpdateArray(new ArrayList<>(Collections.singletonList(update)), null, null, false, 0));
        onUi(() -> null);
        storage(() -> {
            SQLiteDatabase db = MessagesStorage.getInstance(0).getDatabase();
            assertEquals(Integer.valueOf(200), db.executeInt("SELECT max_read_id FROM topics WHERE did=-900021 AND topic_id=" + peerId));
            assertEquals(Integer.valueOf(1), db.executeInt("SELECT unread_count FROM topics WHERE did=-900021 AND topic_id=" + peerId));
            assertEquals(Integer.valueOf(1), db.executeInt("SELECT max_read_id FROM topics WHERE did=-900021 AND topic_id=91"));
            return null;
        });
    }
}
