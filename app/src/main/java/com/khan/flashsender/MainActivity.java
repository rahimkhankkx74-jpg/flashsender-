package com.khan.flashsender;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    LinearLayout content;
    TextView[] tabs = new TextView[5];
    String[] names = {"Apps", "Photos", "Videos", "Music", "Files"};

    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0F14"));

        TextView title = new TextView(this);
        title.setText("⚡ Flash Sender");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setPadding(40, 50, 40, 10);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Bina internet, tez file bhejo");
        sub.setTextColor(Color.GRAY);
        sub.setPadding(40, 0, 40, 30);
        root.addView(sub);

        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(20, 10, 20, 10);

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setGravity(Gravity.CENTER);
            t.setPadding(30, 25, 30, 25);
            t.setTextSize(15);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            p.setMargins(6, 0, 6, 0);
            t.setLayoutParams(p);
            t.setOnClickListener(v -> showTab(idx));
            tabs[i] = t;
            tabBar.addView(t);
        }
        root.addView(tabBar);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        Button send = new Button(this);
        send.setText("📤  SEND");
        send.setTextSize(18);
        send.setTextColor(Color.WHITE);
        send.setBackgroundColor(Color.parseColor("#00C853"));
        send.setOnClickListener(v ->
            Toast.makeText(this, "Pehle file chuno, bhejna agle hisse me ayega", Toast.LENGTH_LONG).show());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMargins(40, 20, 40, 50);
        root.addView(send, sp);

        setContentView(root);
        showTab(0);
    }

    void showTab(int idx) {
        for (int i = 0; i < 5; i++) {
            tabs[i].setBackgroundColor(Color.parseColor(i == idx ? "#00C853" : "#1A222C"));
            tabs[i].setTextColor(i == idx ? Color.WHITE : Color.GRAY);
        }
        content.removeAllViews();
        if (idx == 0) showApps();
        else showMedia(idx);
    }

    void showApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo a : pm.getInstalledApplications(0)) {
            if (pm.getLaunchIntentForPackage(a.packageName) != null) apps.add(a);
        }

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        grid.setPadding(20, 20, 20, 20);
        grid.setAdapter(new BaseAdapter() {
            public int getCount() { return apps.size(); }
            public Object getItem(int i) { return apps.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View v, ViewGroup parent) {
                LinearLayout box = new LinearLayout(MainActivity.this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER);
                box.setPadding(10, 25, 10, 25);
                ImageView icon = new ImageView(MainActivity.this);
                icon.setImageDrawable(apps.get(i).loadIcon(pm));
                box.addView(icon, new LinearLayout.LayoutParams(130, 130));
                TextView label = new TextView(MainActivity.this);
                label.setText(apps.get(i).loadLabel(pm));
                label.setTextColor(Color.WHITE);
                label.setTextSize(12);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(1);
                box.addView(label);
                return box;
            }
        });
        content.addView(grid);
    }

    void showMedia(int idx) {
        List<String> items = new ArrayList<>();
        android.net.Uri uri;
        if (idx == 1) uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        else if (idx == 2) uri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        else if (idx == 3) uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        else uri = MediaStore.Files.getContentUri("external");

        try {
            Cursor c = getContentResolver().query(uri,
                new String[]{MediaStore.MediaColumns.DISPLAY_NAME},
                null, null, MediaStore.MediaColumns.DATE_ADDED + " DESC");
            if (c != null) {
                while (c.moveToNext() && items.size() < 200) items.add(c.getString(0));
                c.close();
            }
        } catch (Exception e) { }

        if (items.isEmpty()) items.add("Yahan kuch nahi mila. Ijazat deni par sakti hai.");

        ListView list = new ListView(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, items) {
            public View getView(int i, View v, ViewGroup p) {
                TextView t = (TextView) super.getView(i, v, p);
                t.setTextColor(Color.WHITE);
                t.setPadding(40, 35, 40, 35);
                return t;
            }
        };
        list.setAdapter(ad);
        content.addView(list);
    }
}
