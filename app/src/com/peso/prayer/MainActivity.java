package com.peso.prayer;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private FrameLayout pageHost;
    private LinearLayout navBar;
    private int currentPage = 0;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private TextView nextName, nextTime, countdownText, hijriText, gregText;
    private Art.RingView ring;
    private LinearLayout timesList;
    private SharedPreferences prefs;

    private static final String[] NAV_LABELS = {"الرئيسية", "الأذكار", "السبحة", "الإعدادات"};
    private static final int[] NAV_ICONS = {R.drawable.ic_home, R.drawable.ic_book,
            R.drawable.ic_tasbih, R.drawable.ic_gear};
    private static final int[] PRAYER_ICONS = {R.drawable.ic_moon, R.drawable.ic_sun,
            R.drawable.ic_sun, R.drawable.ic_sun, R.drawable.ic_moon, R.drawable.ic_moon};

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Theme.init(this);
        prefs = Scheduler.prefs(this);
        PlayService.ensureChannel(this);
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Scheduler.scheduleAll(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(new Art.BgView(this), new FrameLayout.LayoutParams(-1, -1));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        pageHost = new FrameLayout(this);
        col.addView(pageHost, new LinearLayout.LayoutParams(-1, 0, 1f));
        navBar = buildNav();
        col.addView(navBar, new LinearLayout.LayoutParams(-1, Theme.dp(this, 76)));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        showPage(0);
        ticker.post(tickRunnable);
    }

    @Override protected void onDestroy() { ticker.removeCallbacks(tickRunnable); super.onDestroy(); }
    @Override protected void onResume() { super.onResume(); Scheduler.scheduleAll(this); refreshHome(); }

    private final Runnable tickRunnable = new Runnable() {
        @Override public void run() {
            if (currentPage == 0) refreshHome();
            ticker.postDelayed(this, 1000);
        }
    };

    private LinearLayout buildNav() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(215, 8, 26, 48), Color.argb(240, 5, 16, 32)});
        float r = Theme.dp(this, 26);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        bg.setStroke(Math.max(1, Theme.dp(this, 1)), Theme.CARD_STROKE);
        bar.setBackground(bg);
        int p = Theme.dp(this, 10);
        bar.setPadding(p, p, p, p);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageResource(NAV_ICONS[i]);
            item.addView(icon, new LinearLayout.LayoutParams(Theme.dp(this, 25), Theme.dp(this, 25)));
            TextView label = Theme.text(this, NAV_LABELS[i], 12.5f, Theme.MUTED, Theme.bodyBold());
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
            llp.topMargin = Theme.dp(this, 3);
            item.addView(label, llp);
            item.setTag(new View[]{icon, label});
            Theme.pressScale(item);
            item.setOnClickListener(v -> showPage(idx));
            bar.addView(item, new LinearLayout.LayoutParams(0, -1, 1f));
        }
        return bar;
    }

    private void styleNav() {
        for (int i = 0; i < navBar.getChildCount(); i++) {
            LinearLayout item = (LinearLayout) navBar.getChildAt(i);
            View[] parts = (View[]) item.getTag();
            boolean active = i == currentPage;
            ((ImageView) parts[0]).setColorFilter(active ? Theme.GOLD : Theme.MUTED);
            ((TextView) parts[1]).setTextColor(active ? Theme.GOLD_LIGHT : Theme.MUTED);
            if (active) {
                GradientDrawable pill = new GradientDrawable();
                pill.setCornerRadius(Theme.dp(this, 20));
                pill.setColor(Color.argb(34, 217, 180, 91));
                pill.setStroke(Math.max(1, Theme.dp(this, 1)), Color.argb(90, 217, 180, 91));
                item.setBackground(pill);
            } else item.setBackground(null);
        }
    }

    private void showPage(int idx) {
        currentPage = idx;
        styleNav();
        View page;
        switch (idx) {
            case 1: page = buildAzkar(); break;
            case 2: page = buildTasbih(); break;
            case 3: page = buildSettings(); break;
            default: page = buildHome(); break;
        }
        page.setAlpha(0f);
        page.setTranslationY(Theme.dp(this, 18));
        pageHost.removeAllViews();
        pageHost.addView(page, new FrameLayout.LayoutParams(-1, -1));
        page.animate().alpha(1f).translationY(0).setDuration(420)
                .setInterpolator(new DecelerateInterpolator()).start();
        if (idx == 0) refreshHome();
    }

    private ScrollView scrollPage(LinearLayout content) {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setVerticalScrollBarEnabled(false);
        int pad = Theme.dp(this, 20);
        content.setPadding(pad, Theme.dp(this, 18), pad, Theme.dp(this, 26));
        sv.addView(content, new ScrollView.LayoutParams(-1, -2));
        return sv;
    }

    private LinearLayout vcol() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void addSpaced(LinearLayout parent, View v, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Theme.dp(this, topDp);
        parent.addView(v, lp);
    }

    private View titleBlock(String title, String sub) {
        LinearLayout wrap = vcol();
        wrap.addView(Theme.text(this, title, 32, Theme.GOLD_LIGHT, Theme.display()));
        TextView s = Theme.text(this, sub, 14.5f, Theme.MUTED, Theme.body());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = Theme.dp(this, 2);
        wrap.addView(s, lp);
        return wrap;
    }

    // ---------- HOME ----------
    private View buildHome() {
        LinearLayout col = vcol();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout greet = vcol();
        greet.addView(Theme.text(this, "السلام عليكم يا بيسو", 25, Theme.CREAM, Theme.display()));
        hijriText = Theme.text(this, "", 14.5f, Theme.GOLD, Theme.bodyBold());
        greet.addView(hijriText);
        gregText = Theme.text(this, "", 13.5f, Theme.MUTED, Theme.body());
        greet.addView(gregText);
        head.addView(greet, new LinearLayout.LayoutParams(0, -2, 1f));
        Art.LogoView logo = new Art.LogoView(this);
        head.addView(logo, new LinearLayout.LayoutParams(Theme.dp(this, 72), Theme.dp(this, 72)));
        col.addView(head);

        LinearLayout card = vcol();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(Theme.cardBg(this, 30));
        int cp = Theme.dp(this, 22);
        card.setPadding(cp, cp, cp, cp);
        TextView lbl = Theme.text(this, "الصلاة القادمة", 15, Theme.MUTED, Theme.bodyBold());
        lbl.setGravity(Gravity.CENTER);
        card.addView(lbl);

        FrameLayout ringWrap = new FrameLayout(this);
        ring = new Art.RingView(this);
        int ringSize = Theme.dp(this, 218);
        ringWrap.addView(ring, new FrameLayout.LayoutParams(ringSize, ringSize, Gravity.CENTER));
        LinearLayout center = vcol();
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        nextName = Theme.text(this, "—", 40, Theme.GOLD_LIGHT, Theme.display());
        nextName.setGravity(Gravity.CENTER);
        center.addView(nextName);
        nextTime = Theme.text(this, "", 17, Theme.CREAM, Theme.bodyBold());
        nextTime.setGravity(Gravity.CENTER);
        center.addView(nextTime);
        countdownText = Theme.text(this, "", 15, Theme.EMERALD, Theme.bodyBold());
        countdownText.setGravity(Gravity.CENTER);
        center.addView(countdownText);
        ringWrap.addView(center, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, ringSize);
        rlp.topMargin = Theme.dp(this, 12);
        card.addView(ringWrap, rlp);
        addSpaced(col, card, 18);

        TextView loc = Theme.text(this, "برهمتوش، مركز السنبلاوين — الهيئة المصرية العامة للمساحة",
                13, Theme.MUTED, Theme.body());
        loc.setGravity(Gravity.CENTER);
        addSpaced(col, loc, 12);

        timesList = vcol();
        addSpaced(col, timesList, 14);

        TextView dua = Theme.text(this, "«اللهم أعِنّي على ذكرك وشكرك وحسن عبادتك»",
                17, Theme.GOLD_LIGHT, Theme.displayReg());
        dua.setGravity(Gravity.CENTER);
        addSpaced(col, dua, 22);
        return scrollPage(col);
    }

    private void refreshHome() {
        if (nextName == null || currentPage != 0) return;
        Calendar now = Calendar.getInstance();
        Calendar[] today = PrayerCalc.timesFor(now);
        int nextIdx = -1;
        for (int i = 0; i < 6; i++) {
            if (i == 1) continue;
            if (today[i].after(now)) { nextIdx = i; break; }
        }
        Calendar nextCal; String name; long prevMillis;
        if (nextIdx >= 0) {
            nextCal = today[nextIdx];
            name = PrayerCalc.NAMES[nextIdx];
            int prev = nextIdx - 1;
            while (prev == 1) prev--;
            if (prev >= 0) prevMillis = today[prev].getTimeInMillis();
            else {
                Calendar y = (Calendar) now.clone(); y.add(Calendar.DAY_OF_YEAR, -1);
                prevMillis = PrayerCalc.timesFor(y)[5].getTimeInMillis();
            }
        } else {
            Calendar tmr = (Calendar) now.clone(); tmr.add(Calendar.DAY_OF_YEAR, 1);
            nextCal = PrayerCalc.timesFor(tmr)[0];
            name = PrayerCalc.NAMES[0] + " (بكرة)";
            prevMillis = today[5].getTimeInMillis();
        }
        long remain = nextCal.getTimeInMillis() - now.getTimeInMillis();
        long total = nextCal.getTimeInMillis() - prevMillis;
        nextName.setText(name);
        nextTime.setText(PrayerCalc.fmt(nextCal));
        long sec = remain / 1000;
        long hh = sec / 3600, mm = (sec % 3600) / 60, ss = sec % 60;
        countdownText.setText(hh > 0
                ? String.format(Locale.US, "باقي %d ساعة و%02d دقيقة", hh, mm)
                : String.format(Locale.US, "باقي %d دقيقة و%02d ثانية", mm, ss));
        if (ring != null && total > 0) ring.setFraction(1f - (float) remain / (float) total);

        String[] months = {"يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
        String[] days = {"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس","الجمعة","السبت"};
        gregText.setText(days[now.get(Calendar.DAY_OF_WEEK) - 1] + "، " +
                now.get(Calendar.DAY_OF_MONTH) + " " + months[now.get(Calendar.MONTH)] +
                " " + now.get(Calendar.YEAR));
        try {
            android.icu.util.IslamicCalendar ic = new android.icu.util.IslamicCalendar();
            String[] hm = {"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة",
                    "رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
            hijriText.setText(ic.get(Calendar.DAY_OF_MONTH) + " " +
                    hm[ic.get(Calendar.MONTH)] + " " + ic.get(Calendar.YEAR) + " هـ");
        } catch (Exception e) { hijriText.setText(""); }

        String tag = now.get(Calendar.DAY_OF_YEAR) + ":" + nextIdx + ":" + now.get(Calendar.HOUR_OF_DAY);
        if (tag.equals(timesList.getTag())) return;
        timesList.setTag(tag);
        timesList.removeAllViews();
        for (int i = 0; i < 6; i++) {
            boolean isNext = i == nextIdx;
            boolean passed = today[i].before(now) && !isNext;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            if (isNext) {
                GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{Color.argb(70, 217, 180, 91), Color.argb(28, 31, 163, 122)});
                g.setCornerRadius(Theme.dp(this, 20));
                g.setStroke(Math.max(1, Theme.dp(this, 1)), Theme.GOLD);
                row.setBackground(g);
            } else row.setBackground(Theme.cardBg(this, 20));
            int rp = Theme.dp(this, 15);
            row.setPadding(rp, rp, rp, rp);

            FrameLayout iconWrap = new FrameLayout(this);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(isNext ? Color.argb(80, 217, 180, 91) : Color.argb(24, 255, 255, 255));
            circle.setStroke(Math.max(1, Theme.dp(this, 1)), Theme.CARD_STROKE);
            iconWrap.setBackground(circle);
            ImageView icon = new ImageView(this);
            icon.setImageResource(PRAYER_ICONS[i]);
            icon.setColorFilter(isNext ? Theme.GOLD_LIGHT : Theme.MUTED);
            int is = Theme.dp(this, 20);
            iconWrap.addView(icon, new FrameLayout.LayoutParams(is, is, Gravity.CENTER));
            row.addView(iconWrap, new LinearLayout.LayoutParams(Theme.dp(this, 42), Theme.dp(this, 42)));

            TextView nm = Theme.text(this, PrayerCalc.NAMES[i], 18,
                    isNext ? Theme.GOLD_LIGHT : (passed ? Theme.MUTED : Theme.CREAM), Theme.bodyBold());
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, -2, 1f);
            nlp.setMarginStart(Theme.dp(this, 14));
            row.addView(nm, nlp);

            if (isNext) {
                TextView badge = Theme.text(this, "القادمة", 12, Color.parseColor("#1A1206"), Theme.bodyBold());
                badge.setBackground(Theme.goldPill(this));
                badge.setPadding(Theme.dp(this, 10), Theme.dp(this, 3), Theme.dp(this, 10), Theme.dp(this, 3));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
                blp.setMarginEnd(Theme.dp(this, 10));
                row.addView(badge, blp);
            }
            TextView tm = Theme.text(this, PrayerCalc.fmt(today[i]), 17,
                    isNext ? Theme.CREAM : (passed ? Theme.MUTED : Theme.GOLD_LIGHT), Theme.bodyBold());
            row.addView(tm);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
            rowLp.topMargin = Theme.dp(this, 10);
            timesList.addView(row, rowLp);
        }
    }

    // ---------- AZKAR ----------
    private static final String[][][] AZKAR = {
        { // morning
            {"أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", "1"},
            {"اللهم بك أصبحنا وبك أمسينا وبك نحيا وبك نموت وإليك النشور", "1"},
            {"سيد الاستغفار: اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك، وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك عليّ، وأبوء بذنبي فاغفر لي، فإنه لا يغفر الذنوب إلا أنت", "1"},
            {"رضيت بالله ربًا، وبالإسلام دينًا، وبمحمد ﷺ نبيًا", "3"},
            {"بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم", "3"},
            {"سبحان الله وبحمده", "100"},
            {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", "10"},
            {"اللهم صلِّ وسلِّم وبارك على سيدنا محمد", "10"},
            {"أستغفر الله العظيم وأتوب إليه", "100"},
            {"حسبي الله لا إله إلا هو، عليه توكلت وهو رب العرش العظيم", "7"},
        },
        { // evening
            {"أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", "1"},
            {"اللهم بك أمسينا وبك أصبحنا وبك نحيا وبك نموت وإليك المصير", "1"},
            {"أعوذ بكلمات الله التامات من شر ما خلق", "3"},
            {"رضيت بالله ربًا، وبالإسلام دينًا، وبمحمد ﷺ نبيًا", "3"},
            {"بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم", "3"},
            {"سبحان الله وبحمده", "100"},
            {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", "10"},
            {"اللهم صلِّ وسلِّم وبارك على سيدنا محمد", "10"},
            {"أستغفر الله العظيم وأتوب إليه", "100"},
            {"حسبي الله لا إله إلا هو، عليه توكلت وهو رب العرش العظيم", "7"},
        },
        { // after prayer
            {"أستغفر الله (ثلاثًا)، اللهم أنت السلام ومنك السلام، تباركت يا ذا الجلال والإكرام", "1"},
            {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير، اللهم لا مانع لما أعطيت، ولا معطي لما منعت، ولا ينفع ذا الجد منك الجد", "1"},
            {"سبحان الله", "33"},
            {"الحمد لله", "33"},
            {"الله أكبر", "33"},
            {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", "1"},
            {"آية الكرسي: الله لا إله إلا هو الحي القيوم، لا تأخذه سنة ولا نوم، له ما في السماوات وما في الأرض", "1"},
        },
    };
    private int azkarTab = 0;

    private View buildAzkar() {
        LinearLayout col = vcol();
        col.addView(titleBlock("الأذكار", "حصّن نفسك يا بيسو، وقلبك يفضل مطمن طول اليوم"));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] labels = {"الصباح", "المساء", "بعد الصلاة"};
        final TextView[] chips = new TextView[3];
        final LinearLayout listHost = vcol();
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView chip = Theme.text(this, labels[i], 15.5f, Theme.CREAM, Theme.bodyBold());
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(0, Theme.dp(this, 11), 0, Theme.dp(this, 11));
            Theme.pressScale(chip);
            chip.setOnClickListener(v -> {
                azkarTab = idx;
                for (int j = 0; j < 3; j++) {
                    chips[j].setBackground(Theme.chipBg(this, j == idx));
                    chips[j].setTextColor(j == idx ? Color.parseColor("#1A1206") : Theme.CREAM);
                }
                fillAzkar(listHost);
            });
            chips[i] = chip;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) lp.setMarginStart(Theme.dp(this, 10));
            tabs.addView(chip, lp);
        }
        addSpaced(col, tabs, 18);
        // initial tab by time of day
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        azkarTab = (hour >= 4 && hour < 12) ? 0 : 1;
        for (int j = 0; j < 3; j++) {
            chips[j].setBackground(Theme.chipBg(this, j == azkarTab));
            chips[j].setTextColor(j == azkarTab ? Color.parseColor("#1A1206") : Theme.CREAM);
        }
        addSpaced(col, listHost, 6);
        fillAzkar(listHost);
        return scrollPage(col);
    }

    private void fillAzkar(LinearLayout host) {
        host.removeAllViews();
        String[][] items = AZKAR[azkarTab];
        for (int i = 0; i < items.length; i++) {
            final int target = Integer.parseInt(items[i][1]);
            final int[] count = {0};
            LinearLayout card = vcol();
            card.setBackground(Theme.cardBg(this, 24));
            int cp = Theme.dp(this, 18);
            card.setPadding(cp, cp, cp, cp);
            TextView txt = Theme.text(this, items[i][0], 18.5f, Theme.CREAM, Theme.displayReg());
            txt.setLineSpacing(0, 1.45f);
            card.addView(txt);

            LinearLayout foot = new LinearLayout(this);
            foot.setOrientation(LinearLayout.HORIZONTAL);
            foot.setGravity(Gravity.CENTER_VERTICAL);
            TextView hint = Theme.text(this, "اضغط على البطاقة للعدّ", 12.5f, Theme.MUTED, Theme.body());
            foot.addView(hint, new LinearLayout.LayoutParams(0, -2, 1f));

            FrameLayout counterWrap = new FrameLayout(this);
            Art.RingView mini = new Art.RingView(this);
            int cs = Theme.dp(this, 58);
            counterWrap.addView(mini, new FrameLayout.LayoutParams(cs, cs, Gravity.CENTER));
            TextView cnt = Theme.text(this, String.valueOf(target), 17, Theme.GOLD_LIGHT, Theme.bodyBold());
            cnt.setGravity(Gravity.CENTER);
            counterWrap.addView(cnt, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
            foot.addView(counterWrap, new LinearLayout.LayoutParams(cs, cs));
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
            flp.topMargin = Theme.dp(this, 12);
            card.addView(foot, flp);

            Theme.pressScale(card);
            card.setOnClickListener(v -> {
                if (count[0] >= target) return;
                count[0]++;
                int left = target - count[0];
                cnt.setText(left == 0 ? "✓" : String.valueOf(left));
                mini.setFraction((float) count[0] / target);
                if (left == 0) {
                    cnt.setTextColor(Theme.EMERALD);
                    card.animate().alpha(0.55f).setDuration(300).start();
                }
                vibrate(18);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = Theme.dp(this, 14);
            host.addView(card, lp);
            // stagger entrance
            card.setAlpha(0f);
            card.setTranslationY(Theme.dp(this, 16));
            card.animate().alpha(1f).translationY(0).setDuration(380)
                    .setStartDelay(i * 55L).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    private void vibrate(long ms) {
        try {
            android.os.Vibrator vib = (android.os.Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vib != null) vib.vibrate(android.os.VibrationEffect.createOneShot(ms,
                    android.os.VibrationEffect.DEFAULT_AMPLITUDE));
        } catch (Exception ignored) {}
    }

    // ---------- TASBIH ----------
    private static final String[] TASBIH_WORDS = {
            "سبحان الله", "الحمد لله", "الله أكبر",
            "لا إله إلا الله", "أستغفر الله", "اللهم صلِّ على سيدنا محمد"};

    private View buildTasbih() {
        LinearLayout col = vcol();
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.addView(titleBlock("السبحة", "اذكر ربنا يا بيسو، وكل تسبيحة بحسنة"));

        final int[] wordIdx = {prefs.getInt("tasbih_word", 0)};
        final int[] count = {prefs.getInt("tasbih_count", 0)};
        final int[] total = {prefs.getInt("tasbih_total", 0)};

        // word chips (two rows of three)
        final TextView[] chips = new TextView[TASBIH_WORDS.length];
        for (int row = 0; row < 2; row++) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                final int idx = row * 3 + c;
                TextView chip = Theme.text(this, TASBIH_WORDS[idx], 13.5f, Theme.CREAM, Theme.bodyBold());
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(Theme.dp(this, 6), Theme.dp(this, 10), Theme.dp(this, 6), Theme.dp(this, 10));
                Theme.pressScale(chip);
                chips[idx] = chip;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                if (c > 0) lp.setMarginStart(Theme.dp(this, 8));
                r.addView(chip, lp);
            }
            addSpaced(col, r, row == 0 ? 18 : 8);
        }

        // big counter ring
        FrameLayout ringWrap = new FrameLayout(this);
        final Art.RingView bigRing = new Art.RingView(this);
        int size = Theme.dp(this, 270);
        ringWrap.addView(bigRing, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));
        LinearLayout center = vcol();
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        final TextView wordText = Theme.text(this, TASBIH_WORDS[wordIdx[0]], 26, Theme.GOLD_LIGHT, Theme.display());
        wordText.setGravity(Gravity.CENTER);
        center.addView(wordText);
        final TextView countText = Theme.text(this, String.valueOf(count[0]), 64, Theme.CREAM, Theme.bodyBold());
        countText.setGravity(Gravity.CENTER);
        center.addView(countText);
        final TextView cycleText = Theme.text(this, "من 33", 14, Theme.MUTED, Theme.body());
        cycleText.setGravity(Gravity.CENTER);
        center.addView(cycleText);
        ringWrap.addView(center, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, size);
        rlp.topMargin = Theme.dp(this, 26);
        col.addView(ringWrap, rlp);

        final TextView totalText = Theme.text(this, "مجموع تسبيحاتك: " + total[0],
                15, Theme.GOLD, Theme.bodyBold());
        totalText.setGravity(Gravity.CENTER);
        addSpaced(col, totalText, 16);

        Runnable refresh = () -> {
            wordText.setText(TASBIH_WORDS[wordIdx[0]]);
            countText.setText(String.valueOf(count[0]));
            bigRing.setFraction((count[0] % 33) / 33f);
            totalText.setText("مجموع تسبيحاتك: " + total[0]);
            for (int j = 0; j < chips.length; j++) {
                chips[j].setBackground(Theme.chipBg(this, j == wordIdx[0]));
                chips[j].setTextColor(j == wordIdx[0] ? Color.parseColor("#1A1206") : Theme.CREAM);
            }
        };
        for (int i = 0; i < chips.length; i++) {
            final int idx = i;
            chips[i].setOnClickListener(v -> {
                wordIdx[0] = idx; count[0] = 0;
                prefs.edit().putInt("tasbih_word", idx).putInt("tasbih_count", 0).apply();
                refresh.run();
            });
        }
        ringWrap.setOnClickListener(v -> {
            count[0]++; total[0]++;
            if (count[0] % 33 == 0) vibrate(90); else vibrate(16);
            ringWrap.animate().scaleX(0.97f).scaleY(0.97f).setDuration(70)
                    .withEndAction(() -> ringWrap.animate().scaleX(1f).scaleY(1f).setDuration(120).start()).start();
            prefs.edit().putInt("tasbih_count", count[0]).putInt("tasbih_total", total[0]).apply();
            refresh.run();
        });
        Theme.pressScale(ringWrap);

        TextView reset = Theme.text(this, "تصفير العدّاد", 14.5f, Theme.MUTED, Theme.bodyBold());
        reset.setGravity(Gravity.CENTER);
        reset.setBackground(Theme.chipBg(this, false));
        reset.setPadding(Theme.dp(this, 22), Theme.dp(this, 10), Theme.dp(this, 22), Theme.dp(this, 10));
        Theme.pressScale(reset);
        reset.setOnClickListener(v -> {
            count[0] = 0;
            prefs.edit().putInt("tasbih_count", 0).apply();
            refresh.run();
        });
        LinearLayout resetWrap = new LinearLayout(this);
        resetWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        resetWrap.addView(reset);
        addSpaced(col, resetWrap, 18);

        TextView hint = Theme.text(this, "اضغط على الحلقة الكبيرة للتسبيح", 13, Theme.MUTED, Theme.body());
        hint.setGravity(Gravity.CENTER);
        addSpaced(col, hint, 12);

        refresh.run();
        return scrollPage(col);
    }

    // ---------- SETTINGS ----------
    private View buildSettings() {
        LinearLayout col = vcol();
        col.addView(titleBlock("الإعدادات", "ظبّط التطبيق على مزاجك يا بيسو"));

        // muezzin card
        LinearLayout muezzinCard = vcol();
        muezzinCard.setBackground(Theme.cardBg(this, 24));
        int cp = Theme.dp(this, 18);
        muezzinCard.setPadding(cp, cp, cp, cp);
        muezzinCard.addView(Theme.text(this, "صوت الأذان", 19, Theme.GOLD_LIGHT, Theme.bodyBold()));
        String[] muezzins = {"الشيخ ناصر القطامي", "الشيخ نصر الدين طوبار"};
        final TextView[] mChips = new TextView[2];
        LinearLayout mRow = new LinearLayout(this);
        mRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView chip = Theme.text(this, muezzins[i], 14.5f, Theme.CREAM, Theme.bodyBold());
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(Theme.dp(this, 8), Theme.dp(this, 12), Theme.dp(this, 8), Theme.dp(this, 12));
            Theme.pressScale(chip);
            chip.setOnClickListener(v -> {
                prefs.edit().putInt("muezzin", idx).apply();
                for (int j = 0; j < 2; j++) {
                    mChips[j].setBackground(Theme.chipBg(this, j == idx));
                    mChips[j].setTextColor(j == idx ? Color.parseColor("#1A1206") : Theme.CREAM);
                }
            });
            mChips[i] = chip;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) lp.setMarginStart(Theme.dp(this, 10));
            mRow.addView(chip, lp);
        }
        int curM = prefs.getInt("muezzin", 0);
        for (int j = 0; j < 2; j++) {
            mChips[j].setBackground(Theme.chipBg(this, j == curM));
            mChips[j].setTextColor(j == curM ? Color.parseColor("#1A1206") : Theme.CREAM);
        }
        addSpaced(muezzinCard, mRow, 12);
        addSpaced(col, muezzinCard, 18);

        // toggles card
        LinearLayout togCard = vcol();
        togCard.setBackground(Theme.cardBg(this, 24));
        togCard.setPadding(cp, cp, cp, cp);
        togCard.addView(Theme.text(this, "التنبيهات", 19, Theme.GOLD_LIGHT, Theme.bodyBold()));
        addSpaced(togCard, toggleRow("الأذان عند كل صلاة", "adhan", true), 8);
        addSpaced(togCard, toggleRow("تنبيه سوزي قبل الصلاة بـ 5 دقائق", "pre", true), 8);
        addSpaced(togCard, toggleRow("تذكير «صلّي على النبي» بصوت سوزي", "salawat", true), 8);

        TextView freqLbl = Theme.text(this, "كل قد إيه أفكّرك تصلي على النبي؟", 15, Theme.CREAM, Theme.bodyBold());
        addSpaced(togCard, freqLbl, 16);
        int[] freqs = {15, 30, 60, 120};
        String[] freqLabels = {"ربع ساعة", "نص ساعة", "ساعة", "ساعتين"};
        final TextView[] fChips = new TextView[4];
        LinearLayout fRow = new LinearLayout(this);
        fRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView chip = Theme.text(this, freqLabels[i], 13.5f, Theme.CREAM, Theme.bodyBold());
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(Theme.dp(this, 4), Theme.dp(this, 10), Theme.dp(this, 4), Theme.dp(this, 10));
            Theme.pressScale(chip);
            chip.setOnClickListener(v -> {
                prefs.edit().putInt("salawat_min", freqs[idx]).apply();
                for (int j = 0; j < 4; j++) {
                    fChips[j].setBackground(Theme.chipBg(this, j == idx));
                    fChips[j].setTextColor(j == idx ? Color.parseColor("#1A1206") : Theme.CREAM);
                }
                Scheduler.scheduleAll(this);
            });
            fChips[i] = chip;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            if (i > 0) lp.setMarginStart(Theme.dp(this, 8));
            fRow.addView(chip, lp);
        }
        int curF = prefs.getInt("salawat_min", 30);
        for (int j = 0; j < 4; j++) {
            boolean on = freqs[j] == curF;
            fChips[j].setBackground(Theme.chipBg(this, on));
            fChips[j].setTextColor(on ? Color.parseColor("#1A1206") : Theme.CREAM);
        }
        addSpaced(togCard, fRow, 10);
        addSpaced(col, togCard, 16);

        // test buttons
        LinearLayout testRow = new LinearLayout(this);
        testRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView testAdhan = goldButton("جرّب الأذان");
        testAdhan.setOnClickListener(v -> playTest("test_adhan"));
        TextView testVoice = goldButton("اسمع صوت سوزي");
        testVoice.setOnClickListener(v -> playTest("test_voice"));
        testRow.addView(testAdhan, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(0, -2, 1f);
        tvLp.setMarginStart(Theme.dp(this, 12));
        testRow.addView(testVoice, tvLp);
        addSpaced(col, testRow, 18);

        // exact alarm permission (Android 12+)
        if (Build.VERSION.SDK_INT >= 31) {
            android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                LinearLayout warn = vcol();
                warn.setBackground(Theme.cardBg(this, 24));
                warn.setPadding(cp, cp, cp, cp);
                warn.addView(Theme.text(this, "فعّل «المنبهات الدقيقة» عشان الأذان ييجي في معاده بالظبط يا بيسو",
                        15, Theme.CREAM, Theme.bodyBold()));
                TextView btn = goldButton("افتح إعدادات الإذن");
                btn.setOnClickListener(v -> {
                    try {
                        Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    } catch (Exception ignored) {}
                });
                addSpaced(warn, btn, 12);
                addSpaced(col, warn, 16);
            }
        }

        TextView about = Theme.text(this,
                "«صلاتي يا بيسو» — اتعمل بحب عشانك\nالمواقيت لبرهمتوش، مركز السنبلاوين (الهيئة المصرية)\nالتنبيهات بصوت سوزي، والأذان للقطامي وطوبار",
                13.5f, Theme.MUTED, Theme.body());
        about.setGravity(Gravity.CENTER);
        about.setLineSpacing(0, 1.5f);
        addSpaced(col, about, 26);

        return scrollPage(col);
    }

    private TextView goldButton(String label) {
        TextView b = Theme.text(this, label, 16, Color.parseColor("#1A1206"), Theme.bodyBold());
        b.setGravity(Gravity.CENTER);
        b.setBackground(Theme.goldPill(this));
        b.setPadding(Theme.dp(this, 16), Theme.dp(this, 14), Theme.dp(this, 16), Theme.dp(this, 14));
        Theme.pressScale(b);
        return b;
    }

    private void playTest(String type) {
        Intent svc = new Intent(this, PlayService.class);
        svc.putExtra("type", type);
        svc.putExtra("name", "التجربة");
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
        else startService(svc);
    }

    private View toggleRow(String label, String key, boolean def) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView lbl = Theme.text(this, label, 15.5f, Theme.CREAM, Theme.body());
        row.addView(lbl, new LinearLayout.LayoutParams(0, -2, 1f));

        FrameLayout track = new FrameLayout(this);
        View knob = new View(this);
        int tw = Theme.dp(this, 54), th = Theme.dp(this, 30), ks = Theme.dp(this, 24);
        track.addView(knob, new FrameLayout.LayoutParams(ks, ks, Gravity.CENTER_VERTICAL));
        final boolean[] on = {prefs.getBoolean(key, def)};
        Runnable style = () -> {
            GradientDrawable t = new GradientDrawable();
            t.setCornerRadius(Theme.dp(this, 999));
            t.setColor(on[0] ? Theme.EMERALD : Color.argb(50, 255, 255, 255));
            t.setStroke(Math.max(1, Theme.dp(this, 1)), Theme.CARD_STROKE);
            track.setBackground(t);
            GradientDrawable k = new GradientDrawable();
            k.setShape(GradientDrawable.OVAL);
            k.setColor(on[0] ? Theme.GOLD_LIGHT : Theme.MUTED);
            knob.setBackground(k);
            FrameLayout.LayoutParams klp = (FrameLayout.LayoutParams) knob.getLayoutParams();
            klp.gravity = Gravity.CENTER_VERTICAL | (on[0] ? Gravity.START : Gravity.END);
            klp.setMarginStart(Theme.dp(this, 3));
            klp.setMarginEnd(Theme.dp(this, 3));
            knob.setLayoutParams(klp);
        };
        style.run();
        Theme.pressScale(track);
        track.setOnClickListener(v -> {
            on[0] = !on[0];
            prefs.edit().putBoolean(key, on[0]).apply();
            style.run();
            Scheduler.scheduleAll(this);
        });
        row.addView(track, new LinearLayout.LayoutParams(tw, th));
        return row;
    }
}
