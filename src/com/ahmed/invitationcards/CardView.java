package com.ahmed.invitationcards;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CardView extends View {
    public Templates.T t;
    public String[] data;

    public CardView(Context c, Templates.T t, String[] data) {
        super(c);
        this.t = t;
        this.data = data;
    }

    public void setData(String[] d) { data = d; invalidate(); }

    @Override protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        if (w <= 0) w = 600;
        setMeasuredDimension(w, (int) (w * 1.25f));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawCard(canvas, getWidth(), getHeight(), t, data);
    }

    public static void drawCard(Canvas c, float W, float H, Templates.T t, String[] d) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float u = W / 100f;
        float cx = W / 2f;

        p.setShader(new LinearGradient(0, 0, 0, H, t.bg1, t.bg2, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.FILL);
        c.drawRect(0, 0, W, H, p);
        p.setShader(null);

        // Soft watercolour wash in the flower colours
        wash(c, u * 6, u * 8, u * 30, t.flower, 30, p);
        wash(c, W - u * 6, u * 10, u * 26, t.flower2, 30, p);
        wash(c, u * 8, H - u * 8, u * 28, t.flower2, 26, p);
        wash(c, W - u * 8, H - u * 6, u * 30, t.flower, 30, p);

        // Thin inner border, flowers sit over it like printed cards
        if (t.style != 15) {
            p.setStyle(Paint.Style.STROKE);
            p.setColor(t.accent);
            p.setAlpha(190);
            p.setStrokeWidth(Math.max(1f, u * 0.35f));
            c.drawRect(u * 4.2f, u * 4.2f, W - u * 4.2f, H - u * 4.2f, p);
            p.setAlpha(110);
            p.setStrokeWidth(Math.max(1f, u * 0.18f));
            c.drawRect(u * 5.8f, u * 5.8f, W - u * 5.8f, H - u * 5.8f, p);
            p.setAlpha(255);
        }

        drawPattern(c, W, H, u, t, p);

        float y = H * 0.145f;
        if (t.style == 8 || t.style == 4 || t.style == 16) y = H * 0.165f;
        if (t.style == 13) y = H * 0.20f;
        if (t.style == 14) y = H * 0.175f;

        // Eyebrow, small caps
        y = drawCaps(c, d[0], cx, y, W * 0.76f, u * 2.9f, t.muted, u);
        y += u * 4.6f;

        // Title, script for floral cards, caps for modern cards
        if (t.serif) {
            y = drawScript(c, d[1], cx, y + u * 1.5f, W * 0.8f, u * 5.6f, t.accent, u);
            y += u * 3.4f;
        } else {
            y = drawCaps(c, d[1].toUpperCase(), cx, y, W * 0.8f, u * 4.4f, t.accent, u);
            y += u * 4.2f;
        }

        // Names, the hero. Split on & like reference cards.
        y = drawNames(c, d[2], cx, y, W, u, t);
        y += u * 4.4f;

        // Message
        y = drawWrapped(c, d[3], cx, y, W * 0.72f, u * 3.55f, t.muted,
                t.serif, false, u * 4.8f, true);
        y += u * 6.4f;

        // Date block: weekday | big day | time, month and year above
        y = drawDate(c, d[4], d[5], cx, y, W, u, t);
        y += u * 5.4f;

        // Venue
        y = drawCaps(c, d[6], cx, y, W * 0.78f, u * 3.3f, t.ink, u);

        // RSVP near the bottom, above bottom flowers where present
        float rsvpY = H - u * 11.5f;
        if (t.style == 12) rsvpY = H - u * 23f;
        if (t.style == 8) rsvpY = H - u * 15f;
        if (rsvpY < y + u * 6) rsvpY = y + u * 6;
        line(c, cx - u * 7, rsvpY - u * 4.2f, cx + u * 7, t.accent, u, p);
        drawDiamond(c, cx, rsvpY - u * 4.2f, u * 1.1f, t.accent, p);
        drawWrapped(c, d[7], cx, rsvpY, W * 0.78f, u * 3.2f, t.muted,
                false, false, u * 4.4f, false);
    }

    // ---------- Text ----------
    private static Paint paint(float size, int color, Typeface tf) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(tf);
        return p;
    }

    private static Typeface script() {
        return Typeface.create("cursive", Typeface.NORMAL);
    }

    private static float drawCaps(Canvas c, String text, float cx, float y,
                                  float maxW, float size, int color, float u) {
        if (text == null || text.trim().length() == 0) return y;
        Paint p = paint(size, color,
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        p.setLetterSpacing(0.14f);
        List<String> lines = wrap(text.trim().toUpperCase(), p, maxW);
        for (String ln : lines) {
            c.drawText(ln, cx, y, p);
            y += size * 1.45f;
        }
        return y - size * 1.45f;
    }

    private static float drawScript(Canvas c, String text, float cx, float y,
                                    float maxW, float size, int color, float u) {
        if (text == null || text.trim().length() == 0) return y;
        Paint p = paint(size, color, script());
        while (p.measureText(text.trim()) > maxW && size > u * 3) {
            size -= u * 0.3f;
            p.setTextSize(size);
        }
        List<String> lines = wrap(text.trim(), p, maxW);
        for (String ln : lines) {
            c.drawText(ln, cx, y, p);
            y += size * 1.25f;
        }
        return y - size * 1.25f;
    }

    private static float drawNames(Canvas c, String names, float cx, float y,
                                   float W, float u, Templates.T t) {
        if (names == null) names = "";
        names = names.trim();
        float maxW = (t.style == 6) ? W * 0.6f : W * 0.82f;
        if (names.contains("&")) {
            String[] parts = names.split("&", 2);
            String a = parts[0].trim();
            String b = parts.length > 1 ? parts[1].trim() : "";
            float size = u * 10.5f;
            Paint p = paint(size, t.ink, t.serif ? script()
                    : Typeface.create(Typeface.SERIF, Typeface.BOLD));
            while ((p.measureText(a) > maxW || p.measureText(b) > maxW)
                    && size > u * 5.5f) {
                size -= u * 0.4f;
                p.setTextSize(size);
            }
            y += size * 0.55f;
            c.drawText(a, cx, y, p);
            y += u * 6.2f;
            Paint amp = paint(u * 5.2f, t.accent, script());
            c.drawText("&", cx, y, amp);
            y += size * 0.95f;
            c.drawText(b, cx, y, p);
            return y;
        }
        if (t.serif) {
            return drawScript(c, names, cx, y + u * 4.5f, maxW, u * 9.5f, t.ink, u);
        }
        Paint p = paint(u * 8.2f, t.ink,
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        float size = u * 8.2f;
        List<String> lines = wrap(names, p, maxW);
        while (lines.size() > 2 && size > u * 5f) {
            size -= u * 0.4f;
            p.setTextSize(size);
            lines = wrap(names, p, maxW);
        }
        y += size * 0.6f;
        for (String ln : lines) {
            c.drawText(ln, cx, y, p);
            y += size * 1.2f;
        }
        return y - size * 1.2f;
    }

    private static final Pattern DATE_RE = Pattern.compile(
            "^\\s*([A-Za-z]+),?\\s+(\\d{1,2})\\s+([A-Za-z]+)\\s+(\\d{4})\\s*$");

    private static float drawDate(Canvas c, String date, String time, float cx,
                                  float y, float W, float u, Templates.T t) {
        date = date == null ? "" : date.trim();
        time = time == null ? "" : time.trim();
        Matcher m = DATE_RE.matcher(date);
        if (!m.matches()) {
            String line = date + (time.length() > 0 && date.length() > 0
                    ? "  |  " + time : time);
            return drawCaps(c, line, cx, y, W * 0.8f, u * 3.6f, t.ink, u);
        }
        String weekday = m.group(1).toUpperCase();
        String day = m.group(2);
        String monthYear = (m.group(3) + " " + m.group(4)).toUpperCase();

        Paint month = paint(u * 3.1f, t.muted,
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        month.setLetterSpacing(0.22f);
        c.drawText(monthYear, cx, y, month);
        y += u * 8.6f;

        Paint side = paint(u * 3.4f, t.ink,
                Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        side.setLetterSpacing(0.1f);
        String timeText = time.toUpperCase();
        while (side.measureText(timeText) > u * 27 && side.getTextSize() > u * 2.2f) {
            side.setTextSize(side.getTextSize() - u * 0.2f);
        }
        Paint big = paint(u * 10.5f, t.ink,
                Typeface.create(Typeface.SERIF, Typeface.BOLD));

        float dayW = Math.max(u * 15, big.measureText(day) + u * 4);
        side.setTextAlign(Paint.Align.RIGHT);
        c.drawText(weekday, cx - dayW / 2 - u * 4, y, side);
        side.setTextAlign(Paint.Align.LEFT);
        c.drawText(timeText, cx + dayW / 2 + u * 4, y, side);
        big.setTextAlign(Paint.Align.CENTER);
        c.drawText(day, cx, y + u * 1.2f, big);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(t.accent);
        p.setStrokeWidth(Math.max(1f, u * 0.3f));
        c.drawLine(cx - dayW / 2, y - u * 6.4f, cx - dayW / 2, y + u * 2.2f, p);
        c.drawLine(cx + dayW / 2, y - u * 6.4f, cx + dayW / 2, y + u * 2.2f, p);
        return y + u * 2.2f;
    }

    private static float drawWrapped(Canvas c, String text, float cx, float y,
                                     float maxW, float size, int color,
                                     boolean serif, boolean bold, float lineH,
                                     boolean italic) {
        if (text == null || text.trim().length() == 0) return y;
        int style = bold ? Typeface.BOLD
                : (italic && serif ? Typeface.ITALIC : Typeface.NORMAL);
        Paint p = paint(size, color, Typeface.create(
                serif ? Typeface.SERIF : Typeface.SANS_SERIF, style));
        List<String> lines = wrap(text.trim(), p, maxW);
        for (String ln : lines) {
            c.drawText(ln, cx, y, p);
            y += lineH;
        }
        return y - lineH;
    }

    private static List<String> wrap(String text, Paint p, float maxW) {
        List<String> out = new ArrayList<>();
        String cur = "";
        for (String w : text.split("\\s+")) {
            String test = cur.length() == 0 ? w : cur + " " + w;
            if (p.measureText(test) <= maxW || cur.length() == 0) cur = test;
            else { out.add(cur); cur = w; }
        }
        if (cur.length() > 0) out.add(cur);
        if (out.size() > 4) out = out.subList(0, 4);
        return out;
    }

    // ---------- Decoration ----------
    private static void wash(Canvas c, float x, float y, float r, int color,
                             int alpha, Paint p) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setAlpha(alpha);
        c.drawCircle(x, y, r, p);
        p.setAlpha(alpha / 2);
        c.drawCircle(x + r * 0.35f, y + r * 0.3f, r * 0.7f, p);
        p.setAlpha(255);
    }

    private static void line(Canvas c, float x1, float y, float x2, int color,
                             float u, Paint p) {
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(Math.max(1f, u * 0.3f));
        c.drawLine(x1, y, x2, y, p);
    }

    private static void drawDiamond(Canvas c, float cx, float cy, float r,
                                    int color, Paint p) {
        Path path = new Path();
        path.moveTo(cx, cy - r); path.lineTo(cx + r, cy);
        path.lineTo(cx, cy + r); path.lineTo(cx - r, cy);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    private static void flower(Canvas c, float x, float y, float r,
                               int petal, int centre, float rot, Paint p) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 6; i++) {
            c.save();
            c.translate(x, y);
            c.rotate(rot + i * 60);
            p.setColor(petal);
            p.setAlpha(235);
            c.drawOval(new RectF(-r * 0.42f, -r, r * 0.42f, -r * 0.12f), p);
            c.restore();
        }
        p.setAlpha(255);
        p.setColor(centre);
        c.drawCircle(x, y, r * 0.3f, p);
        p.setColor(Color.WHITE);
        p.setAlpha(160);
        c.drawCircle(x - r * 0.1f, y - r * 0.1f, r * 0.1f, p);
        p.setAlpha(255);
    }

    private static void leaf(Canvas c, float x, float y, float len, float rot,
                             int color, Paint p) {
        c.save();
        c.translate(x, y);
        c.rotate(rot);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setAlpha(220);
        Path path = new Path();
        path.moveTo(0, -len);
        path.quadTo(len * 0.42f, -len * 0.3f, 0, len * 0.55f);
        path.quadTo(-len * 0.42f, -len * 0.3f, 0, -len);
        c.drawPath(path, p);
        p.setAlpha(255);
        c.restore();
    }

    // Flower cluster growing from a corner. sx, sy are +1 or -1 directions.
    private static void cluster(Canvas c, float x, float y, float u,
                                Templates.T t, int sx, int sy, Paint p) {
        leaf(c, x + sx * u * 7, y + sy * u * 3, u * 6, sx * 55, t.leaf, p);
        leaf(c, x + sx * u * 3, y + sy * u * 7.5f, u * 6, sx * 125, t.leaf, p);
        leaf(c, x + sx * u * 11, y + sy * u * 8, u * 5, sx * 85, t.leaf, p);
        flower(c, x + sx * u * 4.5f, y + sy * u * 4.5f, u * 4.6f,
                t.flower, t.accent, 12, p);
        flower(c, x + sx * u * 11, y + sy * u * 3.2f, u * 3.4f,
                t.flower2, t.accent, 40, p);
        flower(c, x + sx * u * 3.2f, y + sy * u * 11.5f, u * 3.2f,
                t.flower2, t.flower, 70, p);
        flower(c, x + sx * u * 10.5f, y + sy * u * 10, u * 2.4f,
                t.flower, Color.WHITE, 25, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(t.flower);
        c.drawCircle(x + sx * u * 15, y + sy * u * 6, u * 1.1f, p);
        c.drawCircle(x + sx * u * 6, y + sy * u * 15.5f, u * 1.1f, p);
        p.setColor(t.accent);
        c.drawCircle(x + sx * u * 14, y + sy * u * 13, u * 0.8f, p);
    }

    private static void garland(Canvas c, float W, float y, float u,
                                Templates.T t, Paint p) {
        for (int i = 0; i < 9; i++) {
            float x = W * (0.08f + i * 0.105f);
            float yy = y + (float) Math.sin(i * 1.1) * u * 1.6f;
            leaf(c, x + u * 2.5f, yy, u * 3.6f, 70, t.leaf, p);
            flower(c, x, yy, u * (i % 2 == 0 ? 3.1f : 2.4f),
                    i % 2 == 0 ? t.flower : t.flower2, t.accent, i * 30, p);
        }
    }

    private static Path heartPath(float cx, float cy, float s) {
        Path path = new Path();
        path.moveTo(cx, cy + s * 0.85f);
        path.cubicTo(cx - s * 1.25f, cy + s * 0.1f, cx - s * 0.85f,
                cy - s * 0.95f, cx, cy - s * 0.35f);
        path.cubicTo(cx + s * 0.85f, cy - s * 0.95f, cx + s * 1.25f,
                cy + s * 0.1f, cx, cy + s * 0.85f);
        path.close();
        return path;
    }

    private static void balloon(Canvas c, float x, float y, float r, int color,
                                Paint p) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setAlpha(240);
        c.drawOval(new RectF(x - r * 0.82f, y - r, x + r * 0.82f, y + r), p);
        p.setAlpha(255);
        Path tri = new Path();
        tri.moveTo(x - r * 0.18f, y + r);
        tri.lineTo(x + r * 0.18f, y + r);
        tri.lineTo(x, y + r * 1.3f);
        tri.close();
        c.drawPath(tri, p);
        p.setColor(Color.WHITE);
        p.setAlpha(150);
        c.drawOval(new RectF(x - r * 0.45f, y - r * 0.62f,
                x - r * 0.12f, y - r * 0.18f), p);
        p.setAlpha(255);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(Math.max(1f, r * 0.06f));
        Path string = new Path();
        string.moveTo(x, y + r * 1.3f);
        string.quadTo(x + r * 0.5f, y + r * 2.1f, x, y + r * 2.9f);
        c.drawPath(string, p);
    }

    private static void drawPattern(Canvas c, float W, float H, float u,
                                    Templates.T t, Paint p) {
        switch (t.style) {
            case 0:
                cluster(c, 0, 0, u, t, 1, 1, p);
                cluster(c, W, H, u, t, -1, -1, p);
                cluster(c, W, 0, u * 0.72f, t, -1, 1, p);
                cluster(c, 0, H, u * 0.72f, t, 1, -1, p);
                break;
            case 1: // ornate corners
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.accent);
                p.setStrokeWidth(Math.max(1f, u * 0.45f));
                float m = u * 8, s = u * 13;
                float[][] cs = {{m, m, 1, 1}, {W - m, m, -1, 1},
                        {m, H - m, 1, -1}, {W - m, H - m, -1, -1}};
                for (float[] cn : cs) {
                    c.drawLine(cn[0], cn[1] + cn[3] * s, cn[0], cn[1], p);
                    c.drawLine(cn[0], cn[1], cn[0] + cn[2] * s, cn[1], p);
                    c.drawArc(new RectF(Math.min(cn[0], cn[0] + cn[2] * u * 6),
                            Math.min(cn[1], cn[1] + cn[3] * u * 6),
                            Math.max(cn[0], cn[0] + cn[2] * u * 6),
                            Math.max(cn[1], cn[1] + cn[3] * u * 6)),
                            0, 360, false, p);
                    drawDiamond(c, cn[0] + cn[2] * s, cn[1], u * 1.2f, t.accent, p);
                    drawDiamond(c, cn[0], cn[1] + cn[3] * s, u * 1.2f, t.accent, p);
                }
                break;
            case 2: { // floral arch
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.accent);
                p.setStrokeWidth(Math.max(1f, u * 0.45f));
                RectF arch = new RectF(W * 0.13f, H * 0.055f, W * 0.87f, H * 0.955f);
                Path ap = new Path();
                ap.moveTo(arch.left, arch.bottom);
                ap.lineTo(arch.left, arch.top + arch.width() / 2);
                ap.arcTo(new RectF(arch.left, arch.top, arch.right,
                        arch.top + arch.width()), 180, 180);
                ap.lineTo(arch.right, arch.bottom);
                c.drawPath(ap, p);
                p.setAlpha(140);
                RectF arch2 = new RectF(W * 0.155f, H * 0.075f, W * 0.845f, H * 0.94f);
                Path ap2 = new Path();
                ap2.moveTo(arch2.left, arch2.bottom);
                ap2.lineTo(arch2.left, arch2.top + arch2.width() / 2);
                ap2.arcTo(new RectF(arch2.left, arch2.top, arch2.right,
                        arch2.top + arch2.width()), 180, 180);
                ap2.lineTo(arch2.right, arch2.bottom);
                c.drawPath(ap2, p);
                p.setAlpha(255);
                cluster(c, u * 4, H - u * 2, u, t, 1, -1, p);
                cluster(c, W - u * 4, H - u * 2, u, t, -1, -1, p);
                flower(c, W * 0.2f, H * 0.13f, u * 3.2f, t.flower2, t.accent, 20, p);
                flower(c, W * 0.8f, H * 0.13f, u * 3.2f, t.flower, t.accent, 55, p);
                leaf(c, W * 0.16f, H * 0.2f, u * 4.5f, -40, t.leaf, p);
                leaf(c, W * 0.84f, H * 0.2f, u * 4.5f, 40, t.leaf, p);
                break;
            }
            case 3:
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.accent);
                c.drawRect(W * 0.4f, u * 8, W * 0.6f, u * 8.55f, p);
                c.drawRect(W * 0.4f, H - u * 8.55f, W * 0.6f, H - u * 8, p);
                drawDiamond(c, W / 2, u * 8.3f, u * 1.3f, t.accent, p);
                drawDiamond(c, W / 2, H - u * 8.3f, u * 1.3f, t.accent, p);
                break;
            case 4: { // balloons and confetti
                balloon(c, u * 11, u * 13, u * 6.5f, t.flower, p);
                balloon(c, u * 20, u * 9, u * 5f, t.accent, p);
                balloon(c, W - u * 11, u * 13, u * 6.5f, t.flower2, p);
                balloon(c, W - u * 20, u * 9, u * 5f, t.flower, p);
                int[] cols = {t.flower, t.flower2, t.accent, t.leaf};
                float[][] dots = {{14,34},{88,30},{8,58},{93,62},{18,86},
                        {84,88},{30,10},{70,12},{50,6},{12,74},{90,76},{38,94},{64,95}};
                for (int i = 0; i < dots.length; i++) {
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(cols[i % cols.length]);
                    p.setAlpha(200);
                    if (i % 3 == 0) {
                        c.save();
                        c.translate(W * dots[i][0] / 100f, H * dots[i][1] / 100f);
                        c.rotate(i * 37);
                        c.drawRect(-u * 1.6f, -u * 0.5f, u * 1.6f, u * 0.5f, p);
                        c.restore();
                    } else {
                        c.drawCircle(W * dots[i][0] / 100f, H * dots[i][1] / 100f,
                                u * 0.9f, p);
                    }
                }
                p.setAlpha(255);
                break;
            }
            case 5:
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.accent);
                c.drawRect(0, 0, u * 3, H, p);
                c.drawRect(W - u * 3, 0, W, H, p);
                p.setAlpha(130);
                c.drawRect(u * 4.2f, 0, u * 4.8f, H, p);
                c.drawRect(W - u * 4.8f, 0, W - u * 4.2f, H, p);
                p.setAlpha(255);
                drawDiamond(c, u * 1.5f, H / 2, u * 1.4f, t.bg1, p);
                drawDiamond(c, W - u * 1.5f, H / 2, u * 1.4f, t.bg1, p);
                break;
            case 6: { // wreath around the names
                float cx = W / 2, cy = H * 0.40f, r = u * 31;
                for (int i = 0; i < 28; i++) {
                    double a = Math.toRadians(i * 360.0 / 28);
                    float x = cx + (float) Math.cos(a) * r;
                    float y = cy + (float) Math.sin(a) * r * 1.08f;
                    if (i % 3 == 0) {
                        flower(c, x, y, u * 2.7f,
                                i % 6 == 0 ? t.flower : t.flower2, t.accent, i * 24, p);
                    } else {
                        leaf(c, x, y, u * 3.8f, (float) Math.toDegrees(a) + 90,
                                t.leaf, p);
                    }
                }
                break;
            }
            case 7:
                wash(c, W * 0.9f, H * 0.3f, u * 34, t.flower, 42, p);
                wash(c, W * 0.08f, H * 0.72f, u * 30, t.flower2, 42, p);
                cluster(c, W, 0, u * 0.8f, t, -1, 1, p);
                cluster(c, 0, H, u * 0.8f, t, 1, -1, p);
                break;
            case 8:
                garland(c, W, u * 7.5f, u, t, p);
                garland(c, W, H - u * 7.5f, u, t, p);
                break;
            case 9: { // mihrab pointed arch
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.accent);
                p.setStrokeWidth(Math.max(1f, u * 0.55f));
                Path mp = new Path();
                float l = W * 0.14f, r = W * 0.86f, top = H * 0.06f, bot = H * 0.95f;
                mp.moveTo(l, bot);
                mp.lineTo(l, H * 0.34f);
                mp.cubicTo(l, H * 0.16f, W * 0.34f, H * 0.13f, W / 2, top);
                mp.cubicTo(W * 0.66f, H * 0.13f, r, H * 0.16f, r, H * 0.34f);
                mp.lineTo(r, bot);
                c.drawPath(mp, p);
                p.setAlpha(140);
                p.setStrokeWidth(Math.max(1f, u * 0.3f));
                Path mp2 = new Path();
                float l2 = W * 0.17f, r2 = W * 0.83f;
                mp2.moveTo(l2, H * 0.935f);
                mp2.lineTo(l2, H * 0.35f);
                mp2.cubicTo(l2, H * 0.19f, W * 0.36f, H * 0.155f, W / 2, H * 0.085f);
                mp2.cubicTo(W * 0.64f, H * 0.155f, r2, H * 0.19f, r2, H * 0.35f);
                mp2.lineTo(r2, H * 0.935f);
                c.drawPath(mp2, p);
                p.setAlpha(255);
                drawDiamond(c, W / 2, top, u * 1.8f, t.accent, p);
                cluster(c, 0, H, u * 0.85f, t, 1, -1, p);
                cluster(c, W, H, u * 0.85f, t, -1, -1, p);
                cluster(c, 0, 0, u * 0.6f, t, 1, 1, p);
                cluster(c, W, 0, u * 0.6f, t, -1, 1, p);
                break;
            }
            case 10: { // hearts
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.flower);
                p.setAlpha(36);
                c.drawPath(heartPath(W / 2, H * 0.42f, u * 30), p);
                p.setAlpha(255);
                p.setStyle(Paint.Style.STROKE);
                p.setColor(t.flower);
                p.setAlpha(150);
                p.setStrokeWidth(Math.max(1f, u * 0.4f));
                c.drawPath(heartPath(W / 2, H * 0.42f, u * 30), p);
                p.setAlpha(255);
                p.setStyle(Paint.Style.FILL);
                float[][] hs = {{12,10,3.2f},{88,12,2.6f},{10,88,2.6f},
                        {90,86,3.4f},{22,20,1.8f},{79,22,1.8f}};
                for (int i = 0; i < hs.length; i++) {
                    p.setColor(i % 2 == 0 ? t.flower : t.flower2);
                    p.setAlpha(230);
                    c.drawPath(heartPath(W * hs[i][0] / 100f,
                            H * hs[i][1] / 100f, u * hs[i][2]), p);
                }
                p.setAlpha(255);
                break;
            }
            case 11: { // haldi peacock feathers and marigolds
                garland(c, W, u * 7f, u, t, p);
                for (int side = 0; side < 2; side++) {
                    float baseX = side == 0 ? u * 9 : W - u * 9;
                    float dir = side == 0 ? 1 : -1;
                    for (int i = 0; i < 3; i++) {
                        float tipX = baseX + dir * u * (2 + i * 5);
                        float tipY = H - u * (26 - i * 5);
                        p.setStyle(Paint.Style.STROKE);
                        p.setColor(t.leaf);
                        p.setStrokeWidth(Math.max(1f, u * 0.45f));
                        c.drawLine(baseX, H - u * 4, tipX, tipY + u * 5, p);
                        p.setStyle(Paint.Style.FILL);
                        p.setColor(t.leaf);
                        c.drawOval(new RectF(tipX - u * 3.4f, tipY - u * 5.5f,
                                tipX + u * 3.4f, tipY + u * 5.5f), p);
                        p.setColor(Color.parseColor("#1F5FA8"));
                        c.drawOval(new RectF(tipX - u * 2.2f, tipY - u * 3.8f,
                                tipX + u * 2.2f, tipY + u * 3.8f), p);
                        p.setColor(t.accent);
                        c.drawOval(new RectF(tipX - u * 1.1f, tipY - u * 2f,
                                tipX + u * 1.1f, tipY + u * 2f), p);
                    }
                }
                break;
            }
            case 12: // dense bottom floral border, small top corners
                cluster(c, 0, 0, u * 0.8f, t, 1, 1, p);
                cluster(c, W, 0, u * 0.8f, t, -1, 1, p);
                for (int i = 0; i < 8; i++) {
                    float x = W * (0.06f + i * 0.125f);
                    leaf(c, x + u * 3, H - u * 8, u * 6, 35, t.leaf, p);
                    leaf(c, x - u * 3, H - u * 8, u * 6, -35, t.leaf, p);
                    flower(c, x, H - u * (6 + (i % 2) * 4), u * 4.4f,
                            i % 2 == 0 ? t.flower : t.flower2, t.accent, i * 28, p);
                    flower(c, x + u * 5, H - u * 13.5f, u * 2.6f,
                            i % 2 == 0 ? t.flower2 : t.flower, Color.WHITE, i * 40, p);
                }
                break;
            case 13: { // house
                float cx = W / 2, top = u * 7;
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.flower2);
                Path roof = new Path();
                roof.moveTo(cx - u * 13, top + u * 9);
                roof.lineTo(cx, top);
                roof.lineTo(cx + u * 13, top + u * 9);
                roof.close();
                c.drawPath(roof, p);
                p.setColor(Color.WHITE);
                c.drawRect(cx - u * 9.5f, top + u * 9, cx + u * 9.5f, top + u * 20, p);
                p.setColor(t.accent);
                c.drawRect(cx - u * 2.6f, top + u * 13.5f, cx + u * 2.6f, top + u * 20, p);
                p.setColor(t.flower);
                c.drawRect(cx - u * 7.5f, top + u * 11.5f, cx - u * 4.5f, top + u * 14.5f, p);
                c.drawRect(cx + u * 4.5f, top + u * 11.5f, cx + u * 7.5f, top + u * 14.5f, p);
                leaf(c, cx - u * 15, top + u * 15, u * 6, -25, t.leaf, p);
                leaf(c, cx + u * 15, top + u * 15, u * 6, 25, t.leaf, p);
                cluster(c, 0, H, u * 0.8f, t, 1, -1, p);
                cluster(c, W, H, u * 0.8f, t, -1, -1, p);
                break;
            }
            case 14: { // crescent, lanterns, stars
                float cx = W / 2;
                p.setStyle(Paint.Style.FILL);
                p.setColor(t.accent);
                c.drawCircle(cx, u * 12, u * 6.5f, p);
                p.setColor(t.bg1);
                c.drawCircle(cx + u * 3.2f, u * 10.4f, u * 5.6f, p);
                star(c, cx + u * 8.5f, u * 9, u * 2.2f, t.accent, p);
                lantern(c, u * 13, u * 6, u, t, p);
                lantern(c, W - u * 13, u * 6, u, t, p);
                lantern(c, u * 13, H - u * 22, u * 0.8f, t, p);
                lantern(c, W - u * 13, H - u * 22, u * 0.8f, t, p);
                float[][] stars = {{26,16},{74,18},{18,44},{84,46},{24,78},{78,80}};
                for (float[] st : stars) {
                    star(c, W * st[0] / 100f, H * st[1] / 100f, u * 1.5f, t.accent, p);
                }
                garland(c, W, H - u * 7f, u * 0.9f, t, p);
                break;
            }
            case 15: { // colour border, mehndi and fiesta feel
                int[] cols = {t.flower, t.flower2, t.leaf, t.accent};
                for (int i = 0; i < 16; i++) {
                    float x = W * (i + 0.5f) / 16f;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(cols[i % cols.length]);
                    Path tri = new Path();
                    tri.moveTo(x - u * 2.6f, 0); tri.lineTo(x + u * 2.6f, 0);
                    tri.lineTo(x, u * 5); tri.close();
                    c.drawPath(tri, p);
                    Path tri2 = new Path();
                    tri2.moveTo(x - u * 2.6f, H); tri2.lineTo(x + u * 2.6f, H);
                    tri2.lineTo(x, H - u * 5); tri2.close();
                    c.drawPath(tri2, p);
                    c.drawCircle(u * 2.8f, H * (i + 0.5f) / 16f, u * 1.5f, p);
                    c.drawCircle(W - u * 2.8f, H * (i + 0.5f) / 16f, u * 1.5f, p);
                }
                cluster(c, u * 3, u * 5, u * 0.8f, t, 1, 1, p);
                cluster(c, W - u * 3, H - u * 5, u * 0.8f, t, -1, -1, p);
                break;
            }
            case 16: { // baby rainbow
                int[] cols = {t.flower, t.leaf, t.accent, t.flower2};
                p.setStyle(Paint.Style.STROKE);
                for (int i = 0; i < cols.length; i++) {
                    p.setColor(cols[i]);
                    p.setAlpha(220);
                    p.setStrokeWidth(u * 2.6f);
                    float r = u * (17 - i * 2.8f);
                    c.drawArc(new RectF(W / 2 - r, u * 16 - r, W / 2 + r, u * 16 + r),
                            180, 180, false, p);
                }
                p.setAlpha(255);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.WHITE);
                cloud(c, W / 2 - u * 17, u * 16, u, p);
                cloud(c, W / 2 + u * 17, u * 16, u, p);
                float[][] dots = {{14,36},{88,34},{10,72},{90,74},{20,90},{82,90}};
                for (int i = 0; i < dots.length; i++) {
                    p.setColor(cols[i % cols.length]);
                    c.drawCircle(W * dots[i][0] / 100f, H * dots[i][1] / 100f,
                            u * 1.1f, p);
                }
                break;
            }
            default:
                cluster(c, 0, 0, u, t, 1, 1, p);
                cluster(c, W, H, u, t, -1, -1, p);
                break;
        }
        p.setAlpha(255);
    }

    private static void cloud(Canvas c, float x, float y, float u, Paint p) {
        c.drawCircle(x - u * 3, y, u * 3.2f, p);
        c.drawCircle(x, y - u * 1.8f, u * 4f, p);
        c.drawCircle(x + u * 3.4f, y, u * 3.2f, p);
        c.drawRect(x - u * 5.5f, y, x + u * 6, y + u * 2.4f, p);
    }

    private static void star(Canvas c, float x, float y, float r, int color,
                             Paint p) {
        Path path = new Path();
        for (int i = 0; i < 10; i++) {
            double a = Math.toRadians(-90 + i * 36);
            float rr = i % 2 == 0 ? r : r * 0.45f;
            float px = x + (float) Math.cos(a) * rr;
            float py = y + (float) Math.sin(a) * rr;
            if (i == 0) path.moveTo(px, py); else path.lineTo(px, py);
        }
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        p.setAlpha(230);
        c.drawPath(path, p);
        p.setAlpha(255);
    }

    private static void lantern(Canvas c, float x, float top, float u,
                                Templates.T t, Paint p) {
        p.setStyle(Paint.Style.STROKE);
        p.setColor(t.accent);
        p.setStrokeWidth(Math.max(1f, u * 0.3f));
        c.drawLine(x, top - u * 5, x, top, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(t.accent);
        c.drawRect(x - u * 2.2f, top, x + u * 2.2f, top + u * 1.2f, p);
        c.drawRect(x - u * 2.2f, top + u * 8, x + u * 2.2f, top + u * 9.2f, p);
        p.setColor(t.flower);
        p.setAlpha(235);
        Path body = new Path();
        body.moveTo(x - u * 2, top + u * 1.2f);
        body.lineTo(x + u * 2, top + u * 1.2f);
        body.lineTo(x + u * 3.2f, top + u * 4.6f);
        body.lineTo(x + u * 2, top + u * 8);
        body.lineTo(x - u * 2, top + u * 8);
        body.lineTo(x - u * 3.2f, top + u * 4.6f);
        body.close();
        c.drawPath(body, p);
        p.setAlpha(255);
        p.setColor(Color.WHITE);
        p.setAlpha(200);
        c.drawCircle(x, top + u * 4.6f, u * 1.3f, p);
        p.setAlpha(255);
    }
}
