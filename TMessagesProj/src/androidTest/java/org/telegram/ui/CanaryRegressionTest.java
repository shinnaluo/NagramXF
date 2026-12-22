package org.telegram.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.telegram.SQLite.SQLiteDatabase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_update;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.ActionBarMenuSubItem;
import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.ui.Components.MenuToItemOptions;
import org.telegram.ui.Components.PopupSwipeBackLayout;
import org.telegram.ui.Components.VideoPlayer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import xyz.nextalone.nagram.NaConfig;

@RunWith(AndroidJUnit4.class)
public class CanaryRegressionTest {
    private static Instrumentation instrumentation;
    private static Activity activity;

    @BeforeClass
    public static void start() {
        assertEquals("true", InstrumentationRegistry.getArguments().getString("freshAvd"));
        instrumentation = InstrumentationRegistry.getInstrumentation();
        Intent intent = new Intent(instrumentation.getTargetContext(), LaunchActivity.class);
        activity = instrumentation.startActivitySync(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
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

    private static TL_update.TL_updateReadHistoryInbox read(long did, int topic, int max) {
        TL_update.TL_updateReadHistoryInbox update = new TL_update.TL_updateReadHistoryInbox();
        update.peer = peer(did);
        update.flags = topic == 0 ? 0 : TLObject.FLAG_1;
        update.top_msg_id = topic;
        update.max_id = max;
        return update;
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
        instrumentation.waitForIdleSync();
        storage(() -> {
            SQLiteDatabase db = MessagesStorage.getInstance(0).getDatabase();
            assertEquals(Integer.valueOf(200), db.executeInt("SELECT max_read_id FROM topics WHERE did=-900021 AND topic_id=" + peerId));
            assertEquals(Integer.valueOf(1), db.executeInt("SELECT unread_count FROM topics WHERE did=-900021 AND topic_id=" + peerId));
            assertEquals(Integer.valueOf(1), db.executeInt("SELECT max_read_id FROM topics WHERE did=-900021 AND topic_id=91"));
            return null;
        });
    }
}
