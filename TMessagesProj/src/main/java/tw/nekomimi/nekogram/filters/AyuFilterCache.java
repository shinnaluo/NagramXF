package tw.nekomimi.nekogram.filters;

import androidx.collection.LruCache;

import org.telegram.messenger.MessageObject;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

final class AyuFilterCache {
    private static final int PER_DIALOG_LIMIT = 1000;
    private static final int PER_DIALOG_GROUP_LIMIT = 500;
    // nxf: 会话数量也会无限增长（每个进过的会话一张表）。浏览很多会话后
    // 这些表就变成常驻内存的垃圾，GC 压力反过来拖慢列表滚动，这里加个上限。
    private static final int MAX_CACHED_DIALOGS = 128;
    private static final ConcurrentHashMap<Long, LruCache<Integer, Boolean>> messageCaches = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, LruCache<Long, Boolean>> groupCaches = new ConcurrentHashMap<>();
    // nxf: 会话进表顺序，用于超限时按老到新淘汰，替代整体清空。
    private static final ConcurrentLinkedQueue<Long> dialogOrder = new ConcurrentLinkedQueue<>();

    private AyuFilterCache() {
    }

    static Boolean get(long dialogId, MessageObject msg, MessageObject.GroupedMessages group) {
        if (msg == null) {
            return null;
        }
        long groupId = group != null ? group.groupId : msg.getGroupId();
        if (groupId != 0 && group != null) {
            LruCache<Long, Boolean> grpCache = groupCaches.get(dialogId);
            if (grpCache != null) {
                synchronized (grpCache) {
                    Boolean val = grpCache.get(groupId);
                    if (val != null) {
                        return val;
                    }
                }
            }
        }
        LruCache<Integer, Boolean> msgCache = messageCaches.get(dialogId);
        if (msgCache != null) {
            synchronized (msgCache) {
                Boolean val = msgCache.get(msg.getId());
                if (val != null) {
                    return val;
                }
            }
        }
        if (groupId != 0 && group == null) {
            LruCache<Long, Boolean> grpCache = groupCaches.get(dialogId);
            if (grpCache != null) {
                synchronized (grpCache) {
                    return grpCache.get(groupId);
                }
            }
        }
        return null;
    }

    static void put(long dialogId, MessageObject msg, MessageObject.GroupedMessages group, boolean value) {
        if (msg == null) {
            return;
        }
        // nxf: 原来是超限就 clearAll()，一次清空会把所有会话的热缓存打掉，
        // 之后每条可见消息都要重跑一遍正则，滚动时正好赶上就是一次明显卡顿。
        // 改成按进表顺序淘汰最老的会话，只丢一张表。
        if (!messageCaches.containsKey(dialogId)) {
            dialogOrder.offer(dialogId);
            while (messageCaches.size() > MAX_CACHED_DIALOGS) {
                Long oldest = dialogOrder.peek();
                if (oldest == null) {
                    break;
                }
                dialogOrder.poll();
                if (oldest.longValue() != dialogId) {
                    clearDialog(oldest);
                }
            }
        }
        LruCache<Integer, Boolean> msgCache = messageCaches.computeIfAbsent(dialogId, k -> new LruCache<>(PER_DIALOG_LIMIT));
        synchronized (msgCache) {
            msgCache.put(msg.getId(), value);
        }
        long groupId = group != null ? group.groupId : msg.getGroupId();
        if (groupId != 0) {
            LruCache<Long, Boolean> grpCache = groupCaches.computeIfAbsent(dialogId, k -> new LruCache<>(PER_DIALOG_GROUP_LIMIT));
            synchronized (grpCache) {
                grpCache.put(groupId, value);
            }
        }
    }

    static void invalidate(long dialogId, int msgId) {
        LruCache<Integer, Boolean> msgCache = messageCaches.get(dialogId);
        if (msgCache != null) {
            synchronized (msgCache) {
                msgCache.remove(msgId);
            }
        }
    }

    static void invalidateGroup(long dialogId, long groupId) {
        if (groupId == 0) {
            return;
        }
        LruCache<Long, Boolean> grpCache = groupCaches.get(dialogId);
        if (grpCache != null) {
            synchronized (grpCache) {
                grpCache.remove(groupId);
            }
        }
    }

    static void clearDialog(long dialogId) {
        messageCaches.remove(dialogId);
        groupCaches.remove(dialogId);
    }

    static void clearAll() {
        messageCaches.clear();
        groupCaches.clear();
        dialogOrder.clear();
    }
}
