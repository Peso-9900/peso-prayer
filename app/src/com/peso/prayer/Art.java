package com.peso.prayer;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Programmatic Islamic artwork: night gradient, geometric star pattern, crescent-moon logo, countdown ring. */
public class Art {

    public static class BgView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        public BgView(Context c) { super(c); }
        @Override protected void onDraw(Canvas cv) {
            int w = getWidth(), h = getHeight();
            p.setShader(new LinearGradient(0, 0, w * 0.4f, h,
                    new int[]{Theme.BG_TOP, Theme.BG_MID, Theme.BG_BOT},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            p.setStyle(Paint.Style.FILL);
            cv.drawRect(0, 0, w, h, p);
            p.setShader(null);
            // soft golden glow top
            p.setShader(new android.graphics.RadialGradient(w / 2f, -h * 0.12f, w * 0.95f,
                    Color.argb(70, 217, 180, 91), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            cv.drawRect(0, 0, w, h, p);
            p.setShader(null);
            // eight-point star pattern, very faint
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Theme.dp(getContext(), 1));
            p.setColor(Color.argb(20, 244, 222, 156));
            float step = Theme.dp(getContext(), 72);
            float r = Theme.dp(getContext(), 20);
            for (float y = step / 2; y < h + step; y += step) {
                float off = ((int) (y / step) % 2 == 0) ? 0 : step / 2;
                for (float x = off; x < w + step; x += step) {
                    drawStar(cv, p, x, y, r, 8, -90);
                    cv.drawCircle(x, y, r * 0.32f, p);
                }
            }
            // scattered tiny stars
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(110, 255, 244, 200));
            java.util.Random rnd = new java.util.Random(42);
            for (int i = 0; i < 70; i++) {
                float x = rnd.nextFloat() * w, y = rnd.nextFloat() * h * 0.75f;
                float s = 1 + rnd.nextFloat() * Theme.dp(getContext(), 1.6f);
                cv.drawCircle(x, y, s, p);
            }
        }
    }

    public static void drawStar(Canvas cv, Paint p, float cx, float cy, float r, int points, float startDeg) {
        Path path = new Path();
        double inner = r * 0.55;
        for (int i = 0; i < points * 2; i++) {
            double ang = Math.toRadians(startDeg + i * 180.0 / points);
            double rad = (i % 2 == 0) ? r : inner;
            float x = cx + (float) (rad * Math.cos(ang));
            float y = cy + (float) (rad * Math.sin(ang));
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        path.close();
        cv.drawPath(path, p);
    }

    /** Golden crescent cradling a mosque dome + minarets inside an ornamental ring. */
    public static class LogoView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        public LogoView(Context c) { super(c); }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float R = Math.min(w, h) / 2f;
            // outer ornamental rings
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(R * 0.022f);
            p.setColor(Color.argb(160, 217, 180, 91));
            cv.drawCircle(cx, cy, R * 0.96f, p);
            p.setStrokeWidth(R * 0.012f);
            p.setColor(Color.argb(90, 217, 180, 91));
            cv.drawCircle(cx, cy, R * 0.885f, p);
            // small stars on ring
            p.setStyle(Paint.Style.FILL);
            p.setColor(Theme.GOLD);
            for (int i = 0; i < 12; i++) {
                double a = Math.toRadians(i * 30 - 90);
                float x = cx + (float) (R * 0.922f * Math.cos(a));
                float y = cy + (float) (R * 0.922f * Math.sin(a));
                drawStar(cv, p, x, y, R * 0.045f, 8, -90);
            }
            // crescent (two circles, even-odd)
            Path crescent = new Path();
            crescent.setFillType(Path.FillType.EVEN_ODD);
            crescent.addCircle(cx - R * 0.06f, cy - R * 0.10f, R * 0.52f, Path.Direction.CW);
            crescent.addCircle(cx + R * 0.16f, cy - R * 0.24f, R * 0.44f, Path.Direction.CW);
            p.setShader(new LinearGradient(cx - R, cy - R, cx + R, cy + R,
                    new int[]{Theme.GOLD_LIGHT, Theme.GOLD, Theme.GOLD_DEEP}, null, Shader.TileMode.CLAMP));
            cv.drawPath(crescent, p);
            p.setShader(null);
            // star near crescent tip
            p.setColor(Theme.GOLD_LIGHT);
            drawStar(cv, p, cx + R * 0.42f, cy - R * 0.52f, R * 0.11f, 8, -90);
            // mosque silhouette at base
            p.setColor(Color.parseColor("#0A2340"));
            p.setStyle(Paint.Style.FILL);
            float base = cy + R * 0.62f;
            float mw = R * 0.95f;
            Path mosque = new Path();
            float left = cx - mw / 2f, right = cx + mw / 2f;
            mosque.moveTo(left, base);
            mosque.lineTo(left, base - R * 0.20f);
            mosque.lineTo(cx - R * 0.30f, base - R * 0.20f);
            // dome
            mosque.cubicTo(cx - R * 0.30f, base - R * 0.48f, cx - R * 0.10f, base - R * 0.52f, cx, base - R * 0.66f);
            mosque.cubicTo(cx + R * 0.10f, base - R * 0.52f, cx + R * 0.30f, base - R * 0.48f, cx + R * 0.30f, base - R * 0.20f);
            mosque.lineTo(right, base - R * 0.20f);
            mosque.lineTo(right, base);
            mosque.close();
            cv.drawPath(mosque, p);
            // minarets
            float minW = R * 0.07f;
            for (float mx : new float[]{left + R * 0.05f, right - R * 0.05f}) {
                cv.drawRect(mx - minW / 2, base - R * 0.52f, mx + minW / 2, base, p);
                Path cap = new Path();
                cap.moveTo(mx - minW * 0.95f, base - R * 0.52f);
                cap.lineTo(mx, base - R * 0.72f);
                cap.lineTo(mx + minW * 0.95f, base - R * 0.52f);
                cap.close();
                cv.drawPath(cap, p);
                cv.drawCircle(mx, base - R * 0.75f, R * 0.022f, p);
            }
            // golden door + windows
            p.setColor(Theme.GOLD_LIGHT);
            RectF door = new RectF(cx - R * 0.075f, base - R * 0.24f, cx + R * 0.075f, base);
            Path doorPath = new Path();
            doorPath.moveTo(door.left, door.bottom);
            doorPath.lineTo(door.left, door.top + R * 0.07f);
            doorPath.quadTo(cx, door.top - R * 0.05f, door.right, door.top + R * 0.07f);
            doorPath.lineTo(door.right, door.bottom);
            doorPath.close();
            cv.drawPath(doorPath, p);
            cv.drawCircle(cx - R * 0.36f, base - R * 0.11f, R * 0.032f, p);
            cv.drawCircle(cx + R * 0.36f, base - R * 0.11f, R * 0.032f, p);
            // finial crescent on dome
            p.setColor(Theme.GOLD);
            Path fin = new Path();
            fin.setFillType(Path.FillType.EVEN_ODD);
            fin.addCircle(cx, base - R * 0.72f, R * 0.055f, Path.Direction.CW);
            fin.addCircle(cx + R * 0.025f, base - R * 0.74f, R * 0.046f, Path.Direction.CW);
            cv.drawPath(fin, p);
        }
    }

    /** Circular countdown ring with gradient stroke and glowing head dot. */
    public static class RingView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        public float fraction = 0f; // elapsed fraction 0..1
        public RingView(Context c) { super(c); }
        public void setFraction(float f) { fraction = Math.max(0, Math.min(1, f)); invalidate(); }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float stroke = Theme.dp(getContext(), 10);
            float R = Math.min(w, h) / 2f - stroke;
            RectF oval = new RectF(cx - R, cy - R, cx + R, cy + R);
            // track
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(stroke);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setShader(null);
            p.setColor(Color.argb(36, 255, 255, 255));
            cv.drawArc(oval, 0, 360, false, p);
            // progress (remaining time) from top, clockwise; RTL-friendly sweep
            float sweep = (1f - fraction) * 360f;
            p.setShader(new android.graphics.SweepGradient(cx, cy,
                    new int[]{Theme.GOLD_DEEP, Theme.GOLD, Theme.GOLD_LIGHT, Theme.EMERALD, Theme.GOLD_DEEP},
                    new float[]{0f, 0.35f, 0.6f, 0.85f, 1f}));
            // rotate gradient so it starts at top
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.postRotate(-90, cx, cy);
            p.getShader().setLocalMatrix(m);
            cv.drawArc(oval, -90, sweep, false, p);
            p.setShader(null);
            // head dot
            double ang = Math.toRadians(-90 + sweep);
            float hx = cx + (float) (R * Math.cos(ang));
            float hy = cy + (float) (R * Math.sin(ang));
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(90, 244, 222, 156));
            cv.drawCircle(hx, hy, stroke * 1.15f, p);
            p.setColor(Theme.GOLD_LIGHT);
            cv.drawCircle(hx, hy, stroke * 0.62f, p);
            p.setColor(Color.WHITE);
            cv.drawCircle(hx, hy, stroke * 0.3f, p);
            // tick stars at quarters
            p.setColor(Color.argb(120, 217, 180, 91));
            for (int i = 0; i < 4; i++) {
                double a = Math.toRadians(i * 90 - 90);
                float x = cx + (float) ((R - stroke * 1.6f) * Math.cos(a));
                float y = cy + (float) ((R - stroke * 1.6f) * Math.sin(a));
                drawStar(cv, p, x, y, Theme.dp(getContext(), 5), 8, -90);
            }
        }
    }
}
