package dev.dworks.apps.anexplorer.receiver;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import dev.dworks.apps.anexplorer.misc.LinkedDevicesManager;

/**
 * Receives the target the user picked in the share sheet (Android 5.1+)
 * and remembers it as a linked device.
 */
public class ShareTargetReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        final ComponentName component = intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT);
        if (component == null || component.getPackageName().equals(context.getPackageName())) {
            return;
        }
        String label = component.getShortClassName();
        try {
            final PackageManager pm = context.getPackageManager();
            label = pm.getActivityInfo(component, 0).loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        LinkedDevicesManager.link(context, component, label);
    }
}
