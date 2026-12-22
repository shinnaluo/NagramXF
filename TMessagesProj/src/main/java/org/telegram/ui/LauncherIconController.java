package org.telegram.ui;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;

public class LauncherIconController {
    // Disabled by default; an existing launcher override can keep one active across an update.
    private static final String[] RETIRED_ALIASES = {
            "DefaultIcon", "GoogleIcon", "ColorfulIcon", "DarkGreenIcon", "NeonIcon", "NielloIcon", "BlueIcon", "BlurBlueIcon", "ImprintIcon"
    };

    private static LauncherIcon pendingSplashIcon;

    public static void tryFixLauncherIconIfNeeded() {
        LauncherIcon active = null;
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isEnabled(icon)) {
                active = icon;
                break;
            }
        }
        if (active == null || (!BuildConfig.CANARY && active == LauncherIcon.DUET)) {
            setIcon(LauncherIcon.BRAND);
        } else if (active != LauncherIcon.BRAND && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // An icon selected before the splash theme was available also needs synchronization.
            pendingSplashIcon = active;
        }
        // Restore a visible launcher before retiring the previous entry.
        Context ctx = ApplicationLoader.applicationContext;
        PackageManager pm = ctx.getPackageManager();
        for (String key : RETIRED_ALIASES) {
            ComponentName component = new ComponentName(ctx.getPackageName(), "org.telegram.messenger." + key);
            if (pm.getComponentEnabledSetting(component) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(component, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
            }
        }
    }

    public static boolean isEnabled(LauncherIcon icon) {
        Context ctx = ApplicationLoader.applicationContext;
        int i = ctx.getPackageManager().getComponentEnabledSetting(icon.getComponentName(ctx));
        return i == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                || (i == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == LauncherIcon.BRAND);
    }

    public static void setIcon(LauncherIcon icon) {
        Context ctx = ApplicationLoader.applicationContext;
        PackageManager pm = ctx.getPackageManager();
        // Keep a launcher entry available throughout the switch.
        int state = icon == LauncherIcon.BRAND ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        pm.setComponentEnabledSetting(icon.getComponentName(ctx), state, PackageManager.DONT_KILL_APP);
        for (LauncherIcon i : LauncherIcon.values()) {
            if (i != icon && isEnabled(i)) {
                pm.setComponentEnabledSetting(i.getComponentName(ctx), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingSplashIcon = icon;
            applyPendingSplashTheme(LaunchActivity.instance);
        }
    }

    static void applyPendingSplashTheme(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || pendingSplashIcon == null || activity == null || activity.isDestroyed()) return;
        try {
            activity.getSplashScreen().setSplashScreenTheme(pendingSplashIcon.splashTheme());
            pendingSplashIcon = null;
        } catch (RuntimeException e) {
            FileLog.e(e);
        }
    }

    public enum LauncherIcon {
        // Keep the default component name stable so upgrades preserve launcher overrides.
        BRAND("DarkBlueIcon", BuildConfig.CANARY ? R.drawable.nxf_canary_bg : R.drawable.nxf_azure_bg,
                R.drawable.nxf_duet_fg,
                BuildConfig.CANARY ? R.string.AppIconCanary : R.string.AppIconOriginal),
        DUET("DuetIcon", R.drawable.nxf_azure_bg, R.drawable.nxf_duet_fg, R.string.AppIconOriginal),
        FOLD("FoldIcon", R.drawable.nxf_fold_bg, R.drawable.nxf_fold_fg, R.string.AppIconFold),
        LOOP("LoopIcon", R.color.nxf_loop_bg, R.drawable.nxf_loop_fg, R.string.AppIconLoop),
        SWALLOW("SwallowIcon", R.color.nxf_swallow_bg, R.drawable.nxf_swallow_fg, R.string.AppIconSwallow),
        COURIER("CourierIcon", R.color.nxf_courier_bg, R.drawable.nxf_courier_fg, R.string.AppIconCourier),
        TYPE("TypeIcon", R.color.nxf_type_bg, R.drawable.nxf_type_fg, R.string.AppIconType),
        TELEGRAM("TelegramIcon", R.drawable.icon_background, R.mipmap.icon_foreground, R.string.AppIconTelegram),
        VINTAGE("VintageIcon", R.drawable.icon_6_background_sa, R.mipmap.icon_6_foreground_sa, R.string.AppIconVintage),
        AQUA("AquaIcon", R.drawable.icon_4_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconAqua),
        PREMIUM("PremiumIcon", R.drawable.icon_3_background_sa, R.mipmap.icon_3_foreground_sa, R.string.AppIconPremium),
        TURBO("TurboIcon", R.drawable.icon_5_background_sa, R.mipmap.icon_5_foreground_sa, R.string.AppIconTurbo),
        NOX("NoxIcon", R.mipmap.icon_2_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconNox);

        public final String key;
        public final int background;
        public final int foreground;
        public final int title;
        public final boolean premium;

        private ComponentName componentName;

        int splashTheme() {
            return switch (this) {
                case BRAND -> 0; // Restore the manifest theme, including the canary brand artwork.
                case DUET -> R.style.Theme_TMessages_Start_Duet;
                case FOLD -> R.style.Theme_TMessages_Start_Fold;
                case LOOP -> R.style.Theme_TMessages_Start_Loop;
                case SWALLOW -> R.style.Theme_TMessages_Start_Swallow;
                case COURIER -> R.style.Theme_TMessages_Start_Courier;
                case TYPE -> R.style.Theme_TMessages_Start_Type;
                case TELEGRAM -> R.style.Theme_TMessages_Start_Telegram;
                case VINTAGE -> R.style.Theme_TMessages_Start_Vintage;
                case AQUA -> R.style.Theme_TMessages_Start_Aqua;
                case PREMIUM -> R.style.Theme_TMessages_Start_Premium;
                case TURBO -> R.style.Theme_TMessages_Start_Turbo;
                case NOX -> R.style.Theme_TMessages_Start_Nox;
            };
        }

        public ComponentName getComponentName(Context ctx) {
            if (componentName == null) {
                componentName = new ComponentName(ctx.getPackageName(), "org.telegram.messenger." + key);
            }
            return componentName;
        }

        LauncherIcon(String key, int background, int foreground, int title) {
            this(key, background, foreground, title, false);
        }

        LauncherIcon(String key, int background, int foreground, int title, boolean premium) {
            this.key = key;
            this.background = background;
            this.foreground = foreground;
            this.title = title;
            this.premium = premium;
        }
    }
}
