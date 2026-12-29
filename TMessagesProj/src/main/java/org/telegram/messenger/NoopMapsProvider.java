package org.telegram.messenger;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.location.Location;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Keep;
import androidx.core.util.Consumer;

import java.util.List;

/**
 * Maps are removed from this build: neither MapLibre (libmaplibre.so) nor Google Maps
 * (play-services-maps) is packaged any more. Every map surface receives a placeholder view
 * that only shows a short notice, so the location picker, live location and story location
 * entry points still open instead of crashing.
 */
@Keep
public class NoopMapsProvider implements IMapsProvider {

    private static final String UNAVAILABLE_TEXT = "Maps are unavailable in this build";

    @Override
    public void initializeMaps(Context context) {
    }

    @Override
    public IMapView onCreateMapView(Context context) {
        return new NoopMapView(context);
    }

    @Override
    public IMarkerOptions onCreateMarkerOptions(IMapView imapView) {
        return new NoopMarkerOptions();
    }

    @Override
    public ICircleOptions onCreateCircleOptions() {
        return new NoopCircleOptions();
    }

    @Override
    public ILatLngBoundsBuilder onCreateLatLngBoundsBuilder() {
        return new NoopLatLngBoundsBuilder();
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLng(LatLng latLng) {
        return NoopCameraUpdate.INSTANCE;
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngZoom(LatLng latLng, float zoom) {
        return NoopCameraUpdate.INSTANCE;
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngBounds(ILatLngBounds bounds, int padding) {
        return NoopCameraUpdate.INSTANCE;
    }

    @Override
    public IMapStyleOptions loadRawResourceStyle(Context context, int resId) {
        return null;
    }

    @Override
    public String getMapsAppPackageName() {
        return null;
    }

    @Override
    public int getInstallMapsString() {
        return 0;
    }

    private static final class NoopMapView implements IMapView {
        private final FrameLayout view;

        NoopMapView(Context context) {
            view = new FrameLayout(context);
            TextView text = new TextView(context);
            text.setText(UNAVAILABLE_TEXT);
            text.setTextColor(Color.GRAY);
            text.setGravity(Gravity.CENTER);
            view.addView(text, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        }

        @Override
        public View getView() {
            return view;
        }

        @Override
        public void getMapAsync(Consumer<IMap> callback) {
            if (callback != null) {
                final IMap map = NoopMap.INSTANCE;
                view.post(() -> callback.accept(map));
            }
        }

        @Override
        public void onResume() {
        }

        @Override
        public void onPause() {
        }

        @Override
        public void onCreate(Bundle savedInstance) {
        }

        @Override
        public void onDestroy() {
        }

        @Override
        public void onLowMemory() {
        }

        @Override
        public void setOnDispatchTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
        }

        @Override
        public void setOnInterceptTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
        }

        @Override
        public void setOnLayoutListener(Runnable callback) {
        }
    }

    private static final class NoopMap implements IMap {
        static final NoopMap INSTANCE = new NoopMap();
        private final IUISettings uiSettings = new NoopUiSettings();
        private final IProjection projection = latLng -> new Point(0, 0);

        @Override
        public void setMapType(int mapType) {
        }

        @Override
        public void animateCamera(ICameraUpdate update) {
        }

        @Override
        public void animateCamera(ICameraUpdate update, ICancelableCallback callback) {
            if (callback != null) {
                callback.onFinish();
            }
        }

        @Override
        public void animateCamera(ICameraUpdate update, int duration, ICancelableCallback callback) {
            if (callback != null) {
                callback.onFinish();
            }
        }

        @Override
        public void moveCamera(ICameraUpdate update) {
        }

        @Override
        public float getMaxZoomLevel() {
            return 22f;
        }

        @Override
        public float getMinZoomLevel() {
            return 3f;
        }

        @Override
        public void setMyLocationEnabled(boolean enabled) {
        }

        @Override
        public IUISettings getUiSettings() {
            return uiSettings;
        }

        @Override
        public void setOnCameraIdleListener(Runnable callback) {
        }

        @Override
        public void setOnCameraMoveStartedListener(OnCameraMoveStartedListener onCameraMoveStartedListener) {
        }

        @Override
        public CameraPosition getCameraPosition() {
            return new CameraPosition(new LatLng(0, 0), 15f);
        }

        @Override
        public void setOnMapLoadedCallback(Runnable callback) {
        }

        @Override
        public IProjection getProjection() {
            return projection;
        }

        @Override
        public void setPadding(int left, int top, int right, int bottom) {
        }

        @Override
        public void setMapStyle(IMapStyleOptions style) {
        }

        @Override
        public IMarker addMarker(IMarkerOptions markerOptions) {
            return new NoopMarker();
        }

        @Override
        public void setOnMyLocationChangeListener(Consumer<Location> callback) {
        }

        @Override
        public void setOnMarkerClickListener(OnMarkerClickListener markerClickListener) {
        }

        @Override
        public void setOnCameraMoveListener(Runnable callback) {
        }

        @Override
        public ICircle addCircle(ICircleOptions circleOptions) {
            return new NoopCircle();
        }
    }

    private static final class NoopUiSettings implements IUISettings {
        @Override
        public void setZoomControlsEnabled(boolean enabled) {
        }

        @Override
        public void setMyLocationButtonEnabled(boolean enabled) {
        }

        @Override
        public void setCompassEnabled(boolean enabled) {
        }
    }

    private static final class NoopMarker implements IMarker {
        private Object tag;
        private LatLng position = new LatLng(0, 0);

        @Override
        public Object getTag() {
            return tag;
        }

        @Override
        public void setTag(Object tag) {
            this.tag = tag;
        }

        @Override
        public LatLng getPosition() {
            return position;
        }

        @Override
        public void setPosition(LatLng latLng) {
            if (latLng != null) {
                position = latLng;
            }
        }

        @Override
        public void setRotation(float rotation) {
        }

        @Override
        public void setIcon(Resources resources, Bitmap bitmap) {
        }

        @Override
        public void setIcon(Resources resources, int resId) {
        }

        @Override
        public void remove() {
        }
    }

    private static final class NoopMarkerOptions implements IMarkerOptions {
        @Override
        public IMarkerOptions position(LatLng latLng) {
            return this;
        }

        @Override
        public IMarkerOptions icon(Resources resources, Bitmap bitmap) {
            return this;
        }

        @Override
        public IMarkerOptions icon(Resources resources, int resId) {
            return this;
        }

        @Override
        public IMarkerOptions anchor(float lat, float lng) {
            return this;
        }

        @Override
        public IMarkerOptions title(String title) {
            return this;
        }

        @Override
        public IMarkerOptions snippet(String snippet) {
            return this;
        }

        @Override
        public IMarkerOptions flat(boolean flat) {
            return this;
        }
    }

    private static final class NoopCircle implements ICircle {
        private double radius;

        @Override
        public void setStrokeColor(int color) {
        }

        @Override
        public void setFillColor(int color) {
        }

        @Override
        public void setRadius(double radius) {
            this.radius = radius;
        }

        @Override
        public double getRadius() {
            return radius;
        }

        @Override
        public void setCenter(LatLng latLng) {
        }

        @Override
        public void remove() {
        }
    }

    private static final class NoopCircleOptions implements ICircleOptions {
        @Override
        public ICircleOptions center(LatLng latLng) {
            return this;
        }

        @Override
        public ICircleOptions radius(double radius) {
            return this;
        }

        @Override
        public ICircleOptions strokeColor(int color) {
            return this;
        }

        @Override
        public ICircleOptions fillColor(int color) {
            return this;
        }

        @Override
        public ICircleOptions strokePattern(List<PatternItem> patternItems) {
            return this;
        }

        @Override
        public ICircleOptions strokeWidth(int width) {
            return this;
        }
    }

    private static final class NoopLatLngBoundsBuilder implements ILatLngBoundsBuilder {
        private LatLng last = new LatLng(0, 0);

        @Override
        public ILatLngBoundsBuilder include(LatLng latLng) {
            if (latLng != null) {
                last = latLng;
            }
            return this;
        }

        @Override
        public ILatLngBounds build() {
            final LatLng center = last;
            return () -> center;
        }
    }

    private static final class NoopCameraUpdate implements ICameraUpdate {
        static final NoopCameraUpdate INSTANCE = new NoopCameraUpdate();
    }
}
