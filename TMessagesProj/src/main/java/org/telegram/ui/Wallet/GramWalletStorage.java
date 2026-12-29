package org.telegram.ui.Wallet;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.security.KeyPairGeneratorSpec;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.security.keystore.UserNotAuthenticatedException;
import android.system.Os;
import android.system.OsConstants;
import android.util.Base64;

import org.json.JSONObject;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Wallet.GramWallet.SecretPhrase;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.security.auth.x500.X500Principal;

/**
 * Address-scoped, versioned collection of public-key/recovery-phrase pairs (min SDK 21).
 *
 * Each record has a separate keystore alias. AES-GCM authenticates the address, owner, public
 * key and protection mode. API 21/22 use an RSA keystore key to wrap a random AES key; they do
 * not support fingerprint protection. No new software key is stored in plaintext.
 *
 * Protected AES keys use a 30-second OS authentication window. API 30+ accepts strong
 * biometrics or device credentials; API 23-29 may require device credentials after the
 * fingerprint prompt. Authentication success alone is never treated as proof a key works.
 * Removing/resetting the screen lock can still permanently invalidate protected keys.
 *
 * Writes are serialized across instances. A candidate is synced to a private staging file,
 * reopened, parsed and decrypted using fresh key lookups/ciphers, then atomically renamed
 * over the committed file. Failed verification leaves the old collection untouched. Staging
 * files are never listed as wallets. Data lives in noBackupFilesDir because keystore keys
 * cannot be restored with an Android backup. Legacy single-phrase prefs are read and migrated
 * on the next successful init/protection change; a committed file takes precedence over them.
 *
 * Async callbacks run once on the main thread, outside storage exception handlers. Wipes are
 * synchronous and invalidate outstanding operations for the address. This class assumes the
 * app's main process is the only writer. See docs/gram-wallet-storage.md for limitations/tests.
 */
public class GramWalletStorage {
    public static final String STORAGE_BROKEN = "STORAGE_BROKEN";
    private static final String PREF = "gramwallet_";
    private static final int AUTH_SECONDS = 30;
    private static final int MAX_FILE_BYTES = 4 * 1024 * 1024;
    private static final Object LOCK = new Object();
    private static final Map<String, Long> EPOCHS = new HashMap<>();
    // Also prevents competing wallet biometric prompts from replacing each other's callbacks.
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> new Thread(r, "GramWalletStorage"));

    private static final CopyOnWriteArrayList<WeakReference<Runnable>> changeListeners = new CopyOnWriteArrayList<>();

    /** The caller must retain the listener strongly for as long as it needs updates. */
    public static synchronized void addChangeListener(Runnable listener) {}

    public static synchronized void removeChangeListener(Runnable listener) {}

    private static void notifyChanged() {}

    private  Context context;
    private  int currentAccount;
    private  String address;
    private  File file;
    private  String aliasPrefix;
    private volatile Exception lastError;

    public GramWalletStorage(Context context, int currentAccount, String address) {}

    public String getAddress() { return null; }

    public int getLastUsage() { return 0; }

    public byte[][] getPublicKeys() { return null; }

    public boolean containsSecretPhrase(byte[] publicKey) { return false; }

    public boolean isProtectedByFingerprint() { return false; }

    /** The void setter/wipe APIs report failures here; their previous committed state survives. */
    public Exception getLastError() { return null; }

    /**
     * Adds/replaces only this public key. Null error means the persisted candidate decrypted
     * byte-for-byte correctly. Crypto, serialization and IO failures return STORAGE_BROKEN.
     * Invalid input, a different owner, cancellation and unavailable auth have distinct errors.
     */
    public void init(long userId, byte[] publicKey, SecretPhrase input, Utilities.Callback<String> whenDone) {}

    /** The callback borrows the phrase; it is wiped as soon as the callback returns. */
    public void getSecretPhrase(byte[] publicKey, Utilities.Callback<SecretPhrase> whenDone) {}

    public void getSecretPhrase(byte[] publicKey, Utilities.Callback<SecretPhrase> whenDone, boolean markUsage) {}

    public void setProtectedByFingerprint(boolean protect) {}

    /** Optional completion overload for settings UIs; same error contract as init. */
    public void setProtectedByFingerprint(boolean protect, Utilities.Callback<String> whenDone) {}

    public void wipeExcept(byte[] publicKey) {}

    public void wipe() {}

    public static void wipeForUser(Context context, int currentAccount, long userId) {}

    public static boolean deviceHasFingerprint(Context context) { return false; }

    public static ArrayList<String> getWallets(Context context, long userId) { return null; }

    static class Wallet {
        long userId;
        int lastUsage;
        boolean locked;
        boolean legacy;
        final LinkedHashMap<String, JSONObject> records = new LinkedHashMap<>();
    }

    private Wallet load() throws Exception {
        if (file.exists()) return parse(readJson(file));
        Wallet wallet = new Wallet();
        SharedPreferences prefs = legacyPrefs();
        wallet.locked = prefs.getBoolean("locked", deviceHasFingerprint(context));
        wallet.userId = prefs.getLong("userId", 0);
        wallet.lastUsage = prefs.getInt("lastUsageDate", 0);
        if (prefs.contains("phrase")) {
            String key = hex(unhex(prefs.getString("pubkey", "")));
            if (key.isEmpty()) throw new IOException("legacy public key missing");
            JSONObject record = new JSONObject();
            record.put("legacy", true);
            record.put("ciphertext", prefs.getString("phrase", null));
            record.put("iv", prefs.getString("iv", null));
            wallet.records.put(key, record);
            wallet.legacy = true;
        }
        return wallet;
    }

    private Wallet parse(JSONObject data) throws Exception {
        if (data.getInt("version") != 2 || !address.equals(data.getString("address"))) throw new IOException("wallet format/address");
        Wallet wallet = new Wallet();
        wallet.userId = data.getLong("userId");
        wallet.lastUsage = data.getInt("lastUsage");
        wallet.locked = data.getBoolean("locked");
        JSONObject records = data.getJSONObject("records");
        Iterator<String> keys = records.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (key.isEmpty() || !key.equals(hex(unhex(key)))) throw new IOException("public key encoding");
            JSONObject record = records.getJSONObject(key);
            wallet.records.put(key, record);
            wallet.legacy |= record.optBoolean("legacy", false);
        }
        return wallet;
    }

    private byte[] serialize(Wallet wallet) throws Exception {
        JSONObject records = new JSONObject();
        for (Map.Entry<String, JSONObject> entry : wallet.records.entrySet()) records.put(entry.getKey(), entry.getValue());
        return new JSONObject().put("version", 2).put("address", address).put("userId", wallet.userId)
                .put("lastUsage", wallet.lastUsage).put("locked", wallet.locked).put("records", records)
                .toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Called under LOCK. No authentication UI/retry is allowed during read-back verification. */
    private void persist(Wallet next, Map<String, SecretPhrase> verify) throws Exception {
        File directory = file.getParentFile();
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("wallet directory");
        byte[] bytes = serialize(next);
        if (bytes.length > MAX_FILE_BYTES) throw new IOException("wallet too large");
        File staging = new File(directory, file.getName() + ".pending");
        try {
            try (FileOutputStream out = new FileOutputStream(staging)) {
                out.write(bytes);
                out.flush();
                out.getFD().sync();
            }
            byte[] stored = readBytes(staging);
            if (!Arrays.equals(bytes, stored)) throw new IOException("wallet read-back mismatch");
            Wallet reread = parse(new JSONObject(new String(stored, StandardCharsets.UTF_8)));
            for (Map.Entry<String, SecretPhrase> entry : verify.entrySet()) {
                byte[] expected = entry.getValue().copyBytes();
                byte[] actual = null;
                try {
                    actual = decrypt(reread, entry.getKey());
                    if (!MessageDigest.isEqual(expected, actual)) throw new IOException("wallet decryption mismatch");
                } finally { Arrays.fill(expected, (byte) 0); if (actual != null) Arrays.fill(actual, (byte) 0); }
            }
            // Same directory/filesystem; rename publishes the verified bytes atomically.
            Os.rename(staging.getAbsolutePath(), file.getAbsolutePath());
            notifyChanged();
        } finally {
            if (staging.exists() && !staging.delete()) FileLog.e(new IOException("wallet staging cleanup"));
        }
    }

    private void migrate(Wallet wallet, String replacingKey, Map<String, SecretPhrase> verify, ArrayList<String> created, long epoch) throws Exception {
        for (String key : new ArrayList<>(wallet.records.keySet())) {
            // A caller supplying this phrase can repair a lost legacy key without decrypting
            // the obsolete ciphertext first. Other public keys must remain recoverable.
            if (key.equals(replacingKey)) continue;
            if (!wallet.records.get(key).optBoolean("legacy", false)) continue;
            SecretPhrase phrase = decryptAuthenticated(wallet, key, epoch);
            verify.put(key, phrase);
            wallet.records.put(key, encrypt(wallet, key, phrase, created, epoch));
        }
        wallet.legacy = false;
    }

    private JSONObject encrypt(Wallet wallet, String publicKey, SecretPhrase phrase, ArrayList<String> created, long epoch) throws Exception {
        String alias = aliasPrefix + UUID.randomUUID();
        created.add(alias); // also clean up a partially generated key
        JSONObject record = new JSONObject().put("alias", alias);
        if (Build.VERSION.SDK_INT >= 23) {
            KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setUserAuthenticationRequired(wallet.locked);
            if (wallet.locked) {
                if (Build.VERSION.SDK_INT >= 30) builder.setUserAuthenticationParameters(AUTH_SECONDS,
                        KeyProperties.AUTH_BIOMETRIC_STRONG | KeyProperties.AUTH_DEVICE_CREDENTIAL);
                else builder.setUserAuthenticationValidityDurationSeconds(AUTH_SECONDS);
                if (Build.VERSION.SDK_INT >= 24) builder.setInvalidatedByBiometricEnrollment(false);
            }
            KeyGenerator generator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
            generator.init(builder.build());
            generator.generateKey();
        } else {
            if (wallet.locked) throw new StorageException("AUTH_UNAVAILABLE");
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA", "AndroidKeyStore");
            generator.initialize(new KeyPairGeneratorSpec.Builder(context).setAlias(alias).setKeySize(2048)
                    .setSubject(new X500Principal("CN=GramWallet")).setSerialNumber(BigInteger.ONE)
                    .setStartDate(new Date(0)).setEndDate(new Date(4102444800000L)).build());
            generator.generateKeyPair();
            byte[] raw = new byte[32];
            new SecureRandom().nextBytes(raw);
            try {
                Cipher wrapper = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                wrapper.init(Cipher.ENCRYPT_MODE, keyStore().getCertificate(alias).getPublicKey());
                record.put("wrappedKey", encode(wrapper.doFinal(raw)));
            } finally { Arrays.fill(raw, (byte) 0); }
        }
        Cipher cipher;
        try { cipher = encryptionCipher(wallet, publicKey, record); }
        catch (Exception e) {
            if (!wallet.locked || !needsAuthentication(e)) throw e;
            authenticate(false, epoch);
            try { cipher = encryptionCipher(wallet, publicKey, record); }
            catch (Exception retry) {
                if (!needsAuthentication(retry)) throw retry;
                authenticate(true, epoch);
                cipher = encryptionCipher(wallet, publicKey, record);
            }
        }
        byte[] plain = phrase.copyBytes();
        try {
            record.put("ciphertext", encode(cipher.doFinal(plain)));
            record.put("iv", encode(cipher.getIV()));
        } finally { Arrays.fill(plain, (byte) 0); }
        return record;
    }

    private Cipher encryptionCipher(Wallet wallet, String publicKey, JSONObject record) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, recordKey(record));
        cipher.updateAAD(aad(wallet, publicKey));
        return cipher;
    }

    private SecretPhrase decryptAuthenticated(Wallet wallet, String key, long epoch) throws Exception {
        byte[] plain;
        try { plain = decrypt(wallet, key); }
        catch (Exception e) {
            if (!wallet.locked || !needsAuthentication(e)) throw e;
            authenticate(false, epoch);
            try { plain = decrypt(wallet, key); }
            catch (Exception retry) {
                if (!needsAuthentication(retry)) throw retry;
                authenticate(true, epoch);
                plain = decrypt(wallet, key);
            }
        }
        try { return new SecretPhrase(plain); }
        finally { Arrays.fill(plain, (byte) 0); }
    }

    byte[] decrypt(Wallet wallet, String publicKey) throws Exception {
        JSONObject record = wallet.records.get(publicKey);
        if (record == null) throw new IOException("record missing");
        if (record.optBoolean("legacy", false)) {
            SecretKey key;
            String software = legacyPrefs().getString("swkey", null);
            if (software != null) {
                key = new SecretKeySpec(Base64.decode(software, Base64.NO_WRAP), "AES");
            } else {
                Key old = keyStore().getKey((wallet.locked ? "gramwallet_lock_" : "gramwallet_free_") + address, null);
                if (!(old instanceof SecretKey)) throw new IOException("legacy key missing");
                key = (SecretKey) old;
            }
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(unhex(record.getString("iv"))));
            return cipher.doFinal(unhex(record.getString("ciphertext")));
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, recordKey(record), new GCMParameterSpec(128, decode(record.getString("iv"))));
        cipher.updateAAD(aad(wallet, publicKey));
        return cipher.doFinal(decode(record.getString("ciphertext")));
    }

    /** Read never generates/replaces an absent or invalidated key. Reopen the keystore each time. */
    private SecretKey recordKey(JSONObject record) throws Exception {
        String alias = record.getString("alias");
        if (!alias.startsWith(aliasPrefix)) throw new IOException("key alias outside wallet");
        Key key = keyStore().getKey(alias, null);
        if (key == null) throw new IOException("keystore key missing");
        if (record.has("wrappedKey")) {
            Cipher wrapper = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            wrapper.init(Cipher.DECRYPT_MODE, key);
            byte[] raw = wrapper.doFinal(decode(record.getString("wrappedKey")));
            try {
                if (raw.length != 32) throw new IOException("wrapped key length");
                return new SecretKeySpec(raw, "AES");
            } finally { Arrays.fill(raw, (byte) 0); }
        }
        if (!(key instanceof SecretKey)) throw new IOException("keystore key type");
        return (SecretKey) key;
    }

    private byte[] aad(Wallet wallet, String publicKey) { return null; }

    private void authenticate(boolean credentialOnly, long epoch) throws Exception {
        synchronized (LOCK) { checkEpoch(epoch); }
        String error = GramWalletStorageAuth.authenticate(file.getAbsolutePath(), credentialOnly, () -> epoch == epoch());
        synchronized (LOCK) { checkEpoch(epoch); }
        if (error != null) throw new StorageException(error);
    }

    private static boolean needsAuthentication(Throwable error) { return false; }

    /** Delete only unreferenced keys AFTER publishing, so failed writes cannot destroy old data. */
    private void cleanup(Wallet committed) {}

    private void cleanupUncommitted(ArrayList<String> created) {}

    private static boolean references(Wallet wallet, String alias) { return false; }

    private static KeyStore keyStore() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        return store;
    }

    private SharedPreferences legacyPrefs() { return null; }
    private static File directory(Context context) { return null; }
    private int now() { return 0; }
    private void failed(Exception e) {}
    private long epoch() { return 0; }
    private void invalidate() {}
    private void checkEpoch(long value) throws StorageException { if (value != epoch()) throw new StorageException("STORAGE_CANCELED"); }
    private void deliver(long epoch, Utilities.Callback<String> callback, String error) {}
    private static class StorageException extends Exception { StorageException(String error) {super(error); } }
    private static String encode(byte[] bytes) { return null; }
    private static byte[] decode(String value) { return null; }
    private static String hex(byte[] bytes) { return null; }
    private static byte[] unhex(String value) throws IOException {
        if (value == null || value.length() % 2 != 0) throw new IOException("hex length");
        byte[] result = new byte[value.length() / 2];
        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(value.charAt(i * 2), 16), low = Character.digit(value.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) throw new IOException("hex digit");
            result[i] = (byte) ((high << 4) | low);
        }
        return result;
    }
    private static String digest(String address) { return null; }
    private static JSONObject readJson(File file) throws Exception { return new JSONObject(new String(readBytes(file), StandardCharsets.UTF_8)); }
    private static byte[] readBytes(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > MAX_FILE_BYTES) throw new IOException("wallet too large");
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }
}
