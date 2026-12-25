package org.telegram.ui.Wallet;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

/**
 * Minimal TON bag-of-cells helper: builds a StateInit BOC from separate code and data BOCs (the server sends
 * payments.starGiftOnchainOfferTxInitState as two cells, the engine takes one StateInit BOC). Cells are copied
 * byte for byte; only the new root is created.
 */
public final class TonBoc {

    private TonBoc() {}

    private static final int MAGIC = 0xb5ee9c72;

    private static final class Cell {
        int d1, d2;
        byte[] data;
        int[] refs;
    }

    /** One parsed bag: cells in serialization order and the index of the (single) root. */
    private static final class Bag {
        ArrayList<Cell> cells = new ArrayList<>();
        int root;
    }

    /**
     * StateInit = split_depth:(Maybe) special:(Maybe TickTock) code:(Maybe ^Cell) data:(Maybe ^Cell) library:(Maybe ^Cell).
     * Either part may be null.
     */
    public static byte[] stateInit(byte[] code, byte[] data) { return null; }

    // Appends a bag's cells after the existing ones, shifting its reference indices; returns its root's new index.
    private static int append(ArrayList<Cell> cells, Bag bag) { return 0; }

    private static Bag parse(byte[] boc) { return null; }

    private static byte[] serialize(ArrayList<Cell> cells) { return null; }

    private static int bytesFor(int value) { return 0; }

    private static int readInt(byte[] b, int p, int size) { return 0; }

    private static void writeInt(ByteArrayOutputStream out, int value, int size) {}

    private static int[] crcTable;

    private static int crc32c(byte[] data) { return 0; }
}
