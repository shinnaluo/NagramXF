package org.telegram.ui.Wallet;

import android.opengl.Matrix;

/** Pure matrix math shared by the Canvas face and its simulated depth; no GL context. */
final class WalletCardProjection {
    private static final float FIELD_OF_VIEW = 10.4f;
    private static final float CAMERA_DISTANCE = 6.70f;
    private static final float CARD_ASPECT = 1.64f;
    private static final float MODEL_SCALE = 0.965f;
    private static final float MODEL_HALF_WIDTH = WalletCardGeometry.HALF_WIDTH;
    private static final float FRONT_FACE_X = -WalletCardGeometry.HALF_THICKNESS;
    private static final float BACK_FACE_X = WalletCardGeometry.HALF_THICKNESS;
    private static void setProjectionMatrix(
            float[] matrix,
            int width,
            int height
    ) {}

    private static void setViewMatrix(float[] matrix) {}

    private static void setModelMatrix(
            float[] matrix,
            float rotationX,
            float rotationY
    ) {}


        private final float[] projectionMatrix = new float[16];
        private final float[] viewMatrix = new float[16];
        private final float[] modelMatrix = new float[16];
        private final float[] viewModelMatrix = new float[16];
        private final float[] mvpMatrix = new float[16];
        private final float[] point = new float[4];
        private final float[] clipPoint = new float[4];

        void project(
                int width,
                int height,
                float rotationX,
                float rotationY,
                boolean back,
                float[] result
        ) {}

        /** Project matching front/back contour points using the MVP prepared by project(). */
        void projectDepthContour(int width, int height, float[] uv, float[] front, float[] back, float[] depth) {}

        private float projectPoint(
                float x,
                float y,
                float z,
                int width,
                int height,
                float[] result,
                int offset
        ) { return 0; }
    
}
