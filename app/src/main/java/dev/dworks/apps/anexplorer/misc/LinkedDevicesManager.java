package dev.dworks.apps.anexplorer.misc;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Remembers the targets (devices / apps such as Bluetooth or Nearby Share) that
 * a file was sent to, so they can be offered first next time and shown in the
 * "Linked devices" section of the navigation drawer.
 */
public class LinkedDevicesManager {

    private static final String PREFS_NAME = "linked_devices";
    private static final String KEY_DEVICES = "devices";
    private static final int MAX_DEVICES = 10;

    public static class LinkedDevice {
        public final ComponentName component;
        public final String label;
        public final long lastUsed;

        LinkedDevice(ComponentName component, String label, long lastUsed) {
            this.component = component;
            this.label = label;
            this.lastUsed = lastUsed;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized List<LinkedDevice> getAll(Context context) {
        final List<LinkedDevice> result = new ArrayList<>();
        try {
            final JSONArray array = new JSONArray(prefs(context).getString(KEY_DEVICES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                final JSONObject item = array.getJSONObject(i);
                final ComponentName component =
                        ComponentName.unflattenFromString(item.getString("component"));
                if (component != null) {
                    result.add(new LinkedDevice(component, item.optString("label", ""),
                            item.optLong("last", 0)));
                }
            }
        } catch (JSONException ignored) {
        }
        Collections.sort(result, new Comparator<LinkedDevice>() {
            @Override
            public int compare(LinkedDevice a, LinkedDevice b) {
                return Long.compare(b.lastUsed, a.lastUsed);
            }
        });
        return result;
    }

    /** Adds the target, or only refreshes its "last used" time if it is already linked. */
    public static synchronized void link(Context context, ComponentName component, String label) {
        final List<LinkedDevice> devices = getAll(context);
        final List<LinkedDevice> updated = new ArrayList<>();
        updated.add(new LinkedDevice(component, label, System.currentTimeMillis()));
        for (LinkedDevice device : devices) {
            if (!device.component.equals(component)) {
                updated.add(device);
            }
        }
        save(context, updated.size() > MAX_DEVICES ? updated.subList(0, MAX_DEVICES) : updated);
    }

    public static synchronized void unlink(Context context, ComponentName component) {
        final List<LinkedDevice> updated = new ArrayList<>();
        for (LinkedDevice device : getAll(context)) {
            if (!device.component.equals(component)) {
                updated.add(device);
            }
        }
        save(context, updated);
    }

    public static synchronized void clear(Context context) {
        prefs(context).edit().remove(KEY_DEVICES).apply();
    }

    private static void save(Context context, List<LinkedDevice> devices) {
        final JSONArray array = new JSONArray();
        try {
            for (LinkedDevice device : devices) {
                final JSONObject item = new JSONObject();
                item.put("component", device.component.flattenToString());
                item.put("label", device.label);
                item.put("last", device.lastUsed);
                array.put(item);
            }
        } catch (JSONException ignored) {
        }
        prefs(context).edit().putString(KEY_DEVICES, array.toString()).apply();
    }
}
