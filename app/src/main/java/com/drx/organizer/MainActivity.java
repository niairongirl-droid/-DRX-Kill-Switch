package com.drx.organizer;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int PICK_PHOTOS = 100;
    private static final int DELETE_PHOTOS = 101;
    private final ArrayList<Uri> selectedUris = new ArrayList<>();
    private LinearLayout selectedList;
    private TextView status;
    private TextView count;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private GradientDrawable panel(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private Button actionButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(Color.WHITE);
        b.setBackground(panel(0xFF7136B8, 0xFFB66CFF));
        return b;
    }

    private void buildScreen() {
        getWindow().setStatusBarColor(0xFF100B19);
        getWindow().setNavigationBarColor(0xFF100B19);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(26), dp(20), dp(28));
        root.setBackgroundColor(0xFF100B19);
        scroll.addView(root);

        TextView brand = text("DRX", 34, 0xFFCB9AFF, true);
        root.addView(brand);
        TextView heading = text("STORAGE ORGANIZER", 19, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(3);
        root.addView(heading, hp);
        TextView intro = text("Review your photos and manage storage with Android's built-in controls.", 14, 0xFFC8BFD2, false);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
        ip.topMargin = dp(8);
        ip.bottomMargin = dp(20);
        root.addView(intro, ip);

        LinearLayout photoCard = new LinearLayout(this);
        photoCard.setOrientation(LinearLayout.VERTICAL);
        photoCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        photoCard.setBackground(panel(0xFF1C1428, 0xFF573779));
        root.addView(photoCard, new LinearLayout.LayoutParams(-1, -2));

        photoCard.addView(text("PHOTO REVIEW", 13, 0xFFCB9AFF, true));
        count = text("No photos selected", 17, Color.WHITE, true);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(10);
        photoCard.addView(count, cp);

        Button choose = actionButton("Choose photos");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.topMargin = dp(12);
        photoCard.addView(choose, bp);
        choose.setOnClickListener(v -> choosePhotos());

        selectedList = new LinearLayout(this);
        selectedList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        photoCard.addView(selectedList, lp);

        Button delete = actionButton("Review deletion with Android");
        LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, -2);
        dpParams.topMargin = dp(12);
        photoCard.addView(delete, dpParams);
        delete.setOnClickListener(v -> requestDelete());

        status = text("Nothing will be deleted unless you approve Android's confirmation dialog.", 13, 0xFFC8BFD2, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(12);
        photoCard.addView(status, sp);

        LinearLayout appCard = new LinearLayout(this);
        appCard.setOrientation(LinearLayout.VERTICAL);
        appCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        appCard.setBackground(panel(0xFF1C1428, 0xFF573779));
        LinearLayout.LayoutParams acp = new LinearLayout.LayoutParams(-1, -2);
        acp.topMargin = dp(16);
        root.addView(appCard, acp);
        appCard.addView(text("APP MANAGEMENT", 13, 0xFFCB9AFF, true));
        TextView appInfo = text("Open Android settings to review installed apps and their storage usage. Changes are handled by Android.", 14, 0xFFC8BFD2, false);
        LinearLayout.LayoutParams aip = new LinearLayout.LayoutParams(-1, -2);
        aip.topMargin = dp(8);
        appCard.addView(appInfo, aip);
        Button settings = actionButton("Open app settings");
        LinearLayout.LayoutParams asp = new LinearLayout.LayoutParams(-1, -2);
        asp.topMargin = dp(12);
        appCard.addView(settings, asp);
        settings.setOnClickListener(v -> {
            Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_SETTINGS);
            startActivity(i);
        });

        TextView privacy = text("PRIVACY  •  No passwords collected  •  No background actions  •  No hidden app controls", 12, 0xFF9E91AD, false);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.topMargin = dp(20);
        root.addView(privacy, pp);

        setContentView(scroll);
    }

    private void choosePhotos() {
        Intent intent;
        if (Build.VERSION.SDK_INT >= 33) {
            intent = new Intent(MediaStore.ACTION_PICK_IMAGES);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        } else {
            intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
        }
        startActivityForResult(intent, PICK_PHOTOS);
    }

    private String displayName(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) {
                int index = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) return c.getString(index);
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return "Selected photo";
    }

    private void refreshSelection() {
        count.setText(selectedUris.size() + (selectedUris.size() == 1 ? " photo selected" : " photos selected"));
        selectedList.removeAllViews();
        for (Uri uri : selectedUris) {
            TextView item = text("•  " + displayName(uri), 13, 0xFFE9DDF7, false);
            item.setPadding(0, dp(4), 0, dp(4));
            selectedList.addView(item);
        }
        status.setText(selectedUris.isEmpty()
            ? "Choose photos to review them here."
            : "Review the selected items above. Deletion requires a separate Android approval.");
    }

    private void requestDelete() {
        if (selectedUris.isEmpty()) {
            status.setText("Choose at least one photo first.");
            return;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            status.setText("System-approved batch deletion requires Android 11 or newer. No files were changed.");
            return;
        }
        try {
            IntentSender sender = MediaStore.createDeleteRequest(getContentResolver(), new ArrayList<>(selectedUris)).getIntentSender();
            startIntentSenderForResult(sender, DELETE_PHOTOS, null, 0, 0, 0);
        } catch (Exception e) {
            status.setText("Android could not prepare this deletion request. No files were changed.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_PHOTOS && resultCode == RESULT_OK && data != null) {
            selectedUris.clear();
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    if (!selectedUris.contains(uri)) selectedUris.add(uri);
                }
            } else if (data.getData() != null) {
                selectedUris.add(data.getData());
            }
            refreshSelection();
        } else if (requestCode == DELETE_PHOTOS) {
            if (resultCode == RESULT_OK) {
                selectedUris.clear();
                refreshSelection();
                status.setText("Android confirmed the deletion request.");
            } else {
                status.setText("Deletion was cancelled. Your selected files were not changed by this app.");
            }
        }
    }
}
