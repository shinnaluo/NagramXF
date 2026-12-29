package tw.nekomimi.nekogram.helpers;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.LocaleController.getString;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.DownloadManager;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.LinearLayout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.radolyn.ayugram.messages.AyuSavePreferences;
import com.radolyn.ayugram.utils.AyuGhostPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.LaunchActivity;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import kotlin.text.StringsKt;
import tw.nekomimi.nekogram.DialogConfig;
import tw.nekomimi.nekogram.NekoConfig;
import tw.nekomimi.nekogram.utils.AlertUtil;
import tw.nekomimi.nekogram.utils.FileUtil;
import tw.nekomimi.nekogram.utils.GsonUtil;
import xyz.nextalone.nagram.NaConfig;
import xyz.nextalone.nagram.helper.BookmarksHelper;
import xyz.nextalone.nagram.helper.LocalPeerColorHelper;
import xyz.nextalone.nagram.helper.LocalPremiumStatusHelper;

public final class SettingsBackupHelper {
    public static String backupSettingsJson(boolean isCloud, int indentSpaces) throws JSONException {
        return backupSettingsJson(isCloud, indentSpaces, true);
    }

    public static String backupSettingsJson(boolean isCloud, int indentSpaces, boolean includeApiKeys) throws JSONException {

        JSONObject configJson = new JSONObject();

        ArrayList<String> userconfig = new ArrayList<>();
        userconfig.add("saveIncomingPhotos");
        userconfig.add("passcodeHash");
        userconfig.add("passcodeType");
        userconfig.add("passcodeHash");
        userconfig.add("autoLockIn");
        userconfig.add("useFingerprint");
        spToJSON("userconfing", configJson, userconfig::contains, isCloud);

        ArrayList<String> mainconfig = new ArrayList<>();
        mainconfig.add("saveToGallery");
        mainconfig.add("autoplayGifs");
        mainconfig.add("autoplayVideo");
        mainconfig.add("mapPreviewType");
        mainconfig.add("raiseToSpeak");
        mainconfig.add("customTabs");
        mainconfig.add("directShare");
        mainconfig.add("shuffleMusic");
        mainconfig.add("playOrderReversed");
        mainconfig.add("inappCamera");
        mainconfig.add("repeatMode");
        mainconfig.add("fontSize");
        mainconfig.add("bubbleRadius");
        mainconfig.add("ivFontSize");
        mainconfig.add("allowBigEmoji");
        mainconfig.add("streamMedia");
        mainconfig.add("saveStreamMedia");
        mainconfig.add("smoothKeyboard");
        mainconfig.add("pauseMusicOnRecord");
        mainconfig.add("streamAllVideo");
        mainconfig.add("streamMkv");
        mainconfig.add("suggestStickers");
        mainconfig.add("sortContactsByName");
        mainconfig.add("sortFilesByName");
        mainconfig.add("noSoundHintShowed");
        mainconfig.add("directShareHash");
        mainconfig.add("useThreeLinesLayout");
        mainconfig.add("archiveHidden");
        mainconfig.add("distanceSystemType");
        mainconfig.add("loopStickers");
        mainconfig.add("keepMedia");
        mainconfig.add("noStatusBar");
        mainconfig.add("lastKeepMediaCheckTime");
        mainconfig.add("searchMessagesAsListHintShows");
        mainconfig.add("searchMessagesAsListUsed");
        mainconfig.add("stickersReorderingHintUsed");
        mainconfig.add("textSelectionHintShows");
        mainconfig.add("scheduledOrNoSoundHintShows");
        mainconfig.add("lockRecordAudioVideoHint");
        mainconfig.add("disableVoiceAudioEffects");
        mainconfig.add("chatSwipeAction");

        if (!isCloud) mainconfig.add("theme");
        mainconfig.add("selectedAutoNightType");
        mainconfig.add("autoNightScheduleByLocation");
        mainconfig.add("autoNightBrighnessThreshold");
        mainconfig.add("autoNightDayStartTime");
        mainconfig.add("autoNightDayEndTime");
        mainconfig.add("autoNightSunriseTime");
        mainconfig.add("autoNightCityName");
        mainconfig.add("autoNightSunsetTime");
        mainconfig.add("autoNightLocationLatitude3");
        mainconfig.add("autoNightLocationLongitude3");
        mainconfig.add("autoNightLastSunCheckDay");

        mainconfig.add("lang_code");

        mainconfig.add("web_restricted_domains2");

        spToJSON("mainconfig", configJson, key -> mainconfig.contains(key) || isBackupableMainConfigKey(key, isCloud));
        if (!isCloud) spToJSON("themeconfig", configJson, null);
        // Web Push keys and token are bound to this device's push registration
        spToJSON("nkmrcfg", configJson, key -> !key.startsWith("PushServiceTypeUnifiedWebPush") && !"PushServiceTypeUnifiedSimple".equals(key), includeApiKeys);
        spToJSON("nekox_config", configJson, null, includeApiKeys);
        spToJSON("pillstackconfig", configJson, null, includeApiKeys);
        spToJSON("aichatconfig", configJson, includeApiKeys ? null : key -> !"services".equals(key), true);
        spToJSON("ayughostexclusionsconfig", configJson, null, includeApiKeys);
        // nxf: 通知设置（每账号的通知开关、会话例外、提示音）以前完全没有进备份
        // 这里把 notifications0 / notifications1 ... 这些偏好文件一并导出
        backupNotificationPreferences(configJson);

        augmentWithDialogIndex(configJson);

        return configJson.toString(indentSpaces);
    }

    /** 除了明确跟本机/本账号绑定、换设备后不该照搬的键，mainconfig 里的设置一律备份 */
    private static boolean isBackupableMainConfigKey(String key, boolean isCloud) {
        if (isCloud && "theme".equals(key)) {
            return false;
        }
        return !"currentAccount".equals(key)
                && !"registeredForPush".equals(key)
                && !"lastAccountCheck".equals(key)
                && !key.startsWith("push");
    }

    private static void backupNotificationPreferences(JSONObject configJson) {
        try {
            java.io.File filesDir = ApplicationLoader.applicationContext.getFilesDir();
            if (filesDir == null) {
                return;
            }
            java.io.File prefsDir = new java.io.File(filesDir.getParentFile(), "shared_prefs");
            java.io.File[] files = prefsDir.listFiles();
            if (files == null) {
                return;
            }
            for (java.io.File file : files) {
                String name = file.getName();
                if (name.startsWith("notifications") && name.endsWith(".xml")) {
                    spToJSON(name.substring(0, name.length() - 4), configJson, null);
                }
            }
        } catch (Exception ignore) {
        }
    }

    private static void spToJSON(String sp, JSONObject object, Function<String, Boolean> filter) throws JSONException {
        spToJSON(sp, object, filter, true);
    }

    private static void spToJSON(String sp, JSONObject object, Function<String, Boolean> filter, boolean includeApiKeys) throws JSONException {
        SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences(sp, Activity.MODE_PRIVATE);
        JSONObject jsonConfig = new JSONObject();
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            String key = entry.getKey();
            if (!includeApiKeys && (key.endsWith("Key") || key.contains("Token") || key.contains("AccountID"))) {
                continue;
            }
            if (filter != null && !filter.apply(key)) {
                continue;
            }
            Object value = entry.getValue();
            if (value instanceof Long) {
                key = key + "_long";
            } else if (value instanceof Float) {
                key = key + "_float";
            } else if (value instanceof Set<?>) {
                JSONArray strings = new JSONArray();
                for (Object item : (Set<?>) value) {
                    if (!(item instanceof String)) {
                        throw new JSONException("Invalid StringSet item for " + sp + "/" + key);
                    }
                    strings.put(item);
                }
                value = strings;
            }
            jsonConfig.put(key, value);
        }
        object.put(sp, jsonConfig);
    }

    public static void importSettings(Context context, File settingsFile) {
        AlertUtil.showConfirm(context,
                getString(R.string.ImportSettingsAlert),
                R.drawable.msg_photo_settings,
                getString(R.string.Import),
                true,
                () -> importSettingsConfirmed(context, settingsFile));
    }

    public static void importSettingsConfirmed(Context context, File settingsFile) {
        try {
            JsonObject configJson = GsonUtil.toJsonObject(FileUtil.readUtf8String(settingsFile));
            importSettings(configJson);

            AlertDialog restart = new AlertDialog(context, 0);
            restart.setTitle(getString(R.string.NagramX));
            restart.setMessage(getString(R.string.RestartAppToTakeEffect));
            restart.setPositiveButton(getString(R.string.OK), (__, ___) -> AppRestartHelper.triggerRebirth(context, new Intent(context, LaunchActivity.class)));
            restart.show();
        } catch (Exception e) {
            AlertUtil.showSimpleAlert(context, e);
        } finally {
            // nxf: 导入用的临时文件读完就删，避免缓存目录里一直留着备份副本
            if (settingsFile != null) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    settingsFile.delete();
                } catch (Exception ignore) {
                }
            }
        }
    }

    @SuppressLint("ApplySharedPref")
    public static void importSettings(JsonObject configJson) throws JSONException {
        Set<String> allowedKeys = new HashSet<>();
        try {
            allowedKeys.addAll(NekoConfig.getAllKeys());
            allowedKeys.addAll(NaConfig.INSTANCE.getAllKeys());
        } catch (Throwable ignore) {
        }
        String[] preservePrefixes = {
                AyuGhostPreferences.ghostReadExclusionPrefix,
                AyuGhostPreferences.ghostTypingExclusionPrefix,
                AyuGhostPreferences.ghostReadExceptionPrefix,
                AyuGhostPreferences.ghostTypingExceptionPrefix,
                AyuSavePreferences.saveExclusionPrefix,
                "ayuSaveExclusions",
                LocalNameHelper.chatNameOverridePrefix,
                LocalNameHelper.userNameOverridePrefix,
                DialogConfig.customForumTabPrefix,
                LocalPeerColorHelper.KEY_PREFIX,
                LocalPremiumStatusHelper.KEY_PREFIX,
                BookmarksHelper.KEY_PREFIX
        };

        applyDialogIndex(configJson);

        for (Map.Entry<String, JsonElement> element : configJson.entrySet()) {
            String spName = element.getKey();
            if (DIALOG_INDEX.equals(spName)) {
                continue;
            }
            if (!element.getValue().isJsonObject()) {
                throw new JSONException("Invalid settings object for " + spName);
            }
            SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences(spName, Activity.MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            for (Map.Entry<String, JsonElement> config : ((JsonObject) element.getValue()).entrySet()) {
                String key = config.getKey();
                if ("nkmrcfg".equals(spName)) {
                    boolean shouldSkip = true;
                    for (String prefix : preservePrefixes) {
                        if (key.startsWith(prefix)) {
                            shouldSkip = false;
                            break;
                        }
                    }
                    if (shouldSkip) {
                        String actualKey = key;
                        if (key.endsWith("_long")) {
                            actualKey = StringsKt.substringBeforeLast(key, "_long", key);
                        } else if (key.endsWith("_float")) {
                            actualKey = StringsKt.substringBeforeLast(key, "_float", key);
                        }
                        shouldSkip = !allowedKeys.contains(actualKey);
                    }
                    if (shouldSkip) {
                        continue;
                    }
                }
                JsonElement jsonValue = config.getValue();
                if (jsonValue.isJsonArray()) {
                    Set<String> strings = new HashSet<>();
                    for (JsonElement item : jsonValue.getAsJsonArray()) {
                        if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                            throw new JSONException("Invalid StringSet item for " + spName + "/" + key);
                        }
                        strings.add(item.getAsString());
                    }
                    editor.putStringSet(key, strings);
                    continue;
                }
                if (!jsonValue.isJsonPrimitive()) {
                    throw new JSONException("Invalid settings value for " + spName + "/" + key);
                }
                JsonPrimitive value = jsonValue.getAsJsonPrimitive();
                if (value.isBoolean()) {
                    editor.putBoolean(key, value.getAsBoolean());
                } else if (value.isNumber()) {
                    boolean isLong = false;
                    boolean isFloat = false;
                    if (key.endsWith("_long")) {
                        key = StringsKt.substringBeforeLast(key, "_long", key);
                        isLong = true;
                    } else if (key.endsWith("_float")) {
                        key = StringsKt.substringBeforeLast(key, "_float", key);
                        isFloat = true;
                    }
                    if (isLong) {
                        editor.putLong(key, value.getAsLong());
                    } else if (isFloat) {
                        editor.putFloat(key, value.getAsFloat());
                    } else {
                        editor.putInt(key, value.getAsInt());
                    }
                } else {
                    editor.putString(key, value.getAsString());
                }
            }
            editor.commit();
        }
    }

    private static final String DIALOG_INDEX = "nxf_dialog_index";

    /** 导入时把旧账号的会话 ID 换成当前账号的对应 ID，换账号也能还原 */
    private static void augmentWithDialogIndex(JSONObject configJson) {
        try {
            JSONObject nkmr = configJson.optJSONObject("nkmrcfg");
            if (nkmr == null) {
                return;
            }
            HashSet<Long> ids = new HashSet<>();
            collectLongArray(nkmr.optJSONArray("RegexFiltersExcludedDialogs"), ids);
            collectLongArray(nkmr.optJSONArray("BlockedChannelsData"), ids);
            collectLongField(nkmr.optJSONArray("RegexChatFiltersData"), "dialogId", ids);
            collectLongField(nkmr.optJSONArray("RegexFiltersExcludedEntriesData"), "dialogId", ids);
            collectLongField(nkmr.optJSONArray("CustomFilteredUsersData"), "id", ids);
            java.util.Iterator<String> keys = nkmr.keys();
            while (keys.hasNext()) {
                Long id = extractDialogId(keys.next());
                if (id != null) {
                    ids.add(id);
                }
            }
            if (ids.isEmpty()) {
                return;
            }
            MessagesController controller = MessagesController.getInstance(UserConfig.selectedAccount);
            JSONObject index = new JSONObject();
            for (Long id : ids) {
                JSONObject info = describeDialog(controller, id);
                if (info != null) {
                    index.put(String.valueOf(id), info);
                }
            }
            if (index.length() > 0) {
                configJson.put(DIALOG_INDEX, index);
            }
        } catch (Exception ignore) {
        }
    }

    private static JSONObject describeDialog(MessagesController controller, long dialogId) {
        try {
            JSONObject info = new JSONObject();
            TLRPC.User user = controller.getUser(dialogId);
            if (user != null) {
                String username = UserObject.getPublicUsername(user);
                String title = UserObject.getUserName(user);
                info.put("type", "user");
                if (title != null) {
                    info.put("title", title);
                }
                if (username != null && !username.isEmpty()) {
                    info.put("username", username);
                }
                if (user.phone != null && !user.phone.isEmpty()) {
                    info.put("phone", user.phone);
                }
                return info;
            }
            TLRPC.Chat chat = controller.getChat(dialogId);
            if (chat != null) {
                String username = ChatObject.getPublicUsername(chat);
                info.put("type", chat.megagroup ? "group" : "channel");
                if (chat.title != null) {
                    info.put("title", chat.title);
                }
                if (username != null && !username.isEmpty()) {
                    info.put("username", username);
                }
                return info;
            }
        } catch (Exception ignore) {
        }
        return null;
    }

    private static void collectLongArray(JSONArray array, HashSet<Long> ids) {
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.length(); i++) {
            long id = toLong(array.opt(i));
            if (id != 0) {
                ids.add(id);
            }
        }
    }

    private static void collectLongField(JSONArray array, String field, HashSet<Long> ids) {
        if (array == null) {
            return;
        }
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            long id = toLong(item.opt(field));
            if (id != 0) {
                ids.add(id);
            }
        }
    }

    private static long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (Exception ignore) {
            }
        }
        return 0L;
    }

    /** 导入时把旧账号的会话 ID 换成当前账号的对应 ID，换账号也能还原 */
    private static Long extractDialogId(String key) {
        int[] run = longestDigitRun(key);
        if (run == null) {
            return null;
        }
        try {
            long id = Long.parseLong(key.substring(run[0], run[1]));
            return id != 0 ? id : null;
        } catch (Exception ignore) {
            return null;
        }
    }

    private static int[] longestDigitRun(String text) {
        int bestStart = -1, bestEnd = -1;
        int i = 0, length = text.length();
        while (i < length) {
            if (Character.isDigit(text.charAt(i))) {
                int start = i;
                while (i < length && Character.isDigit(text.charAt(i))) {
                    i++;
                }
                if (start > 0 && i - start >= 6 && i - start > bestEnd - bestStart) {
                    bestStart = start;
                    bestEnd = i;
                }
            } else {
                i++;
            }
        }
        return bestStart >= 0 ? new int[]{bestStart, bestEnd} : null;
    }

    /** 导入时把旧账号的会话 ID 换成当前账号的对应 ID，换账号也能还原 */
    private static void applyDialogIndex(JsonObject configJson) {
        try {
            JsonElement indexElement = configJson.get(DIALOG_INDEX);
            if (indexElement == null || !indexElement.isJsonObject()) {
                return;
            }
            JsonElement nkmrElement = configJson.get("nkmrcfg");
            if (nkmrElement == null || !nkmrElement.isJsonObject()) {
                return;
            }
            JsonObject nkmr = nkmrElement.getAsJsonObject();
            HashMap<Long, Long> remap = buildDialogRemap(indexElement.getAsJsonObject());
            if (remap.isEmpty()) {
                return;
            }
            remapLongArray(nkmr, "RegexFiltersExcludedDialogs", remap);
            remapLongArray(nkmr, "BlockedChannelsData", remap);
            remapLongField(nkmr, "RegexChatFiltersData", "dialogId", remap);
            remapLongField(nkmr, "RegexFiltersExcludedEntriesData", "dialogId", remap);
            remapLongField(nkmr, "CustomFilteredUsersData", "id", remap);
            JsonObject rebuilt = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : nkmr.entrySet()) {
                rebuilt.add(remapKey(entry.getKey(), remap), entry.getValue());
            }
            configJson.add("nkmrcfg", rebuilt);
        } catch (Exception ignore) {
        }
    }

    private static HashMap<Long, Long> buildDialogRemap(JsonObject index) {
        HashMap<Long, Long> remap = new HashMap<>();
        MessagesController controller = MessagesController.getInstance(UserConfig.selectedAccount);
        HashMap<String, Long> byUsername = new HashMap<>();
        HashMap<String, ArrayList<Long>> byTitle = new HashMap<>();
        for (TLRPC.User user : controller.getUsers().values()) {
            if (user == null || user.id == 0) {
                continue;
            }
            addCandidate(byUsername, byTitle, user.id, UserObject.getPublicUsername(user), UserObject.getUserName(user));
        }
        for (TLRPC.Chat chat : controller.getChats().values()) {
            if (chat == null || chat.id == 0) {
                continue;
            }
            addCandidate(byUsername, byTitle, -chat.id, ChatObject.getPublicUsername(chat), chat.title);
        }
        for (Map.Entry<String, JsonElement> entry : index.entrySet()) {
            long oldId;
            try {
                oldId = Long.parseLong(entry.getKey());
            } catch (Exception ignore) {
                continue;
            }
            if (entry.getValue() == null || !entry.getValue().isJsonObject()) {
                continue;
            }
            JsonObject info = entry.getValue().getAsJsonObject();
            Long newId = null;
            String username = info.has("username") ? info.get("username").getAsString() : null;
            if (username != null && !username.isEmpty()) {
                newId = byUsername.get(username.toLowerCase());
            }
            if (newId == null) {
                String title = info.has("title") ? info.get("title").getAsString() : null;
                if (title != null && !title.isEmpty()) {
                    ArrayList<Long> candidates = byTitle.get(title.toLowerCase());
                    if (candidates != null && candidates.size() == 1) {
                        newId = candidates.get(0);
                    }
                }
            }
            if (newId != null && newId.longValue() != oldId) {
                remap.put(oldId, newId);
            }
        }
        return remap;
    }

    private static void addCandidate(HashMap<String, Long> byUsername, HashMap<String, ArrayList<Long>> byTitle, long dialogId, String username, String title) {
        if (username != null && !username.isEmpty()) {
            byUsername.put(username.toLowerCase(), dialogId);
        }
        if (title != null && !title.isEmpty()) {
            String titleKey = title.toLowerCase();
            ArrayList<Long> list = byTitle.get(titleKey);
            if (list == null) {
                list = new ArrayList<>();
                byTitle.put(titleKey, list);
            }
            list.add(dialogId);
        }
    }
    private static void remapLongArray(JsonObject object, String key, HashMap<Long, Long> remap) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonArray()) {
            return;
        }
        JsonArray source = element.getAsJsonArray();
        JsonArray target = new JsonArray();
        for (JsonElement item : source) {
            Long mapped = null;
            if (item != null && item.isJsonPrimitive()) {
                long id = toLong(item.getAsString());
                mapped = remap.get(id);
            }
            if (mapped != null) {
                target.add(new JsonPrimitive(mapped));
            } else {
                target.add(item);
            }
        }
        object.add(key, target);
    }

    private static void remapLongField(JsonObject object, String key, String field, HashMap<Long, Long> remap) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonArray()) {
            return;
        }
        for (JsonElement item : element.getAsJsonArray()) {
            if (item == null || !item.isJsonObject()) {
                continue;
            }
            JsonObject entry = item.getAsJsonObject();
            JsonElement fieldElement = entry.get(field);
            if (fieldElement == null || !fieldElement.isJsonPrimitive()) {
                continue;
            }
            long id = toLong(fieldElement.getAsString());
            Long mapped = remap.get(id);
            if (mapped != null) {
                entry.add(field, new JsonPrimitive(mapped));
            }
        }
    }

    private static String remapKey(String key, HashMap<Long, Long> remap) {
        int[] run = longestDigitRun(key);
        if (run == null) {
            return key;
        }
        Long mapped = remap.get(toLong(key.substring(run[0], run[1])));
        if (mapped == null) {
            return key;
        }
        return key.substring(0, run[0]) + mapped + key.substring(run[1]);
    }

    /** Stable file name for settings backups: <prefix>_yyyyMMdd_HHmmss.json */
    public static String makeBackupFileName(String prefix) {
        return prefix + "_" + new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(new Date()) + ".json";
    }

    /** True for both the legacy "<date>.nekox-settings.json" and the current "nekox-settings_<date>.json". */
    public static boolean isSettingsBackupFileName(String name) {
        if (name == null) {
            return false;
        }
        final String lower = name.toLowerCase();
        return lower.endsWith(".nekox-settings.json") || lower.startsWith("nekox-settings_") && lower.endsWith(".json");
    }

    /**
     * Writes the backup straight into Download/Telegram, the same folder downloaded files land in,
     * so the user gets a real local file instead of having to send it to a chat and download it back.
     * Returns the path shown to the user.
     */
    private static String saveBackupToDownloads(Context context, String fileName, String content) throws Exception {
        final String folder = "Telegram";
        final String mimeType = "application/json";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + File.separator + folder + File.separator);
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
            Uri target = context.getContentResolver().insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
            if (target == null) {
                throw new IOException("MediaStore refused " + fileName);
            }
            boolean written = false;
            try (OutputStream stream = context.getContentResolver().openOutputStream(target)) {
                if (stream == null) {
                    throw new IOException("openOutputStream failed for " + fileName);
                }
                stream.write(content.getBytes(StandardCharsets.UTF_8));
                written = true;
            } finally {
                if (!written) {
                    try {
                        context.getContentResolver().delete(target, null, null);
                    } catch (Exception ignore) {
                    }
                }
            }
            return Environment.DIRECTORY_DOWNLOADS + "/" + folder + "/" + fileName;
        }
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), folder);
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File outFile = new File(dir, fileName);
        FileUtil.writeUtf8String(content, outFile);
        DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (downloadManager != null) {
            try {
                downloadManager.addCompletedDownload(outFile.getName(), outFile.getName(), false, mimeType, outFile.getAbsolutePath(), outFile.length(), true);
            } catch (Exception ignore) {
            }
        }
        return outFile.getAbsolutePath();
    }

    public static void backupSettings(Context context, Theme.ResourcesProvider resourceProvider) {
        if (context == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(getString(R.string.BackupSettings));

        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(LinearLayout.VERTICAL);

        CheckBoxCell checkBoxCell = new CheckBoxCell(context, CheckBoxCell.TYPE_CHECK_BOX_DEFAULT, resourceProvider);
        checkBoxCell.setBackground(Theme.getSelectorDrawable(false));
        checkBoxCell.setText(getString(R.string.ExportSettingsIncludeApiKeys), "", true, false);
        checkBoxCell.setPadding(LocaleController.isRTL ? dp(16) : dp(8), 0, LocaleController.isRTL ? dp(8) : dp(16), 0);
        checkBoxCell.setChecked(true, false);
        checkBoxCell.setOnClickListener(v -> {
            CheckBoxCell cell = (CheckBoxCell) v;
            cell.setChecked(!cell.isChecked(), true);
        });
        linearLayout.addView(checkBoxCell, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48));

        builder.setView(linearLayout);
        builder.setPositiveButton(getString(R.string.ExportTheme), (dialog, which) -> {
            boolean includeApiKeys = checkBoxCell.isChecked();
            try {
                String fileName = makeBackupFileName("nekox-settings");
                String path = saveBackupToDownloads(context, fileName, SettingsBackupHelper.backupSettingsJson(false, 4, includeApiKeys));
                AlertUtil.showToast("\u2713 " + path);
            } catch (Exception e) {
                AlertUtil.showSimpleAlert(context, e);
            }
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.show();
    }
}