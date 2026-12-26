package tw.nekomimi.nekogram.filters;

import androidx.collection.LruCache;

import org.telegram.messenger.MessageObject;

/**
 * 过滤结果的会话级缓存。
 *
 * nxf: 原来用两个无界 ConcurrentHashMap + 一条手工淘汰队列（ConcurrentLinkedQueue）。
 * AyuFilter 在「排除该会话」时会调 clearDialog()，它只摘掉两张表，不摘队列，
 * 于是队列里堆积失效条目（每开关一次排除就漏一条）。这些失效条目在淘汰时
 * 占掉轮次却不缩小表，淘汰顺序也从「最近最少使用」退化成「最早插入」：
 * 你正在翻的那个会话因为插入早，反而先被踢掉，回头再进会话时每条消息都得
 * 重跑一遍正则，滚动就卡。
 *
 * 现在改成一张容量固定的 LruCache 直管「会话 -> 结果表」，访问即刷新顺序，
 * 容量恒有界，也不再需要手工队列。
 */
final class AyuFilterCache {
    private static final int PER_DIALOG_LIMIT = 1000;
    private static final int PER_DIALOG_GROUP_LIMIT = 500;
    private static final int MAX_CACHED_DIALOGS = 128;

    private static final LruCache<Long, DialogCache> dialogCaches = new LruCache<>(MAX_CACHED_DIALOGS);

    private static final class DialogCache {
        final LruCache<Integer, Boolean> messages = new LruCache<>(PER_DIALOG_LIMIT);
        final LruCache<Long, Boolean> groups = new LruCache<>(PER_DIALOG_GROUP_LIMIT);
    }

    private AyuFilterCache() {
    }

    private static DialogCache lookup(long dialogId, boolean create) {
        DialogCache cache = dialogCaches.get(dialogId);
        if (cache == null && create) {
            cache = new DialogCache();
            dialogCaches.put(dialogId, cache);
        }
        return cache;
    }

    static Boolean get(long dialogId, MessageObject msg, MessageObject.GroupedMessages group) {
        if (msg == null) {
            return null;
        }
        DialogCache cache = lookup(dialogId, false);
        if (cache == null) {
            return null;
        }
        long groupId = group != null ? group.groupId : msg.getGroupId();
        if (groupId != 0) {
            Boolean grouped = cache.groups.get(groupId);
            if (grouped != null) {
                return grouped;
            }
        }
        return cache.messages.get(msg.getId());
    }

    static void put(long dialogId, MessageObject msg, MessageObject.GroupedMessages group, boolean value) {
        if (msg == null) {
            return;
        }
        DialogCache cache = lookup(dialogId, true);
        cache.messages.put(msg.getId(), value);
        long groupId = group != null ? group.groupId : msg.getGroupId();
        if (groupId != 0) {
            cache.groups.put(groupId, value);
        }
    }

    static void invalidate(long dialogId, int msgId) {
        DialogCache cache = dialogCaches.get(dialogId);
        if (cache != null) {
            cache.messages.remove(msgId);
        }
    }

    static void invalidateGroup(long dialogId, long groupId) {
        if (groupId == 0) {
            return;
        }
        DialogCache cache = dialogCaches.get(dialogId);
        if (cache != null) {
            cache.groups.remove(groupId);
        }
    }

    static void clearDialog(long dialogId) {
        dialogCaches.remove(dialogId);
    }

    static void clearAll() {
        dialogCaches.evictAll();
    }
}
