package tw.nekomimi.nekogram.helpers;

import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;

import org.telegram.messenger.Emoji;

import tw.nekomimi.nekogram.NekoConfig;

/**
 * Per-peer appearance that only exists on this device: a small emoji tag appended to the chat's
 * name in the chat list and in the chat header. Nothing is sent to the server and the dialog's real
 * title is untouched, so the tag lives exactly as long as the local preference does.
 * <p>
 * Stored in the same nkmrcfg preferences as the rest of the N settings, keyed by dialog id. A local
 * name override already exists in {@link LocalNameHelper}; this only adds the tag next to it.
 */
public class LocalPeerAppearance {

    private static final String KEY_EMOJI = "LocalPeerEmoji_";

    public static boolean isEnabled() {
        return NekoConfig.localPeerAppearance.Bool();
    }

    public static String getEmoji(long dialogId) {
        if (dialogId == 0) {
            return "";
        }
        try {
            final String value = NekoConfig.getPreferences().getString(KEY_EMOJI + dialogId, "");
            return value == null ? "" : value.trim();
        } catch (Throwable ignore) {
            return "";
        }
    }

    public static void setEmoji(long dialogId, String emoji) {
        if (dialogId == 0) {
            return;
        }
        final String value = emoji == null ? "" : emoji.trim();
        if (TextUtils.isEmpty(value)) {
            NekoConfig.getPreferences().edit().remove(KEY_EMOJI + dialogId).apply();
        } else {
            NekoConfig.getPreferences().edit().putString(KEY_EMOJI + dialogId, value).apply();
        }
    }

    public static boolean has(long dialogId) {
        return !TextUtils.isEmpty(getEmoji(dialogId));
    }

    public static void clear(long dialogId) {
        if (dialogId == 0) {
            return;
        }
        NekoConfig.getPreferences().edit().remove(KEY_EMOJI + dialogId).apply();
    }

    /**
     * Appends the local tag to a name that is about to be drawn by a hand-built layout, so the tag
     * goes through {@link Emoji#replaceEmoji} and renders as an emoji image instead of tofu boxes.
     */
    public static CharSequence decorate(long dialogId, CharSequence name, Paint paint) {
        if (name == null || !isEnabled()) {
            return name;
        }
        final String emoji = getEmoji(dialogId);
        if (TextUtils.isEmpty(emoji)) {
            return name;
        }
        final SpannableStringBuilder builder = new SpannableStringBuilder(name);
        builder.append(' ').append(emoji);
        if (paint != null) {
            Emoji.replaceEmoji(builder, paint.getFontMetricsInt(), false);
        }
        return builder;
    }

    /**
     * Same, for callers that will run the result through their own emoji pass or put it in a
     * TextView that renders emoji with the platform font.
     */
    public static CharSequence decoratePlain(long dialogId, CharSequence name) {
        if (name == null || !isEnabled()) {
            return name;
        }
        final String emoji = getEmoji(dialogId);
        if (TextUtils.isEmpty(emoji)) {
            return name;
        }
        return new SpannableStringBuilder(name).append(' ').append(emoji);
    }
}
