package com.ahmed.invitationcards;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {

    static final int INK = Color.parseColor("#172033");
    static final int MUTED = Color.parseColor("#6B7280");
    static final int GOLD = Color.parseColor("#B9975B");
    static final int BG = Color.parseColor("#FBF6EF");
    static final int CARD_BG = Color.WHITE;
    static final int LINE = Color.parseColor("#EBDDD2");

    static final String[] LABELS = {
        "Top line", "Card title", "Names / Host", "Message",
        "Date", "Time", "Venue", "RSVP / Contact"
    };

    String category = "All";
    int current = -1;
    String[] data = new String[8];
    CardView preview;
    EditText[] fields = new EditText[8];

    int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        showHome();
    }

    @Override public void onBackPressed() {
        if (current >= 0) {
            saveCurrent();
            current = -1;
            showHome();
        } else {
            super.onBackPressed();
        }
    }

    // ---------- Home ----------
    void showHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.HORIZONTAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        logo.setContentDescription("Invitations Cards logo");
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(64), dp(64));
        logo.setLayoutParams(logoLp);
        brand.addView(logo);

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(14), 0, 0, 0);

        TextView eyebrow = text("30 READY DESIGNS", 12, GOLD, true);
        eyebrow.setLetterSpacing(0.12f);
        brandText.addView(eyebrow);

        TextView title = text("Invitations Cards", 28, INK, true);
        title.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        title.setPadding(0, dp(3), 0, 0);
        brandText.addView(title);

        brand.addView(brandText);
        root.addView(brand);

        TextView sub = text("Floral, arch, black gold, hearts and balloons. Pick a design, change the names, date and venue, then send it.", 15, MUTED, false);
        sub.setPadding(0, dp(6), 0, dp(18));
        sub.setLineSpacing(dp(3), 1f);
        root.addView(sub);

        // Category chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        for (final String cat : Templates.CATEGORIES) {
            TextView chip = text(cat, 14, cat.equals(category) ? Color.WHITE : INK, true);
            chip.setPadding(dp(16), dp(9), dp(16), dp(9));
            chip.setBackground(rounded(cat.equals(category) ? INK : CARD_BG, 999,
                    cat.equals(category) ? INK : LINE));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(8), 0);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    category = cat;
                    showHome();
                }
            });
            chips.addView(chip);
        }
        hsv.addView(chips);
        root.addView(hsv);

        int count = 0;
        for (Templates.T t : Templates.ALL) {
            if (category.equals("All") || t.category.equals(category)) count++;
        }
        TextView countText = text(count + (count == 1 ? " design" : " designs"), 13, MUTED, false);
        countText.setPadding(0, dp(16), 0, dp(10));
        root.addView(countText);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int colW = (screenW - dp(40) - dp(14)) / 2;

        for (int i = 0; i < Templates.ALL.length; i++) {
            final int idx = i;
            Templates.T t = Templates.ALL[i];
            if (!category.equals("All") && !t.category.equals(category)) continue;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(8), dp(8), dp(8), dp(10));
            item.setBackground(rounded(CARD_BG, 18, LINE));
            item.setElevation(dp(2));

            CardView mini = new CardView(this, t, defaults(t));
            mini.setLayoutParams(new LinearLayout.LayoutParams(colW - dp(16),
                    (int) ((colW - dp(16)) * 1.25f)));
            item.addView(mini);

            TextView name = text(t.name, 14, INK, true);
            name.setPadding(0, dp(10), 0, 0);
            name.setMaxLines(1);
            item.addView(name);

            TextView cat = text(t.category, 12, MUTED, false);
            item.addView(cat);

            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = colW;
            glp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            glp.setMargins(0, 0, dp(14), dp(14));
            item.setLayoutParams(glp);
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openEditor(idx); }
            });
            grid.addView(item);
        }
        root.addView(grid);

        TextView foot = text("Made on your phone. No internet needed.", 12, MUTED, false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(6), 0, 0);
        root.addView(foot);

        setContentView(scroll);
    }

    // ---------- Editor ----------
    void openEditor(int idx) {
        current = idx;
        Templates.T t = Templates.ALL[idx];
        data = loadData(idx, t);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(28));
        scroll.addView(root);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = text("<  Designs", 15, INK, true);
        back.setPadding(dp(14), dp(9), dp(14), dp(9));
        back.setBackground(rounded(CARD_BG, 999, LINE));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onBackPressed(); }
        });
        top.addView(back);

        TextView head = text(t.name, 18, INK, true);
        head.setPadding(dp(14), 0, 0, 0);
        top.addView(head);
        root.addView(top);

        TextView hint = text("Change any text below. The card updates live.", 13, MUTED, false);
        hint.setPadding(0, dp(12), 0, dp(14));
        root.addView(hint);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(rounded(CARD_BG, 20, LINE));
        frame.setPadding(dp(10), dp(10), dp(10), dp(10));
        frame.setElevation(dp(3));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int previewW = screenW - dp(40) - dp(20);
        preview = new CardView(this, t, data);
        preview.setLayoutParams(new FrameLayout.LayoutParams(previewW, (int) (previewW * 1.25f)));
        frame.addView(preview);
        root.addView(frame);

        for (int i = 0; i < 8; i++) {
            final int fi = i;
            TextView label = text(LABELS[i], 13, INK, true);
            label.setPadding(0, dp(18), 0, dp(7));
            root.addView(label);

            EditText et = new EditText(this);
            et.setText(data[i]);
            et.setTextSize(16);
            et.setTextColor(INK);
            et.setHintTextColor(MUTED);
            et.setSingleLine(i != 3);
            if (i == 3) {
                et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
                et.setMinLines(2);
            }
            et.setPadding(dp(14), dp(12), dp(14), dp(12));
            et.setBackground(rounded(CARD_BG, 14, LINE));
            et.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                @Override public void afterTextChanged(Editable s) {
                    data[fi] = s.toString();
                    if (preview != null) preview.setData(data);
                    saveCurrent();
                }
            });
            fields[i] = et;
            root.addView(et);
        }

        Button share = primaryButton("Share Card");
        share.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { shareCard(); }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        blp.setMargins(0, dp(26), 0, 0);
        share.setLayoutParams(blp);
        root.addView(share);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        rlp.setMargins(0, dp(12), 0, 0);
        row.setLayoutParams(rlp);

        Button save = secondaryButton("Save to Gallery");
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveToGallery(); }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        slp.setMargins(0, 0, dp(6), 0);
        save.setLayoutParams(slp);
        row.addView(save);

        Button copy = secondaryButton("Copy Text");
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyText(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        clp.setMargins(dp(6), 0, 0, 0);
        copy.setLayoutParams(clp);
        row.addView(copy);
        root.addView(row);

        Button reset = secondaryButton("Reset This Design");
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                data = defaults(Templates.ALL[current]);
                saveCurrent();
                openEditor(current);
                Toast.makeText(MainActivity.this, "Design reset", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        resetLp.setMargins(0, dp(12), 0, 0);
        reset.setLayoutParams(resetLp);
        root.addView(reset);

        setContentView(scroll);
        scroll.post(new Runnable() {
            @Override public void run() { }
        });
    }

    // ---------- Actions ----------
    Bitmap renderBitmap() {
        int w = 1080, h = 1350;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        CardView.drawCard(canvas, w, h, Templates.ALL[current], data);
        return bmp;
    }

    String cardText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (data[i] != null && data[i].trim().length() > 0) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(data[i].trim());
            }
        }
        return sb.toString();
    }

    void shareCard() {
        try {
            File dir = new File(getCacheDir(), "shared");
            if (!dir.exists()) dir.mkdirs();
            String fileName = "invitation-" + (current + 1) + ".png";
            File file = new File(dir, fileName);
            OutputStream out = new FileOutputStream(file);
            renderBitmap().compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();

            Uri uri = Uri.parse("content://com.ahmed.invitationcards.files/" + fileName);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.putExtra(Intent.EXTRA_TEXT, cardText());
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Send invitation card"));
        } catch (Exception e) {
            Toast.makeText(this, "Could not share. Try Save to Gallery.", Toast.LENGTH_LONG).show();
        }
    }

    void saveToGallery() {
        try {
            Bitmap bmp = renderBitmap();
            String name = "Invitation-" + System.currentTimeMillis() + ".png";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Invitation Cards");
                Uri uri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new Exception("no uri");
                OutputStream out = getContentResolver().openOutputStream(uri);
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.close();
            } else {
                File dir = new File(getExternalFilesDir(null), "Invitation Cards");
                if (!dir.exists()) dir.mkdirs();
                OutputStream out = new FileOutputStream(new File(dir, name));
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
                out.close();
            }
            Toast.makeText(this, "Saved to Gallery, Pictures / Invitation Cards",
                    Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save the card.", Toast.LENGTH_LONG).show();
        }
    }

    void copyText() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Invitation", cardText()));
        Toast.makeText(this, "Invitation text copied", Toast.LENGTH_SHORT).show();
    }

    // ---------- Data ----------
    String[] defaults(Templates.T t) {
        return new String[]{t.eyebrow, t.title, t.names, t.message,
                t.date, t.time, t.venue, t.rsvp};
    }

    String[] loadData(int idx, Templates.T t) {
        SharedPreferences prefs = getSharedPreferences("cards", MODE_PRIVATE);
        String[] d = defaults(t);
        for (int i = 0; i < 8; i++) {
            String v = prefs.getString(idx + "_" + i, null);
            if (v != null) d[i] = v;
        }
        return d;
    }

    void saveCurrent() {
        if (current < 0) return;
        SharedPreferences.Editor e = getSharedPreferences("cards", MODE_PRIVATE).edit();
        for (int i = 0; i < 8; i++) e.putString(current + "_" + i, data[i]);
        e.apply();
    }

    // ---------- Small UI helpers ----------
    TextView text(String s, float size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create(Typeface.SANS_SERIF,
                bold ? Typeface.BOLD : Typeface.NORMAL));
        return tv;
    }

    GradientDrawable rounded(int fill, float radiusDp, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }

    Button primaryButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        b.setAllCaps(false);
        b.setBackground(rounded(INK, 16, INK));
        return b;
    }

    Button secondaryButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(15);
        b.setTextColor(INK);
        b.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        b.setAllCaps(false);
        b.setBackground(rounded(CARD_BG, 16, LINE));
        return b;
    }
}
