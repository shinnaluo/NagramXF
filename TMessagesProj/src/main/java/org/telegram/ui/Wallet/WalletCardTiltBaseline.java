package org.telegram.ui.Wallet;

final class WalletCardTiltBaseline {

    private static final long RECENTER_DELAY_NANOS = 1_000_000_000L;
    private static final float STATIONARY_RADIUS_RATIO = 0.075f;
    private static final float RECENTER_TIME_CONSTANT_SECONDS = 1.0f;
    private static final float MAX_FRAME_SECONDS = 0.1f;

    private  float maxRotationDegrees;

    private boolean hasSensorPose;
    private float sensorRotationX;
    private float sensorRotationY;
    private float baselineRotationX;
    private float baselineRotationY;
    private float stationaryAnchorX;
    private float stationaryAnchorY;
    private long stationarySinceNanos;
    private long latestSensorTimestampNanos;
    private long lastFrameNanos;

    WalletCardTiltBaseline(float maxRotationDegrees) {}

    void reset() {}

    void setSensorRotation(float rotationX, float rotationY, long timestampNanos) {}

    void update(long frameTimeNanos) {}

    float getRotationX() { return 0; }

    float getRotationY() { return 0; }

    private float clamp(float value) { return 0; }
}
