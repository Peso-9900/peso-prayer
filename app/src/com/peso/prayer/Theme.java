package com.peso.prayer;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class Theme {
    public static final int BG_TOP = Color.parseColor("#050E1F");
    public static final int BG_MID = Color.parseColor("#0A2340");
    public static final int BG_BOT = Color.parseColor("#05302A");
    public static final int GOLD = Color.parseColor("#D9B45B");
    public static final int GOLD_LIGHT = Color.parseColor("#F4DE9C");
    public static final int GOLD_DEEP = Color.parseColor("#A87F2A");
    public static final int EMERALD = Color.parseColor("#1FA37A");
    public static final int CREAM = Color.parseColor("#F7F0DC");
    public static final int MUTED = Color.parseColor("#A7B8C9");
    public static final int CARD = Color.argb(26, 255, 255, 255);
    public static final int CARD_STROKE = Color.argb(70, 217, 180, 91);

    private static Typeface cairo, cairoBold, amiri, amiriBold, tajawal, tajawalBold;

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    private static Typeface load(Context c, String asset) {
        try {
            File f = new File(c.getCacheDir(), asset.replace('/', '_'));
            if (!f.exists() || f.length() == 0) {
                InputStream in = c.getAssets().open(asset);
                FileOutputStream out = new FileOutputStream(f);
                byte[] buf = new byte[16384]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.close(); in.close();
            }
            return Typeface.createFromFile(f);
        } catch (Exception e) { return Typeface.DEFAULT; }
    }

    public static void init(Context c) {
        if (cairo != null) return;
        cairo = load(c, "fonts/Tajawal-Regular.ttf");
        cairoBold = load(c, "fonts/Tajawal-Bold.ttf");
        amiri = load(c, "fonts/Amiri-Regular.ttf");
        amiriBold = load(c, "fonts/Amiri-Bold.ttf");
        tajawal = cairo; tajawalBold = cairoBold;
    }
    public static Typeface body() { return cairo != null ? cairo : Typeface.DEFAULT; }
    public static Typeface bodyBold() { return cairoBold != null ? cairoBold : Typeface.DEFAULT_BOLD; }
    public static Typeface display() { return amiriBold != null ? amiriBold : Typeface.DEFAULT_BOLD; }
    public static Typeface displayReg() { return amiri != null ? amiri : Typeface.DEFAULT; }

    public static TextView text(Context c, String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setTypeface(tf);
        t.setLineSpacing(0, 1.25f);
        return t;
    }

    public static GradientDrawable cardBg(Context c, float radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(38, 255, 255, 255), Color.argb(14, 255, 255, 255)});
        g.setCornerRadius(dp(c, radiusDp));
        g.setStroke(Math.max(1, dp(c, 1)), CARD_STROKE);
        return g;
    }

    public static GradientDrawable goldPill(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{GOLD_DEEP, GOLD, GOLD_LIGHT});
        g.setCornerRadius(dp(c, 999));
        return g;
    }

    public static GradientDrawable chipBg(Context c, boolean active) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 999));
        if (active) {
            g.setColors(new int[]{GOLD_DEEP, GOLD});
            g.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        } else {
            g.setColor(Color.argb(22, 255, 255, 255));
            g.setStroke(Math.max(1, dp(c, 1)), CARD_STROKE);
        }
        return g;
    }

    public static void pressScale(final View v) {
        v.setOnTouchListener((view, ev) -> {
            switch (ev.getAction()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start(); break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(140).start(); break;
            }
            return false;
        });
    }
}
