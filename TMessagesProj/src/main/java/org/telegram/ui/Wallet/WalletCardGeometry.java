package org.telegram.ui.Wallet;

import android.graphics.Path;

/** Face bounds and corner radius from the card_*.binobj meshes, in model units. */
final class WalletCardGeometry {
    static final float HALF_WIDTH = 1.0f;
    static final float TOP = 0.618561f;
    static final float BOTTOM = -0.593561f;
    static final float HALF_THICKNESS = 0.0125f;
    private static final float CORNER_RADIUS = 0.15f;

    static float radiusX(float width) { return 0; }

    static float radiusY(float height) { return 0; }

    static void setFacePath(Path path, float width, float height) {}
}
