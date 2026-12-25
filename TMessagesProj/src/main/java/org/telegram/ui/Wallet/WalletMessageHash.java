package org.telegram.ui.Wallet;

import org.telegram.messenger.Utilities;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * The normalised hash of a signed external message (TEP-467): the hash of the message with no source, no import fee, no
 * StateInit and the body in a reference. toncenter and tonapi have it as `hash_norm`, and a widget's bot takes it as
 * `msg_hash` (widget-sandbox docs/sdk-v1.md §5.13). `updateSentWalletTransaction.msg_hash` is the message's plain hash, and
 * the engine does not give this one out with a prepared transfer.
 */
final class WalletMessageHash {

    private static final int MAX_REFS = 4;
    private static final int NORMALIZED_BITS = 2 + 2 + 267 + 4 + 1 + 1;

    private WalletMessageHash() {}

    /** 64 lowercase hex digits; null if the bag of cells isn't an external message to a standard address. */
    static String normalized(byte[] boc) { return null; }

    /** The reference that holds the message's body, or -1 if the root isn't `ext_in_msg_info` with its body in a reference. */
    private static int bodyOf(byte[] root, int[] refs) { return 0; }

    private static boolean bit(byte[] data, int at) { return false; }

    private static void setBit(byte[] data, int at) {}

    private static long uint(ByteBuffer in, int size) { return 0; }
}
