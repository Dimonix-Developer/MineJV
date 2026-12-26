package com.dimonix.minejv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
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
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("minejv", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(16));
        root.setBackgroundColor(Color.rgb(12, 17, 29));

        TextView title = new TextView(this);
        title.setText("MineJV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("JAVA EDITION  •  ANDROID");
        subtitle.setTextColor(Color.rgb(137, 166, 218));
        subtitle.setTextSize(12);
        subtitle.setPadding(0, dp(3), 0, dp(18));
        root.addView(subtitle);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button graphics = new Button(this);
        graphics.setText("Графика");
        actions.addView(graphics, new LinearLayout.LayoutParams(0, dp(52), 1));
        Button refresh = new Button(this);
        refresh.setText("Обновить");
        actions.addView(refresh, new LinearLayout.LayoutParams(0, dp(52), 1));
        root.addView(actions);

        status = new TextView(this);
        status.setTextColor(Color.rgb(190, 205, 230));
        status.setTextSize(13);
        status.setPadding(0, dp(16), 0, dp(10));
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        versionList = new LinearLayout(this);
        versionList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(versionList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        TextView footer = new TextView(this);
        footer.setText("MineJV • собственный интерфейс проекта");
        footer.setTextColor(Color.rgb(105, 121, 151));
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(10), 0, 0);
        root.addView(footer);

        graphics.setOnClickListener(v -> showGraphicsSettings());
        refresh.setOnClickListener(v -> loadVersions());
        setContentView(root);
        loadVersions();
    }

    private void showGraphicsSettings() {
        String[] choices = {"Авто", "OpenGL ES 3", "OpenGL ES 2", "Vulkan (если поддерживается)"};
        String current = prefs.getString("renderer", "Авто");
        int selected = 0;
        for (int i = 0; i < choices.length; i++) if (choices[i].equals(current)) selected = i;
        new AlertDialog.Builder(this)
                .setTitle("Графический профиль")
                .setSingleChoiceItems(choices, selected, (dialog, which) -> {
                    prefs.edit().putString("renderer", choices[which]).apply();
                    dialog.dismiss();
                    new AlertDialog.Builder(this)
                            .setMessage("Профиль сохранён: " + choices[which]
                                    + "\n\nЭто настройка интерфейса. Реальный рендерер Minecraft подключается отдельно; FPS будет зависеть от устройства и игры.")
                            .setPositiveButton("ОК", null).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void loadVersions() {
        status.setText("Загружаем официальный список версий…");
        versionList.removeAllViews();
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(MANIFEST_URL).openConnection();
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(12000);
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONArray versions = new JSONObject(body.toString()).getJSONArray("versions");
                runOnUiThread(() -> showVersions(versions));
            } catch (Exception error) {
                runOnUiThread(() -> status.setText(
                        "Не удалось загрузить список. Проверь подключение и нажми «Обновить»."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void showVersions(JSONArray versions) {
        status.setText("Официальный каталог Mojang • версий: " + versions.length()
                + "\nГрафический профиль: " + prefs.getString("renderer", "Авто"));
        versionList.removeAllViews();
        for (int i = 0; i < versions.length(); i++) {
            JSONObject item = versions.optJSONObject(i);
            if (item == null) continue;
            String id = item.optString("id", "Unknown");
            String type = item.optString("type", "unknown");
            String date = item.optString("releaseTime", "");
            TextView row = new TextView(this);
            row.setText(id + "\n" + type.toUpperCase() + "  •  "
                    + date.substring(0, Math.min(10, date.length())));
            row.setTextColor(Color.WHITE);
            row.setTextSize(15);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackgroundColor(i % 2 == 0
                    ? Color.rgb(27, 38, 60) : Color.rgb(19, 28, 46));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(5);
            versionList.addView(row, lp);
            row.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Minecraft " + id)
                    .setMessage("Версия: " + id + "\nТип: " + type
                            + "\n\nСейчас MineJV показывает каталог и настройки интерфейса. Игровой модуль Java Edition ещё не подключён.")
                    .setPositiveButton("Понятно", null).show());
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}