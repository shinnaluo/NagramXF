package tw.nekomimi.nekogram.helpers;

import android.text.SpannableStringBuilder;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * Shows the exact read time ("read 12:41") next to the timestamp of our outgoing messages in
 * private chats, the way the LSP patch modules do. The read date is asked from
 * messages.getOutboxReadDate, so a peer who hides read receipts simply answers with an error and
 * nothing is drawn. Only the newest outgoing message of a chat is fetched, which keeps the number
 * of requests at one per chat visit.
 *
 * The finished suffix string is cached per message, because timestampString runs on every
 * measure and layout pass of a bubble and formatting a date with two Calendar instances there
 * would cost a lot while scrolling.
 */
public class ReadTimeHelper {

    private static final int MAX_ENTRIES = 800;
    private static final long REQUEST_TTL_UNKNOWN = 10_000L;
    private static final long REQUEST_TTL_KNOWN = 60_000L;

    private static final HashMap<Long, Integer> dates = new HashMap<>();
    private static final HashMap<Long, String> suffixes = new HashMap<>();
    private static final HashMap<Long, Long> requested = new HashMap<>();

    private static long key(long dialogId, int msgId) {
        return ((long) msgId << 32) | (dialogId & 0xFFFFFFFFL);
    }

    public static int getReadDate(long dialogId, int msgId) {
        if (dialogId <= 0 || msgId == 0) {
            return 0;
        }
        synchronized (dates) {
            Integer value = dates.get(key(dialogId, msgId));
            return value == null ? 0 : value;
        }
    }

    public static void request(final int account, final long dialogId, final int msgId, final Runnable onUpdated) {
        if (dialogId <= 0 || msgId == 0) {
            return;
        }
        // Resolve the peer first: recording a timestamp before that would block the retry for a whole
        // TTL window just because the dialog was not cached yet.
        final TLRPC.InputPeer peer = MessagesController.getInstance(account).getInputPeer(dialogId);
        if (peer == null) {
            return;
        }
        final long id = key(dialogId, msgId);
        synchronized (dates) {
            final Long last = requested.get(id);
            if (last != null) {
                final long minInterval = dates.containsKey(id) ? REQUEST_TTL_KNOWN : REQUEST_TTL_UNKNOWN;
                if (System.currentTimeMillis() - last < minInterval) {
                    return;
                }
            }
            if (requested.size() > MAX_ENTRIES) {
                requested.clear();
            }
            requested.put(id, System.currentTimeMillis());
        }
        TLRPC.TL_messages_getOutboxReadDate req = new TLRPC.TL_messages_getOutboxReadDate();
        req.peer = peer;
        req.msg_id = msgId;
        ConnectionsManager.getInstance(account).sendRequest(req, (res, err) -> {
            if (err != null || !(res instanceof TLRPC.TL_outboxReadDate)) {
                return;
            }
            final int date = ((TLRPC.TL_outboxReadDate) res).date;
            if (date <= 0) {
                return;
            }
            boolean changed;
            synchronized (dates) {
                // bounded like the two other tables: without this the read dates of every message ever
                // fetched stayed in memory for the whole session.
                if (dates.size() > MAX_ENTRIES) {
                    dates.clear();
                    suffixes.clear(); // they are derived from the dates above, a stale one must not survive
                }
                final Integer old = dates.put(id, date);
                changed = old == null || old.intValue() != date;
                if (changed) {
                    suffixes.remove(id);
                }
            }
            if (changed && onUpdated != null) {
                AndroidUtilities.runOnUIThread(onUpdated);
            }
        });
    }

    public static CharSequence appendReadTime(MessageObject message, CharSequence base) {
        if (base == null || message == null || message.messageOwner == null) {
            return base;
        }
        if (!NekoConfig.showReadTime.Bool() || !message.isOutOwner() || message.scheduled) {
            return base;
        }
        final String suffix = getReadSuffix(message.getDialogId(), message.getId());
        if (suffix == null) {
            return base;
        }
        return new SpannableStringBuilder(base).append(suffix);
    }

    private static String getReadSuffix(long dialogId, int msgId) {
        if (dialogId <= 0 || msgId == 0) {
            return null;
        }
        final long id = key(dialogId, msgId);
        synchronized (dates) {
            final String cached = suffixes.get(id);
            if (cached != null) {
                return cached;
            }
            final Integer value = dates.get(id);
            if (value == null || value <= 0) {
                return null;
            }
            final String time = formatReadDate(value);
            if (time == null || time.length() == 0) {
                return null;
            }
            final String text = " \u00b7 " + LocaleController.formatString(R.string.ReadAtFormatted, time);
            if (suffixes.size() > MAX_ENTRIES) {
                suffixes.clear();
            }
            suffixes.put(id, text);
            return text;
        }
    }

    private static String formatReadDate(int date) {
        try {
            final long time = (long) date * 1000L;
            final Calendar now = Calendar.getInstance();
            final Calendar then = Calendar.getInstance();
            then.setTimeInMillis(time);
            if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
                    && now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)) {
                return LocaleController.getInstance().getFormatterDay().format(new Date(time));
            }
            return LocaleController.formatString(R.string.formatDateAtTime,
                    LocaleController.getInstance().getFormatterDayMonth().format(new Date(time)),
                    LocaleController.getInstance().getFormatterDay().format(new Date(time)));
        } catch (Exception e) {
            FileLog.e(e);
            return null;
        }
    }
}