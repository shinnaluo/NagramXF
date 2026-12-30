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
 */
public class ReadTimeHelper {

    private static final HashMap<Long, Integer> dates = new HashMap<>();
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
        final long id = key(dialogId, msgId);
        synchronized (dates) {
            if (dates.containsKey(id)) {
                return;
            }
            Long last = requested.get(id);
            if (last != null && System.currentTimeMillis() - last < 10000) {
                return;
            }
            requested.put(id, System.currentTimeMillis());
        }
        final TLRPC.InputPeer peer = MessagesController.getInstance(account).getInputPeer(dialogId);
        if (peer == null) {
            return;
        }
        TLRPC.TL_messages_getOutboxReadDate req = new TLRPC.TL_messages_getOutboxReadDate();
        req.peer = peer;
        req.msg_id = msgId;
        ConnectionsManager.getInstance(account).sendRequest(req, (res, err) -> {
            if (err != null || !(res instanceof TLRPC.TL_outboxReadDate)) {
                return;
            }
            final int date = ((TLRPC.TL_outboxReadDate) res).date;
            if (date == 0) {
                return;
            }
            synchronized (dates) {
                dates.put(id, date);
            }
            if (onUpdated != null) {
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
        final long dialogId = message.getDialogId();
        final int date = getReadDate(dialogId, message.getId());
        if (date <= 0) {
            return base;
        }
        String time = formatReadDate(date);
        if (time == null || time.length() == 0) {
            return base;
        }
        return new SpannableStringBuilder(base)
                .append(" \u00b7 ")
                .append(LocaleController.formatString(R.string.ReadAtFormatted, time));
    }

    private static String formatReadDate(int date) {
        try {
            final long time = (long) date * 1000L;
            Calendar now = Calendar.getInstance();
            Calendar then = Calendar.getInstance();
            then.setTimeInMillis(time);
            if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
                    && now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)) {
                return LocaleController.getInstance().getFormatterDay().format(new Date(time));
            }
            return LocaleController.getInstance().getFormatterDayMonth().format(new Date(time))
                    + " " + LocaleController.getInstance().getFormatterDay().format(new Date(time));
        } catch (Exception e) {
            FileLog.e(e);
            return null;
        }
    }
}
