package com.dimonix.minejv;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String MANIFEST_URL =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout versionList;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(16));
        root.setBackgroundColor(Color.rgb(13, 18, 32));

        TextView title = new TextView(this);
        title.setText("MineJV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Minecraft: Java Edition • Android");
        subtitle.setTextColor(Color.rgb(165, 181, 210));
        subtitle.setTextSize(14);
        root.addView(subtitle);

        status = new TextView(this);
        status.setText("Загружаем официальный список версий…");
        status.setTextColor(Color.rgb(190, 205, 230));
        status.setPadding(0, dp(18), 0, dp(12));
        root.addView(status);

        Button refresh = new Button(this);
        refresh.setText("Обновить список");
        root.addView(refresh);

        ScrollView scroll = new ScrollView(this);
        versionList = new LinearLayout(this);
        versionList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(versionList);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        refresh.setOnClickListener(v -> loadVersions());
        setContentView(root);
        loadVersions();
    }

    private void loadVersions() {
        status.setText("Получаем версии с серверов Mojang…");
        versionList.removeAllViews();

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(MANIFEST_URL).openConnection();
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(12000);
                connection.setRequestProperty("Accept", "application/json");

                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }

                JSONObject manifest = new JSONObject(body.toString());
                JSONArray versions = manifest.getJSONArray("versions");
                runOnUiThread(() -> showVersions(versions));
            } catch (Exception error) {
                runOnUiThread(() -> status.setText(
                        "Не удалось загрузить список. Проверь интернет и нажми «Обновить список»."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void showVersions(JSONArray versions) {
        status.setText("Найдено версий: " + versions.length()
                + " • Официальный манифест Mojang");
        versionList.removeAllViews();

        for (int i = 0; i < versions.length(); i++) {
            JSONObject item = versions.optJSONObject(i);
            if (item == null) continue;

            String id = item.optString("id", "Unknown");
            String type = item.optString("type", "unknown");
            String releaseTime = item.optString("releaseTime", "Дата неизвестна");
            String shortDate = releaseTime.substring(0, Math.min(10, releaseTime.length()));

            TextView row = new TextView(this);
            row.setText(id + "\n" + type.toUpperCase() + "  •  " + shortDate);
            row.setTextColor(Color.WHITE);
            row.setTextSize(15);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(i % 2 == 0
                    ? Color.rgb(27, 37, 58) : Color.rgb(21, 29, 47));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(5);
            versionList.addView(row, params);

            row.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Minecraft " + id)
                    .setMessage("Тип: " + type + "\nДата: " + releaseTime
                            + "\n\nЭто пока каталог версий. Установка и запуск появятся после подключения игрового runtime.")
                    .setPositiveButton("Понятно", null)
                    .show());
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
