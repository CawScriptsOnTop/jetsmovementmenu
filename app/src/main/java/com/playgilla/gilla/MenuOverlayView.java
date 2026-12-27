package com.playgilla.gilla;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class MenuOverlayView extends View {

    // --- colors ---
    private static final int BG_COLOR       = Color.parseColor("#0D0D14");
    private static final int HEADER_COLOR   = Color.parseColor("#08080E");
    private static final int TAB_COLOR      = Color.parseColor("#161620");
    private static final int TAB_ACTIVE     = Color.parseColor("#252535");
    private static final int TEXT_PRIMARY   = Color.parseColor("#E8ECF0");
    private static final int TEXT_SECONDARY = Color.parseColor("#8090A0");
    private static final int ACCENT_ICE     = Color.parseColor("#7BAACF");
    private static final int TOGGLE_ON      = Color.parseColor("#4A7DA8");
    private static final int TOGGLE_OFF     = Color.parseColor("#2A2A38");
    private static final int SLIDER_BG      = Color.parseColor("#1E1E2C");
    private static final int SLIDER_FILL    = Color.parseColor("#4A7DA8");
    private static final int SLIDER_THUMB   = Color.parseColor("#CCDDEE");

    // --- paints ---
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint togglePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sliderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint snowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tabPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dripPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // --- state ---
    private int currentTab = 0; // 0=movement, 1=fov
    private boolean boosterEnabled = false;
    private float boostMultiplier = 3.0f;
    private boolean pullModEnabled = false;
    private float pullMultiplier = 5.0f;
    private float pullForce = 15.0f;
    private boolean fovEnabled = false;
    private float fovValue = 120f;

    // --- snow ---
    private final ArrayList<Snowflake> snowflakes = new ArrayList<>();
    private static final int SNOW_COUNT = 60;
    private final Random random = new Random();

    // --- layout ---
    private static final float HEADER_H = 56f;
    private static final float TAB_H = 40f;
    private static final float PADDING = 16f;

    // --- interaction ---
    private int draggingSlider = -1; // which slider is being dragged
    private final float[] sliderPositions = new float[4]; // boost, pull_mult, pull_force, fov

    // --- animation ---
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long startTime;

    // --- prefs ---
    private SharedPreferences prefs;

    static class Snowflake {
        float x, y, speed, size, drift, phase;
    }

    public MenuOverlayView(Context context) {
        super(context);
        prefs = context.getSharedPreferences("jetts_menu", Context.MODE_PRIVATE);
        loadPrefs();
        initPaints();
        initSnow();
        startTime = System.currentTimeMillis();

        // 60fps redraw
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (getVisibility() == VISIBLE) {
                    invalidate();
                }
                handler.postDelayed(this, 16);
            }
        });
    }

    private void initPaints() {
        textPaint.setColor(TEXT_PRIMARY);
        textPaint.setTextSize(sp(15));
        textPaint.setFakeBoldText(true);

        subTextPaint.setColor(TEXT_SECONDARY);
        subTextPaint.setTextSize(sp(11));

        snowPaint.setColor(Color.WHITE);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.5f);
        borderPaint.setColor(Color.parseColor("#2A3040"));

        sectionPaint.setColor(ACCENT_ICE);
        sectionPaint.setTextSize(sp(12));
        sectionPaint.setFakeBoldText(true);
        sectionPaint.setTextAlign(Paint.Align.CENTER);
    }

    private void initSnow() {
        for (int i = 0; i < SNOW_COUNT; i++) {
            snowflakes.add(newSnow(true));
        }
    }

    private Snowflake newSnow(boolean randomY) {
        Snowflake s = new Snowflake();
        s.x = random.nextFloat() * getWidthF();
        s.y = randomY ? random.nextFloat() * getHeightF() : -random.nextFloat() * 20f;
        s.speed = 20f + random.nextFloat() * 50f;
        s.size = 1.5f + random.nextFloat() * 3f;
        s.drift = -10f + random.nextFloat() * 20f;
        s.phase = random.nextFloat() * (float) Math.PI * 2f;
        return s;
    }

    private float getWidthF() { return getWidth() > 0 ? getWidth() : 340f * density(); }
    private float getHeightF() { return getHeight() > 0 ? getHeight() : 480f * density(); }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float d = density();
        float time = (System.currentTimeMillis() - startTime) / 1000f;

        // main bg
        bgPaint.setColor(BG_COLOR);
        RectF bgRect = new RectF(0, 0, w, h);
        canvas.drawRoundRect(bgRect, 16 * d, 16 * d, bgPaint);
        canvas.drawRoundRect(bgRect, 16 * d, 16 * d, borderPaint);

        // draw snow behind content
        drawSnow(canvas, w, h, time);

        // header
        headerPaint.setColor(HEADER_COLOR);
        RectF headerRect = new RectF(0, 0, w, HEADER_H * d);
        canvas.drawRoundRect(new RectF(0, 0, w, (HEADER_H + 8) * d), 16 * d, 16 * d, headerPaint);
        canvas.drawRect(new RectF(0, 16 * d, w, (HEADER_H + 8) * d), headerPaint);

        // title
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(sp(18));
        titlePaint.setFakeBoldText(true);
        titlePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("JETT'S MOVEMENT MENU", w / 2f, 28 * d, titlePaint);

        // subtitle
        subTextPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("ice cold movement", w / 2f, 44 * d, subTextPaint);

        // tabs
        float tabY = (HEADER_H + 4) * d;
        float tabW = (w - 12 * d) / 2f;

        tabPaint.setColor(currentTab == 0 ? TAB_ACTIVE : TAB_COLOR);
        canvas.drawRoundRect(new RectF(4 * d, tabY, 4 * d + tabW, tabY + TAB_H * d), 8 * d, 8 * d, tabPaint);

        tabPaint.setColor(currentTab == 1 ? TAB_ACTIVE : TAB_COLOR);
        canvas.drawRoundRect(new RectF(8 * d + tabW, tabY, 8 * d + tabW * 2, tabY + TAB_H * d), 8 * d, 8 * d, tabPaint);

        Paint tabTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tabTextPaint.setTextSize(sp(13));
        tabTextPaint.setFakeBoldText(true);
        tabTextPaint.setTextAlign(Paint.Align.CENTER);

        tabTextPaint.setColor(currentTab == 0 ? Color.WHITE : TEXT_SECONDARY);
        canvas.drawText("MOVEMENT", 4 * d + tabW / 2f, tabY + TAB_H * d * 0.65f, tabTextPaint);

        tabTextPaint.setColor(currentTab == 1 ? Color.WHITE : TEXT_SECONDARY);
        canvas.drawText("FOV", 8 * d + tabW + tabW / 2f, tabY + TAB_H * d * 0.65f, tabTextPaint);

        // content
        float contentY = tabY + (TAB_H + 12) * d;
        canvas.save();
        canvas.translate(PADDING * d, contentY);

        if (currentTab == 0) {
            drawMovementTab(canvas, w - PADDING * 2 * d, h - contentY);
        } else {
            drawFovTab(canvas, w - PADDING * 2 * d, h - contentY);
        }

        canvas.restore();

        // icicle drips along bottom
        drawDrips(canvas, w, h, time, d);
    }

    private void drawMovementTab(Canvas canvas, float w, float h) {
        float d = density();
        float y = 0;

        // section: hand velocity booster
        canvas.drawText("— HAND VELOCITY BOOSTER —", w / 2f, y + sp(14), sectionPaint);
        y += 28 * d;

        // toggle
        y = drawToggle(canvas, "Booster", boosterEnabled, 0, w, y);
        y += 12 * d;

        // boost multiplier slider
        y = drawSlider(canvas, "Boost Multiplier", boostMultiplier, 1f, 10f, "x", 0, w, y);
        y += 24 * d;

        // section: pull mod
        canvas.drawText("— PULL MOD —", w / 2f, y + sp(14), sectionPaint);
        y += 28 * d;

        // toggle
        y = drawToggle(canvas, "Pull Mod", pullModEnabled, 1, w, y);
        y += 12 * d;

        // speed multiplier
        y = drawSlider(canvas, "Speed Multiplier", pullMultiplier, 1f, 15f, "x", 1, w, y);
        y += 8 * d;

        // pull force
        y = drawSlider(canvas, "Pull Force", pullForce, 5f, 50f, "", 2, w, y);
    }

    private void drawFovTab(Canvas canvas, float w, float h) {
        float d = density();
        float y = 0;

        canvas.drawText("— FIELD OF VIEW —", w / 2f, y + sp(14), sectionPaint);
        y += 28 * d;

        y = drawToggle(canvas, "FOV Override", fovEnabled, 2, w, y);
        y += 12 * d;

        y = drawSlider(canvas, "FOV Value", fovValue, 60f, 180f, "°", 3, w, y);
        y += 24 * d;

        // presets label
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setColor(TEXT_SECONDARY);
        textPaint.setTextSize(sp(13));
        canvas.drawText("Quick Presets", 0, y + sp(13), textPaint);
        y += 24 * d;

        // preset buttons
        float btnW = (w - 12 * d) / 4f;
        String[] presets = {"90°", "120°", "150°", "MAX"};
        float[] presetVals = {90f, 120f, 150f, 180f};

        for (int i = 0; i < 4; i++) {
            float bx = i * (btnW + 4 * d);
            RectF btnRect = new RectF(bx, y, bx + btnW, y + 32 * d);

            Paint btnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            boolean selected = Math.abs(fovValue - presetVals[i]) < 1f;
            btnPaint.setColor(selected ? TOGGLE_ON : TAB_COLOR);
            canvas.drawRoundRect(btnRect, 6 * d, 6 * d, btnPaint);

            Paint btnText = new Paint(Paint.ANTI_ALIAS_FLAG);
            btnText.setColor(selected ? Color.WHITE : TEXT_SECONDARY);
            btnText.setTextSize(sp(12));
            btnText.setTextAlign(Paint.Align.CENTER);
            btnText.setFakeBoldText(true);
            canvas.drawText(presets[i], bx + btnW / 2f, y + 21 * d, btnText);
        }
    }

    private float drawToggle(Canvas canvas, String label, boolean value, int toggleId, float w, float y) {
        float d = density();

        // label
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setColor(TEXT_PRIMARY);
        textPaint.setTextSize(sp(14));
        canvas.drawText(label, 0, y + sp(14), textPaint);

        // toggle track
        float trackW = 44 * d;
        float trackH = 24 * d;
        float trackX = w - trackW;
        float trackY = y;

        togglePaint.setColor(value ? TOGGLE_ON : TOGGLE_OFF);
        canvas.drawRoundRect(new RectF(trackX, trackY, trackX + trackW, trackY + trackH), trackH / 2, trackH / 2, togglePaint);

        // toggle thumb
        float thumbR = 9 * d;
        float thumbX = value ? trackX + trackW - thumbR - 3 * d : trackX + thumbR + 3 * d;
        float thumbY = trackY + trackH / 2f;
        togglePaint.setColor(Color.WHITE);
        canvas.drawCircle(thumbX, thumbY, thumbR, togglePaint);

        // status text
        subTextPaint.setTextAlign(Paint.Align.LEFT);
        subTextPaint.setColor(value ? ACCENT_ICE : TEXT_SECONDARY);
        subTextPaint.setTextSize(sp(10));
        canvas.drawText(value ? "ENABLED" : "DISABLED", 0, y + sp(14) + 16 * d, subTextPaint);

        return y + 36 * d;
    }

    private float drawSlider(Canvas canvas, String label, float value, float min, float max, String suffix, int sliderId, float w, float y) {
        float d = density();

        // label + value
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setColor(TEXT_SECONDARY);
        textPaint.setTextSize(sp(12));
        canvas.drawText(label, 0, y + sp(12), textPaint);

        String valText = String.format("%.1f%s", value, suffix);
        textPaint.setTextAlign(Paint.Align.RIGHT);
        textPaint.setColor(ACCENT_ICE);
        canvas.drawText(valText, w, y + sp(12), textPaint);

        y += 20 * d;

        // slider track
        float trackH = 6 * d;
        float trackY = y;
        sliderPaint.setColor(SLIDER_BG);
        canvas.drawRoundRect(new RectF(0, trackY, w, trackY + trackH), trackH / 2, trackH / 2, sliderPaint);

        // filled portion
        float pct = (value - min) / (max - min);
        sliderPaint.setColor(SLIDER_FILL);
        canvas.drawRoundRect(new RectF(0, trackY, w * pct, trackY + trackH), trackH / 2, trackH / 2, sliderPaint);

        // thumb
        float thumbX = w * pct;
        float thumbR = 8 * d;
        sliderPaint.setColor(SLIDER_THUMB);
        canvas.drawCircle(thumbX, trackY + trackH / 2f, thumbR, sliderPaint);

        // store position for touch handling
        sliderPositions[sliderId] = trackY;

        return y + 20 * d;
    }

    private void drawSnow(Canvas canvas, float w, float h, float time) {
        float dt = 0.016f; // ~60fps
        for (int i = 0; i < snowflakes.size(); i++) {
            Snowflake s = snowflakes.get(i);
            s.y += s.speed * dt;
            s.x += (s.drift + (float) Math.sin(time + s.phase) * 8f) * dt;

            if (s.y > h + 10 || s.x < -10 || s.x > w + 10) {
                snowflakes.set(i, newSnow(false));
                s = snowflakes.get(i);
            }

            float alpha = Math.min(1f, s.size / 4f) * 0.5f;
            snowPaint.setAlpha((int) (alpha * 255));
            canvas.drawCircle(s.x, s.y, s.size, snowPaint);
        }
        snowPaint.setAlpha(255);
    }

    private void drawDrips(Canvas canvas, float w, float h, float time, float d) {
        int dripCount = 14;
        float spacing = w / dripCount;
        for (int i = 0; i < dripCount; i++) {
            float x = i * spacing + spacing * 0.5f;
            float dripLen = (6f + (float) Math.sin(time * 1.5f + i * 0.8f) * 4f) * d;
            float alpha = 0.25f + (float) Math.sin(time * 2f + i) * 0.12f;

            dripPaint.setColor(ACCENT_ICE);
            dripPaint.setAlpha((int) (alpha * 255));
            canvas.drawRoundRect(new RectF(x - d, h - 2 * d, x + d, h + dripLen), d, d, dripPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float d = density();
        float x = event.getX();
        float y = event.getY();
        float contentW = getWidth() - PADDING * 2 * d;
        float contentX = x - PADDING * d;

        float tabY = (HEADER_H + 4) * d;
        float tabW = (getWidth() - 12 * d) / 2f;
        float contentStartY = tabY + (TAB_H + 12) * d;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // tab clicks
                if (y >= tabY && y <= tabY + TAB_H * d) {
                    if (x < getWidth() / 2f) currentTab = 0;
                    else currentTab = 1;
                    invalidate();
                    return true;
                }

                // toggle clicks (in content area)
                float relY = y - contentStartY;
                if (currentTab == 0) {
                    // booster toggle area (~28d to ~64d)
                    if (relY >= 28 * d && relY <= 64 * d && contentX > contentW - 48 * d) {
                        boosterEnabled = !boosterEnabled;
                        savePrefs();
                        invalidate();
                        return true;
                    }
                    // pull mod toggle area
                    float pullToggleY = 28 * d + 36 * d + 12 * d + 40 * d + 24 * d + 28 * d;
                    if (relY >= pullToggleY && relY <= pullToggleY + 36 * d && contentX > contentW - 48 * d) {
                        pullModEnabled = !pullModEnabled;
                        savePrefs();
                        invalidate();
                        return true;
                    }
                } else {
                    // fov toggle
                    if (relY >= 28 * d && relY <= 64 * d && contentX > contentW - 48 * d) {
                        fovEnabled = !fovEnabled;
                        savePrefs();
                        invalidate();
                        return true;
                    }

                    // preset buttons
                    float presetY = 28 * d + 36 * d + 12 * d + 40 * d + 24 * d + 24 * d;
                    if (relY >= presetY && relY <= presetY + 32 * d) {
                        float btnW = (contentW - 12 * d) / 4f;
                        int btnIdx = (int) (contentX / (btnW + 4 * d));
                        if (btnIdx >= 0 && btnIdx < 4) {
                            float[] vals = {90f, 120f, 150f, 180f};
                            fovValue = vals[btnIdx];
                            savePrefs();
                            invalidate();
                            return true;
                        }
                    }
                }

                // check sliders
                draggingSlider = findSlider(relY, d);
                if (draggingSlider >= 0) {
                    updateSliderValue(draggingSlider, contentX / contentW);
                    invalidate();
                    return true;
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (draggingSlider >= 0) {
                    float pct = Math.max(0, Math.min(1, contentX / contentW));
                    updateSliderValue(draggingSlider, pct);
                    invalidate();
                    return true;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (draggingSlider >= 0) {
                    draggingSlider = -1;
                    savePrefs();
                    return true;
                }
                break;
        }

        return true; // consume all touches to prevent pass-through
    }

    private int findSlider(float relY, float d) {
        // approximate slider y positions based on layout
        if (currentTab == 0) {
            // slider 0: boost mult (~76d to ~96d from content top)
            float s0 = 28 * d + 36 * d + 12 * d + 20 * d;
            if (Math.abs(relY - s0) < 20 * d) return 0;

            // slider 1: pull mult
            float s1 = s0 + 40 * d + 24 * d + 28 * d + 36 * d + 12 * d + 20 * d;
            if (Math.abs(relY - s1) < 20 * d) return 1;

            // slider 2: pull force
            float s2 = s1 + 28 * d;
            if (Math.abs(relY - s2) < 20 * d) return 2;
        } else {
            // slider 3: fov value
            float s3 = 28 * d + 36 * d + 12 * d + 20 * d;
            if (Math.abs(relY - s3) < 20 * d) return 3;
        }
        return -1;
    }

    private void updateSliderValue(int sliderId, float pct) {
        pct = Math.max(0, Math.min(1, pct));
        switch (sliderId) {
            case 0: boostMultiplier = 1f + pct * 9f; break;
            case 1: pullMultiplier = 1f + pct * 14f; break;
            case 2: pullForce = 5f + pct * 45f; break;
            case 3: fovValue = 60f + pct * 120f; break;
        }
    }

    private void loadPrefs() {
        boosterEnabled = prefs.getBoolean("booster", false);
        boostMultiplier = prefs.getFloat("boost_mult", 3.0f);
        pullModEnabled = prefs.getBoolean("pull_mod", false);
        pullMultiplier = prefs.getFloat("pull_mult", 5.0f);
        pullForce = prefs.getFloat("pull_force", 15.0f);
        fovEnabled = prefs.getBoolean("fov", false);
        fovValue = prefs.getFloat("fov_val", 120f);
    }

    private void savePrefs() {
        prefs.edit()
                .putBoolean("booster", boosterEnabled)
                .putFloat("boost_mult", boostMultiplier)
                .putBoolean("pull_mod", pullModEnabled)
                .putFloat("pull_mult", pullMultiplier)
                .putFloat("pull_force", pullForce)
                .putBoolean("fov", fovEnabled)
                .putFloat("fov_val", fovValue)
                .apply();
    }

    // settings getters for external access
    public boolean isBoosterEnabled() { return boosterEnabled; }
    public float getBoostMultiplier() { return boostMultiplier; }
    public boolean isPullModEnabled() { return pullModEnabled; }
    public float getPullMultiplier() { return pullMultiplier; }
    public float getPullForce() { return pullForce; }
    public boolean isFovEnabled() { return fovEnabled; }
    public float getFovValue() { return fovValue; }

    private float density() { return getResources().getDisplayMetrics().density; }
    private float sp(float sp) { return sp * getResources().getDisplayMetrics().scaledDensity; }
}
