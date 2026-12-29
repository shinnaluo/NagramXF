package tw.nekomimi.nekogram.helpers;

import org.telegram.messenger.MessageObject;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.TLRPC;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * Optional filter for the "X joined the group/channel" service messages.
 * Only notices about other members are hidden, the ones about the own account are kept.
 */
public class JoinNoticeHelper {

    public static boolean isEnabled() {
        return NekoConfig.hideJoinServiceMessages.Bool();
    }

    public static boolean shouldHide(MessageObject messageObject) {
        if (messageObject == null || messageObject.messageOwner == null || !NekoConfig.hideJoinServiceMessages.Bool()) {
            return false;
        }
        return shouldHide(messageObject.messageOwner, messageObject.currentAccount);
    }

    public static boolean shouldHide(TLRPC.Message message, int account) {
        if (message == null || !NekoConfig.hideJoinServiceMessages.Bool()) {
            return false;
        }
        final TLRPC.MessageAction action = message.action;
        if (action == null) {
            return false;
        }
        if (action instanceof TLRPC.TL_messageActionChatJoinedByLink || action instanceof TLRPC.TL_messageActionChatJoinedByRequest) {
            // the service message carries the joining user in from_id, keep the notice about the own account
            return !message.out && MessageObject.getPeerId(message.from_id) != UserConfig.getInstance(account).getClientUserId();
        }
        if (action instanceof TLRPC.TL_messageActionChatJoinedViaCommunity) {
            // "un2 joined the channel via un1 community": same shape as a plain join notice (the joiner is in
            // from_id), and until now it slipped through the filter, so channels kept showing strangers joining
            return !message.out && MessageObject.getPeerId(message.from_id) != UserConfig.getInstance(account).getClientUserId();
        }
        if (action instanceof TLRPC.TL_messageActionChatAddUser) {
            final TLRPC.TL_messageActionChatAddUser addUser = (TLRPC.TL_messageActionChatAddUser) action;
            if (addUser.users == null || addUser.users.isEmpty()) {
                return false;
            }
            final long selfId = UserConfig.getInstance(account).getClientUserId();
            for (int i = 0, n = addUser.users.size(); i < n; i++) {
                if (addUser.users.get(i) == selfId) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
