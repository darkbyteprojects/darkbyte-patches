package app.darkbyte.samsungcapture;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class EntireScreenOnly {
    static final String KEY = "key_entire_screen_only";

    private EntireScreenOnly() {
    }

    /** Called from SettingsFragment.onCreate right after addPreferencesFromResource. */
    public static void setup(Object fragment) {
        try {
            Context context = (Context) fragment.getClass().getMethod("getContext").invoke(fragment);
            if (context == null) return;

            Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);
            Object pref = findPref.invoke(fragment, KEY);
            if (pref == null) return;

            SharedPreferences prefs = context.getSharedPreferences("darkbyte", Context.MODE_PRIVATE);
            boolean enabled = prefs.getBoolean(ConsentActivity.PREF_ENTIRE_SCREEN_ONLY, true);

            pref.getClass().getMethod("setChecked", boolean.class).invoke(pref, enabled);

            Class<?> listenerClass = Class.forName(
                    "androidx.preference.Preference$OnPreferenceChangeListener",
                    false,
                    pref.getClass().getClassLoader()
            );
            Object listener = Proxy.newProxyInstance(
                    listenerClass.getClassLoader(),
                    new Class<?>[]{listenerClass},
                    (proxy, method, args) -> {
                        if ("onPreferenceChange".equals(method.getName()) && args != null && args.length == 2) {
                            boolean value = args[1] instanceof Boolean && (Boolean) args[1];
                            prefs.edit().putBoolean(ConsentActivity.PREF_ENTIRE_SCREEN_ONLY, value).apply();
                            return true;
                        }
                        if ("equals".equals(method.getName())) return proxy == args[0];
                        if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                        if ("toString".equals(method.getName())) return "EntireScreenOnlyListener";
                        return null;
                    }
            );
            pref.getClass().getMethod("setOnPreferenceChangeListener", listenerClass).invoke(pref, listener);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(Projection.TAG, "entire screen only toggle setup failed", e);
        }
    }
}