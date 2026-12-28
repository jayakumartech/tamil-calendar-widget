package com.jayakumartech.tamilrasiwidget;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Fetches live temperature & weather condition from Open-Meteo (free, no API key, no location permission).
 * Caches the latest badge text in SharedPreferences for instant offline widget rendering.
 */
public final class WeatherHelper {

    public static final class City {
        public final String taName;
        public final String enName;
        public final double lat;
        public final double lon;

        public City(String taName, String enName, double lat, double lon) {
            this.taName = taName;
            this.enName = enName;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public static final City[] CITIES = new City[]{
        new City("சென்னை", "Chennai", 13.0827, 80.2707),
        new City("மதுரை", "Madurai", 9.9252, 78.1198),
        new City("கோயம்புத்தூர்", "Coimbatore", 11.0168, 76.9558),
        new City("திருச்சி", "Trichy", 10.7905, 78.7047),
        new City("சேலம்", "Salem", 11.6643, 78.1460),
        new City("திருநெல்வேலி", "Tirunelveli", 8.7139, 77.7567),
        new City("ஈரோடு", "Erode", 11.3410, 77.7172),
        new City("வேலூர்", "Vellore", 12.9165, 79.1325),
        new City("தஞ்சாவூர்", "Thanjavur", 10.7870, 79.1378),
        new City("தூத்துக்குடி", "Thoothukudi", 8.7642, 78.1348),
        new City("கள்ளக்குறிச்சி", "Kallakurichi", 11.7384, 78.9639),
        new City("பெரம்பலூர்", "Perambalur", 11.2342, 78.8807),
        new City("பெங்களூரு", "Bengaluru", 12.9716, 77.5946)
    };

    public interface Callback {
        void onUpdated(String badgeText);
    }

    private WeatherHelper() {}

    public static City getCity(int index) {
        int safe = Math.max(0, Math.min(CITIES.length - 1, index));
        return CITIES[safe];
    }

    public static void refreshAsync(final Context context, final Callback callback) {
        final Context appCtx = context.getApplicationContext();
        final City city = getCity(WidgetPrefs.getWeatherCityIndex(appCtx));
        final Handler mainHandler = new Handler(Looper.getMainLooper());

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String urlStr = String.format(
                        Locale.US,
                        "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code&timezone=Asia%%2FKolkata",
                        city.lat, city.lon
                );
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    return;
                }

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONObject json = new JSONObject(sb.toString());
                JSONObject current = json.getJSONObject("current");
                int temp = (int) Math.round(current.getDouble("temperature_2m"));
                int code = current.optInt("weather_code", 0);
                String badge = weatherEmoji(code) + " " + temp + "°";

                WidgetPrefs.setWeatherCache(appCtx, badge);
                TamilRasiWidgetProvider.updateAllWidgets(appCtx);

                if (callback != null) {
                    mainHandler.post(() -> callback.onUpdated(badge));
                }
            } catch (Exception ignored) {
                // Keep last cached reading silently when offline.
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static String weatherEmoji(int code) {
        if (code == 0) return "☀️";
        if (code <= 2) return "⛅";
        if (code == 3) return "☁️";
        if (code >= 45 && code <= 48) return "🌫️";
        if (code >= 51 && code <= 67) return "🌧️";
        if (code >= 80 && code <= 82) return "🌦️";
        if (code >= 95) return "⛈️";
        return "⛅";
    }
}
