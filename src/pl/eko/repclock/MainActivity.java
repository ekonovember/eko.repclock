package pl.eko.repclock;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Set counter (top) + stopwatch (bottom: tap = start/stop, border bar = progress through the current minute). */
public class MainActivity extends Activity {
    static final int BG = Color.parseColor("#050505");
    static final int RED = Color.parseColor("#E8394D");
    static final int ORANGE = Color.parseColor("#FF8A3D");
    static final int WHITE = Color.WHITE;
    static final int DIM = Color.parseColor("#2A2A2A");
    static final int GREY = Color.parseColor("#8A8A8A");

    private int count = 0;
    private boolean running = false;
    private long startAt = 0, accumulated = 0;
    private boolean screenOn = true;   // on every app start: keep the screen on

    private TextView countView, timeView, screenBtn;
    private MinuteBorder border;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() { renderTime(); if (running) handler.postDelayed(this, 40); }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        restore();
        applyScreen();
        Typeface heavy = Typeface.create("sans-serif-black", Typeface.BOLD);
        Typeface cond = Typeface.create("sans-serif-condensed", Typeface.BOLD);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // ---------- TOP: set counter ----------
        FrameLayout top = new FrameLayout(this);
        countView = new TextView(this);
        countView.setTextColor(WHITE);
        countView.setTypeface(heavy);
        countView.setGravity(Gravity.CENTER);
        countView.setIncludeFontPadding(false);
        countView.setShadowLayer(dp(6), 0, 0, Color.parseColor("#66E8394D"));
        countView.setOnClickListener(v -> { count++; v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); renderCount(); save(); });
        top.addView(countView, new FrameLayout.LayoutParams(-1, -1));

        TextView label = new TextView(this);
        label.setText("SERIA");
        label.setTextColor(GREY);
        label.setTypeface(heavy);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        label.setLetterSpacing(0.45f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        lp.topMargin = dp(18);
        top.addView(label, lp);

        // screen-on toggle, top-left corner
        screenBtn = new TextView(this);
        screenBtn.setTypeface(cond);
        screenBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        screenBtn.setGravity(Gravity.CENTER);
        screenBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
        screenBtn.setOnClickListener(v -> { screenOn = !screenOn; v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); applyScreen(); renderScreenBtn(); });
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(64), dp(40), Gravity.TOP | Gravity.START);
        sp.setMargins(dp(12), dp(12), 0, 0);
        top.addView(screenBtn, sp);

        Button resetCount = button("RESET");
        resetCount.setOnClickListener(v -> { count = 0; v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); renderCount(); save(); });
        LinearLayout topCol = new LinearLayout(this);
        topCol.setOrientation(LinearLayout.VERTICAL);
        topCol.addView(top, new LinearLayout.LayoutParams(-1, 0, 1f));
        topCol.addView(resetCount, resetParams());
        root.addView(topCol, new LinearLayout.LayoutParams(-1, 0, 1f));

        View sep = new View(this);
        sep.setBackgroundColor(DIM);
        root.addView(sep, new LinearLayout.LayoutParams(-1, dp(2)));

        // ---------- BOTTOM: stopwatch ----------
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);

        FrameLayout panel = new FrameLayout(this);
        border = new MinuteBorder(this);
        panel.addView(border, new FrameLayout.LayoutParams(-1, -1));
        timeView = new TextView(this);
        timeView.setTypeface(heavy);
        timeView.setGravity(Gravity.CENTER);
        timeView.setIncludeFontPadding(false);
        timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 108);
        panel.addView(timeView, new FrameLayout.LayoutParams(-1, -1));
        panel.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); if (running) stop(); else start(); });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, 0, 1f);
        pp.setMargins(dp(14), dp(14), dp(14), dp(10));
        bottom.addView(panel, pp);

        Button resetTime = button("RESET");
        // RESET: always back to zero; if running, it keeps counting from 0
        resetTime.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            accumulated = 0; startAt = SystemClock.elapsedRealtime(); renderTime(); save();
        });
        bottom.addView(resetTime, resetParams());
        root.addView(bottom, new LinearLayout.LayoutParams(-1, 0, 1f));

        setContentView(root);
        renderCount(); renderTime(); renderScreenBtn();
        if (running) handler.post(tick);
    }

    private void start() { startAt = SystemClock.elapsedRealtime(); running = true; handler.post(tick); renderTime(); save(); }
    private void stop() { accumulated = elapsed(); running = false; handler.removeCallbacks(tick); renderTime(); save(); }
    private long elapsed() { return running ? accumulated + SystemClock.elapsedRealtime() - startAt : accumulated; }

    private void applyScreen() {
        if (screenOn) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    private void renderScreenBtn() {
        screenBtn.setText(screenOn ? "ON" : "OFF");
        screenBtn.setTextColor(screenOn ? BG : GREY);
        GradientDrawable g = new GradientDrawable();
        g.setColor(screenOn ? RED : Color.TRANSPARENT);
        g.setStroke(dp(2), screenOn ? RED : GREY);
        g.setCornerRadius(dp(4));
        screenBtn.setBackground(g);
    }

    private void renderCount() {
        countView.setText(String.valueOf(count));
        countView.setTextSize(TypedValue.COMPLEX_UNIT_SP, count >= 100 ? 150 : 200);
    }

    private void renderTime() {
        long ms = elapsed();
        long totalSec = ms / 1000;
        long h = totalSec / 3600, m = (totalSec % 3600) / 60, s = totalSec % 60;
        timeView.setText(h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s));
        timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, h > 0 ? 80 : 108);
        timeView.setTextColor(running ? ORANGE : WHITE);
        timeView.setShadowLayer(running ? dp(5) : 0, 0, 0, Color.parseColor("#55E8394D"));
        border.set((ms % 60000) / 60000f, running);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(RED);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        b.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        b.setLetterSpacing(0.25f);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#111111"));
        bg.setStroke(dp(2), RED);
        bg.setCornerRadius(dp(4));
        b.setBackground(bg);
        b.setStateListAnimator(null);
        return b;
    }

    private LinearLayout.LayoutParams resetParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(72));
        p.setMargins(dp(14), dp(6), dp(14), dp(16));
        return p;
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    /** Stopwatch panel border: a bar travels the perimeter once per minute (from top centre, clockwise). */
    static class MinuteBorder extends View {
        private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG), prog = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path(), seg = new Path();
        private PathMeasure pm;
        private float frac; private boolean active;
        MinuteBorder(Context c) {
            super(c);
            float d = c.getResources().getDisplayMetrics().density;
            base.setStyle(Paint.Style.STROKE); base.setStrokeWidth(4 * d); base.setColor(DIM);
            prog.setStyle(Paint.Style.STROKE); prog.setStrokeWidth(6 * d); prog.setStrokeCap(Paint.Cap.SQUARE);
            glow.setStyle(Paint.Style.STROKE); glow.setStrokeWidth(14 * d); glow.setStrokeCap(Paint.Cap.ROUND);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }
        void set(float f, boolean a) { frac = f; active = a; invalidate(); }
        @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
            float in = 10 * getResources().getDisplayMetrics().density, r = 14 * getResources().getDisplayMetrics().density;
            RectF rc = new RectF(in, in, w - in, h - in);
            path.reset();
            // from the middle of the top edge, clockwise
            path.moveTo(rc.centerX(), rc.top);
            path.lineTo(rc.right - r, rc.top); path.quadTo(rc.right, rc.top, rc.right, rc.top + r);
            path.lineTo(rc.right, rc.bottom - r); path.quadTo(rc.right, rc.bottom, rc.right - r, rc.bottom);
            path.lineTo(rc.left + r, rc.bottom); path.quadTo(rc.left, rc.bottom, rc.left, rc.bottom - r);
            path.lineTo(rc.left, rc.top + r); path.quadTo(rc.left, rc.top, rc.left + r, rc.top);
            path.lineTo(rc.centerX(), rc.top);
            pm = new PathMeasure(path, false);
        }
        @Override protected void onDraw(Canvas c) {
            c.drawPath(path, base);
            if (pm == null || frac <= 0) return;
            float len = pm.getLength() * frac;
            seg.reset(); pm.getSegment(0, len, seg, true);
            int col = active ? RED : Color.parseColor("#7A1020");
            glow.setColor(col); glow.setAlpha(active ? 35 : 15);
            prog.setColor(col);
            c.drawPath(seg, glow);
            c.drawPath(seg, prog);
            if (active) { // bright "head" of the bar
                float[] pos = new float[2]; pm.getPosTan(len, pos, null);
                Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG); dot.setColor(ORANGE);
                dot.setShadowLayer(5 * getResources().getDisplayMetrics().density, 0, 0, RED);
                c.drawCircle(pos[0], pos[1], 5 * getResources().getDisplayMetrics().density, dot);
            }
        }
    }

    private void save() {
        getSharedPreferences("s", MODE_PRIVATE).edit()
            .putInt("count", count).putBoolean("running", running)
            .putLong("startAt", startAt).putLong("acc", accumulated)
            .putLong("boot", System.currentTimeMillis() - SystemClock.elapsedRealtime()).apply();
    }
    private void restore() {
        SharedPreferences p = getSharedPreferences("s", MODE_PRIVATE);
        count = p.getInt("count", 0);
        running = p.getBoolean("running", false);
        startAt = p.getLong("startAt", 0);
        accumulated = p.getLong("acc", 0);
        long bootNow = System.currentTimeMillis() - SystemClock.elapsedRealtime();
        if (running && Math.abs(bootNow - p.getLong("boot", bootNow)) > 5000) running = false;
    }

    @Override protected void onPause() { super.onPause(); save(); }
    @Override protected void onDestroy() { super.onDestroy(); handler.removeCallbacks(tick); }
}
