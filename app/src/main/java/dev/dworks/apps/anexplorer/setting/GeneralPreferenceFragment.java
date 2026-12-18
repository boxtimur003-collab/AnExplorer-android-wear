package dev.dworks.apps.anexplorer.setting;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.Preference.OnPreferenceClickListener;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dev.dworks.apps.anexplorer.R;
import dev.dworks.apps.anexplorer.misc.LinkedDevicesManager;

import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_FILE_HIDDEN;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_FILE_SIZE;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_FILE_THUMBNAIL;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_FOLDER_SIZE;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_PIN_ENABLED;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_PIN_SET;
import static dev.dworks.apps.anexplorer.setting.SettingsActivity.KEY_RECENT_MEDIA;

public class GeneralPreferenceFragment extends PreferenceFragment implements OnPreferenceClickListener {

	private static final String KEY_RESET = "resetSettings";
	public static final String KEY_LIFETIME = "lifetimeSubscription";
	// the PIN lock must not be removable by a simple "reset"
	private static final List<String> KEEP_KEYS = Arrays.asList("pin", KEY_PIN_ENABLED, KEY_PIN_SET, KEY_LIFETIME);

	public GeneralPreferenceFragment() {
	}

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		addPreferencesFromResource(R.xml.pref_general);
		findPreference(KEY_FILE_SIZE).setOnPreferenceClickListener(this);
		findPreference(KEY_FOLDER_SIZE).setOnPreferenceClickListener(this);
		findPreference(KEY_FILE_THUMBNAIL).setOnPreferenceClickListener(this);
		findPreference(KEY_FILE_HIDDEN).setOnPreferenceClickListener(this);
		findPreference(KEY_RECENT_MEDIA).setOnPreferenceClickListener(this);
		findPreference(KEY_RESET).setOnPreferenceClickListener(this);
		findPreference(KEY_LIFETIME).setOnPreferenceClickListener(this);
		updateLifetimeSummary();
	}

	@Override
	public boolean onPreferenceClick(Preference preference) {
		if (KEY_RESET.equals(preference.getKey())) {
			confirmReset();
			return true;
		}
		if (KEY_LIFETIME.equals(preference.getKey())) {
			PreferenceManager.getDefaultSharedPreferences(getActivity())
					.edit().putBoolean(KEY_LIFETIME, true).commit();
			updateLifetimeSummary();
			Toast.makeText(getActivity(), R.string.pref_lifetime_done, Toast.LENGTH_SHORT).show();
			return true;
		}
		SettingsActivity.logSettingEvent(preference.getKey());
		return false;
	}

	private void updateLifetimeSummary() {
		final boolean lifetime = PreferenceManager.getDefaultSharedPreferences(getActivity())
				.getBoolean(KEY_LIFETIME, false);
		findPreference(KEY_LIFETIME).setSummary(
				lifetime ? R.string.pref_lifetime_active : R.string.pref_lifetime_summary);
	}

	private void confirmReset() {
		new AlertDialog.Builder(getActivity())
				.setMessage(R.string.pref_reset_confirm)
				.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						resetAll();
					}
				})
				.setNegativeButton(android.R.string.cancel, null)
				.show();
	}

	private void resetAll() {
		final Context context = getActivity();
		if (context == null) return;
		final SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		final SharedPreferences.Editor editor = prefs.edit();
		for (String key : new ArrayList<>(prefs.getAll().keySet())) {
			if (!KEEP_KEYS.contains(key)) {
				editor.remove(key);
			}
		}
		editor.commit();
		LinkedDevicesManager.clear(context);
		Toast.makeText(context, R.string.pref_reset_done, Toast.LENGTH_SHORT).show();
		getActivity().recreate();
	}
}
