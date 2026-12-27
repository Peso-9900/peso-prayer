package com.peso.prayer;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Theme.init(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(new Art.BgView(this), new FrameLayout.LayoutParams(-1, -1));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = Theme.dp(this, 32);
        col.setPadding(pad, pad, pad, pad);

        Art.LogoView logo = new Art.LogoView(this);
        int logoSize = Theme.dp(this, 210);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(logoSize, logoSize);
        lp.topMargin = Theme.dp(this, 90);
        col.addView(logo, lp);

        TextView title = Theme.text(this, "صلاتي يا بيسو", 44, Theme.GOLD_LIGHT, Theme.display());
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.topMargin = Theme.dp(this, 18);
        col.addView(title, tp);

        TextView sub = Theme.text(this, "مواقيت الصلاة والأذكار  •  برهمتوش", 15, Theme.MUTED, Theme.body());
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
        sp.topMargin = Theme.dp(this, 6);
        col.addView(sub, sp);

        // ornamental divider
        View line = new View(this);
        line.setBackground(Theme.goldPill(this));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Theme.dp(this, 90), Theme.dp(this, 3));
        dlp.topMargin = Theme.dp(this, 26);
        col.addView(line, dlp);

        TextView ayah = Theme.text(this, "﴿ إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا ﴾",
                19, Theme.CREAM, Theme.displayReg());
        ayah.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
        ap.topMargin = Theme.dp(this, 22);
        col.addView(ayah, ap);

        TextView from = Theme.text(this, "من سوزي… عشان تفضل دايمًا قريب من ربنا يا بيسو",
                14, Theme.GOLD, Theme.body());
        from.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-2, -2);
        fp.topMargin = Theme.dp(this, 40);
        col.addView(from, fp);

        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);

        // entrance animation: logo scales/fades, texts rise in sequence
        logo.setAlpha(0f); logo.setScaleX(0.82f); logo.setScaleY(0.82f);
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(900)
                .setInterpolator(new DecelerateInterpolator()).start();
        View[] seq = {title, sub, line, ayah, from};
        for (int i = 0; i < seq.length; i++) {
            seq[i].setAlpha(0f);
            seq[i].setTranslationY(Theme.dp(this, 26));
            seq[i].animate().alpha(1f).translationY(0).setDuration(650)
                    .setStartDelay(350 + i * 160L)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        // gentle breathing glow on logo
        logo.animate().setStartDelay(950).scaleX(1.03f).scaleY(1.03f).setDuration(1100)
                .withEndAction(() -> logo.animate().scaleX(1f).scaleY(1f).setDuration(1100).start()).start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            root.animate().alpha(0f).setDuration(380).withEndAction(() -> {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }).start();
        }, 2600);
    }
}
