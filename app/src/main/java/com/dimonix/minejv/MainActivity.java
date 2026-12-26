package com.dimonix.minejv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String MANIFEST_URL =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final int PICK_FILE = 4102;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private LinearLayout versionList;
    private TextView status;
    private SharedPreferences prefs;
    private String pendingKind = "mods";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("minejv", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(26), dp(18), dp(14));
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
        subtitle.setPadding(0, dp(3), 0, dp(14));
        root.addView(subtitle);

        LinearLayout primary = new LinearLayout(this);
        primary.setOrientation(LinearLayout.HORIZONTAL);
        addButton(primary, "Графика", v -> showGraphicsSettings());
        addButton(primary, "Моды", v -> showFiles("mods"));
        root.addView(primary);

        LinearLayout secondary = new LinearLayout(this);
        secondary.setOrientation(LinearLayout.HORIZONTAL);
        addButton(secondary, "Шейдеры", v -> showFiles("shaderpacks"));
        addButton(secondary, "Ресурспаки", v -> showFiles("resourcepacks"));
        root.addView(secondary);

        status = new TextView(this);
        status.setTextColor(Color.rgb(190, 205, 230));
        status.setTextSize(13);
        status.setPadding(0, dp(14), 0, dp(8));
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        versionList = new LinearLayout(this);
        versionList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(versionList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        TextView footer = new TextView(this);
        footer.setText("MineJV • импорт модов и пакетов");
        footer.setTextColor(Color.rgb(105, 121, 151));
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(10), 0, 0);
        root.addView(footer);

        setContentView(root);
        loadVersions();
    }

    private void addButton(LinearLayout parent, String label,
                           android.view.View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(listener);
        parent.addView(b, new LinearLayout.LayoutParams(0, dp(50), 1));
    }

    private File getFolder(String kind) {
        File folder = new File(getFilesDir(), "minecraft/" + kind);
        if (!folder.exists()) folder.mkdirs();
        return folder;
    }

    private void showGraphicsSettings() {
        String[] choices = {"Авто", "OpenGL ES 3", "OpenGL ES 2", "Vulkan (если поддерживается)"};
        String current = prefs.getString("renderer", "Авто");
        int selected = 0;
        for (int i = 0; i < choices.length; i++) if (choices[i].equals(current)) selected = i;

        LinearLayout content = new LinearLayout(this);
        content.setPadding(dp(20), dp(8), dp(20), dp(8));
        content.setOrientation(LinearLayout.VERTICAL);
        TextView note = new TextView(this);
        note.setText("Профиль графики и дистанция прорисовки. Пока это сохраняемые настройки MineJV; они начнут влиять на игровой рендерер после подключения Java runtime.");
        note.setTextColor(Color.DKGRAY);
        content.addView(note);

        TextView distanceLabel = new TextView(this);
        distanceLabel.setText("Дистанция прорисовки: " + prefs.getInt("distance", 8));
        distanceLabel.setTextColor(Color.DKGRAY);
        distanceLabel.setPadding(0, dp(12), 0, 0);
        content.addView(distanceLabel);
        SeekBar distance = new SeekBar(this);
        distance.setMax(24);
        distance.setProgress(prefs.getInt("distance", 8));
        distance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                distanceLabel.setText("Дистанция прорисовки: " + Math.max(2, p));
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                prefs.edit().putInt("distance", Math.max(2, s.getProgress())).apply();
            }
        });
        content.addView(distance);

        new AlertDialog.Builder(this).setTitle("Графические настройки")
                .setSingleChoiceItems(choices, selected, (dialog, which) -> {
                    prefs.edit().putString("renderer", choices[which]).apply();
                    dialog.dismiss();
                    showGraphicsSettings();
                })
                .setView(content)
                .setNegativeButton("Закрыть", null).show();
    }

    private void showFiles(String kind) {
        File folder = getFolder(kind);
        File[] files = folder.listFiles();
        String title = kind.equals("mods") ? "Моды (.jar)" :
                kind.equals("shaderpacks") ? "Шейдеры (.zip)" : "Пакеты ресурсов (.zip)";
        String[] names = files == null ? new String[0] : new String[files.length];
        for (int i = 0; i < names.length; i++) names[i] = files[i].getName();

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(8), dp(16), dp(4));
        TextView help = new TextView(this);
        help.setText("Файлы хранятся внутри MineJV. Нажми на файл и удерживай, чтобы удалить.");
        help.setTextColor(Color.DKGRAY);
        panel.addView(help);
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        if (names.length == 0) {
            TextView empty = new TextView(this);
            empty.setText("Пока ничего не добавлено.");
            empty.setPadding(0, dp(14), 0, dp(14));
            empty.setTextColor(Color.DKGRAY);
            list.addView(empty);
        }
        for (File file : files == null ? new File[0] : files) {
            TextView item = new TextView(this);
            item.setText("📦  " + file.getName());
            item.setTextColor(Color.BLACK);
            item.setPadding(dp(8), dp(12), dp(8), dp(12));
            item.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setTitle("Удалить файл?")
                        .setMessage(file.getName())
                        .setNegativeButton("Отмена", null)
                        .setPositiveButton("Удалить", (d, w) -> {
                            if (file.delete()) Toast.makeText(this, "Файл удалён", Toast.LENGTH_SHORT).show();
                            showFiles(kind);
                        }).show();
                return true;
            });
            list.addView(item);
        }
        scroll.addView(list);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, dp(220)));

        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title)
                .setView(panel)
                .setNeutralButton("Добавить файл", (d, w) -> pickFile(kind))
                .setPositiveButton("Готово", null).create();
        dialog.show();
    }

    private void pickFile(String kind) {
        pendingKind = kind;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_FILE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_FILE || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = getDisplayName(uri);
        String lower = name.toLowerCase();
        boolean valid = pendingKind.equals("mods") ? lower.endsWith(".jar") : lower.endsWith(".zip");
        if (!valid) {
            Toast.makeText(this, pendingKind.equals("mods")
                    ? "Для модов нужен файл .jar" : "Для этих пакетов нужен файл .zip", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            File destination = new File(getFolder(pendingKind), safeName(name));
            try (InputStream in = new BufferedInputStream(getContentResolver().openInputStream(uri));
                 FileOutputStream out = new FileOutputStream(destination)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            Toast.makeText(this, "Добавлено: " + name, Toast.LENGTH_LONG).show();
            showFiles(pendingKind);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось импортировать файл", Toast.LENGTH_LONG).show();
        }
    }

    private String getDisplayName(Uri uri) {
        String name = "imported_file";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) {}
        return name;
    }

    private String safeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9._ -]", "_");
    }

    private void loadVersions() {
        status.setText("Загружаем официальный каталог Mojang…");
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
                runOnUiThread(() -> status.setText("Не удалось загрузить список версий. Проверь интернет."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void showVersions(JSONArray versions) {
        status.setText("Версий в каталоге Mojang: " + versions.length()
                + " • Профиль: " + prefs.getString("renderer", "Авто")
                + " • Дистанция: " + prefs.getInt("distance", 8));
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
            row.setBackgroundColor(i % 2 == 0 ? Color.rgb(27, 38, 60) : Color.rgb(19, 28, 46));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(5);
            versionList.addView(row, lp);
            row.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Minecraft " + id)
                    .setMessage("Каталог версий загружен. Установка и запуск игры, применение модов и шейдеров появятся после подключения совместимого Java runtime и загрузчика модов.")
                    .setPositiveButton("ОК", null).show());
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