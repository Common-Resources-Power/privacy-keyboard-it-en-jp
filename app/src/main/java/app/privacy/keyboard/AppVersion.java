package app.privacy.keyboard;

import android.content.Context;
import android.content.pm.PackageInfo;

/** Reads the installed package version; never hard-coded in the UI. */
final class AppVersion {
    private AppVersion() {
    }

    static String current(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (info.versionName != null && !info.versionName.trim().isEmpty()) {
                return info.versionName;
            }
        } catch (Exception ignored) {
        }
        return "—";
    }
}
