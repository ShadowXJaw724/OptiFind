package com.szukajmysie;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A lightweight, reusable day-to-night color controller for OptiFind screens.
 * The sensor chooses the destination shade; ONE 20-FPS loop eases toward it.
 * It never starts a new animator for every light reading.
 */
public final class AdaptiveThemeController implements SensorEventListener {

    private static final String PREFS = "optifind_adaptive_theme";
    private static final String KEY_AUTO = "auto";
    private static final String KEY_MANUAL_DARK = "manual_dark";
    private static final String KEY_LAST_SHADE = "last_shade";

    private static final int LIGHT_TOP = Color.parseColor("#F4F7FC");
    private static final int LIGHT_BOTTOM = Color.parseColor("#E2ECF8");
    private static final int DARK_TOP = Color.parseColor("#161B26");
    private static final int DARK_BOTTOM = Color.parseColor("#0D111A");
    private static final int LIGHT_CARD = Color.WHITE;
    private static final int DARK_CARD = Color.parseColor("#1E2430");
    private static final int LIGHT_PRIMARY = Color.parseColor("#1A1C1E");
    private static final int DARK_PRIMARY = Color.parseColor("#E1E2E5");
    private static final int LIGHT_SECONDARY = Color.parseColor("#37474F");
    private static final int DARK_SECONDARY = Color.parseColor("#ADBCCB");
    private static final int LIGHT_DIVIDER = Color.parseColor("#D8E2EF");
    private static final int DARK_DIVIDER = Color.parseColor("#354457");
    private static final int LIGHT_ACCENT = Color.parseColor("#1267A3");
    private static final int DARK_ACCENT = Color.parseColor("#A2D4FF");
    private static final int LIGHT_PRIMARY_BUTTON = Color.parseColor("#17639D");
    private static final int DARK_PRIMARY_BUTTON = Color.parseColor("#275988");
    private static final int LIGHT_TONAL_BUTTON = Color.parseColor("#DEEBF9");
    private static final int DARK_TONAL_BUTTON = Color.parseColor("#283D55");
    private static final int LIGHT_TONAL_TEXT = Color.parseColor("#174E78");
    private static final int DARK_TONAL_TEXT = Color.parseColor("#E8F4FF");

    private static final long FRAME_DELAY_MS = 50L;        // maximum 20 UI updates/second
    private static final long SENSOR_INTERVAL_MS = 250L;   // choose a new target at most 4x/second
    private static final long STATUS_INTERVAL_MS = 800L;   // text updates shouldn't relayout constantly
    private static final float MIN_LUX = 3f;
    private static final float MAX_LUX = 180f;

    private final Activity activity;
    private final ViewGroup root;
    private final SharedPreferences prefs;
    private final SensorManager sensorManager;
    private final Sensor lightSensor;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final GradientDrawable background;

    private final List<MaterialCardView> cards = new ArrayList<>();
    private final List<TextView> primaryLabels = new ArrayList<>();
    private final List<TextView> secondaryLabels = new ArrayList<>();
    private final List<TextView> headerLabels = new ArrayList<>();
    private final List<ImageView> icons = new ArrayList<>();
    private final List<View> dividers = new ArrayList<>();
    private final List<Button> primaryButtons = new ArrayList<>();
    private final List<Button> tonalButtons = new ArrayList<>();

    private TextView sensorStatus;
    private TextView roleLabel;
    private Button autoButton;
    private int roleBaseColor = Color.parseColor("#236A52");
    private Runnable onPaletteApplied;

    private boolean autoEnabled;
    private boolean manualDark;
    private boolean dimmed;
    private boolean running;
    private boolean frameScheduled;
    private float displayedShade;
    private float targetShade;
    private float rawLux = -1f;
    private float filteredLux = -1f;
    private long lastSensorWork;
    private long lastStatusWork;
    private float lastAppliedBrightness = Float.NaN;

    private final Runnable frameStep = new Runnable() {
        @Override
        public void run() {
            frameScheduled = false;
            if (!running) return;

            float difference = targetShade - displayedShade;
            if (Math.abs(difference) < 0.006f) {
                displayedShade = targetShade;
            } else {
                // One steady easing loop: no new ValueAnimator or cancelled animations.
                displayedShade += difference * 0.24f;
            }
            paint(displayedShade);
            if (Math.abs(targetShade - displayedShade) >= 0.006f) {
                scheduleFrame();
            }
        }
    };

    public AdaptiveThemeController(Activity activity, ViewGroup root) {
        this.activity = activity;
        this.root = root;
        prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sensorManager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
        lightSensor = sensorManager == null ? null :
                sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        boolean phoneDark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        autoEnabled = prefs.getBoolean(KEY_AUTO, true) && lightSensor != null;
        manualDark = prefs.getBoolean(KEY_MANUAL_DARK, phoneDark);
        displayedShade = clamp(prefs.getFloat(KEY_LAST_SHADE, phoneDark ? 1f : 0f));
        targetShade = displayedShade;
        dimmed = displayedShade >= 0.7f;

        background = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{LIGHT_TOP, LIGHT_BOTTOM});
        root.setBackground(background);
        collectViews(root);
        paint(displayedShade);
    }

    /** XML view tags define the meaning of a label, icon or button. */
    private void collectViews(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            String tag = child.getTag() instanceof String ? (String) child.getTag() : "";
            if (child instanceof MaterialCardView) cards.add((MaterialCardView) child);
            if (child instanceof TextView && !(child instanceof Button)) {
                TextView label = (TextView) child;
                switch (tag) {
                    case "theme_primary": primaryLabels.add(label); break;
                    case "theme_secondary": secondaryLabels.add(label); break;
                    case "theme_header": headerLabels.add(label); break;
                }
            }
            if (child instanceof ImageView && "theme_icon".equals(tag)) {
                icons.add((ImageView) child);
            }
            if ("theme_divider".equals(tag)) dividers.add(child);
            if (child instanceof Button) {
                if ("theme_primary_button".equals(tag)) primaryButtons.add((Button) child);
                if ("theme_tonal_button".equals(tag)) tonalButtons.add((Button) child);
            }
            if (child instanceof ViewGroup) collectViews((ViewGroup) child);
        }
    }

    public void bindSensorStatus(TextView label) {
        sensorStatus = label;
        refreshStatus(true);
    }

    public void bindAutoButton(Button button) {
        autoButton = button;
        updateAutoButton();
    }

    public void bindRoleStatus(TextView label, int originalColor) {
        roleLabel = label;
        if (originalColor != 0) {
            roleBaseColor = originalColor | 0xFF000000;
        }
        int cardColor = blend(LIGHT_CARD, DARK_CARD, displayedShade);
        roleLabel.setTextColor(contrasting(roleBaseColor, cardColor, 4.5));
    }

    /** Optional refresh hook for ListView rows created AFTER the initial traversal. */
    public void setOnPaletteApplied(Runnable callback) {
        onPaletteApplied = callback;
    }

    public float getDisplayedShade() {
        return displayedShade;
    }

    public boolean isAutoEnabled() {
        return autoEnabled;
    }

    public boolean hasLightSensor() {
        return lightSensor != null;
    }

    public void toggleManualTheme() {
        autoEnabled = false;
        manualDark = targetShade < 0.5f;
        requestShade(manualDark ? 1f : 0f);
        saveMode();
        updateAutoButton();
        refreshStatus(true);
        updateBrightness();
    }

    public void toggleAutoMode() {
        if (lightSensor == null) return;
        autoEnabled = !autoEnabled;
        if (autoEnabled) {
            filteredLux = rawLux;
            lastSensorWork = 0L;
            if (rawLux >= 0f) processLux(rawLux);
        }
        saveMode();
        updateAutoButton();
        refreshStatus(true);
        updateBrightness();
    }

    private void saveMode() {
        prefs.edit().putBoolean(KEY_AUTO, autoEnabled)
                .putBoolean(KEY_MANUAL_DARK, manualDark).apply();
    }

    private void updateAutoButton() {
        if (autoButton == null) return;
        autoButton.setEnabled(lightSensor != null);
        autoButton.setText(lightSensor == null ? "Auto-czujnik: NIEDOSTĘPNY" :
                (autoEnabled ? "Auto-czujnik: WŁĄCZONY" : "Auto-czujnik: WYŁĄCZONY"));
    }

    public void onResume() {
        // The previously visible activity writes its shade onPause(), so the
        // newly displayed screen opens with the same palette, no white flash.
        autoEnabled = prefs.getBoolean(KEY_AUTO, autoEnabled) && lightSensor != null;
        manualDark = prefs.getBoolean(KEY_MANUAL_DARK, manualDark);
        displayedShade = clamp(prefs.getFloat(KEY_LAST_SHADE, displayedShade));
        targetShade = displayedShade;
        paint(displayedShade);
        updateAutoButton();
        refreshStatus(true);
        running = true;
        lastSensorWork = 0L;
        filteredLux = -1f;
        if (sensorManager != null && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
        dimmed = displayedShade >= 0.7f;
        updateBrightness();
    }

    public void onPause() {
        running = false;
        if (sensorManager != null) sensorManager.unregisterListener(this);
        handler.removeCallbacks(frameStep);
        frameScheduled = false;
        // Only save when leaving the screen, never on every sensor reading.
        prefs.edit().putFloat(KEY_LAST_SHADE, targetShade).apply();
        lastAppliedBrightness = Float.NaN;
    }

    public void close() {
        // Do not save a stale shade here: another Activity may already be on screen.
        running = false;
        if (sensorManager != null) sensorManager.unregisterListener(this);
        handler.removeCallbacks(frameStep);
        frameScheduled = false;
        onPaletteApplied = null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) return;
        float lux = event.values[0];
        if (Float.isNaN(lux) || Float.isInfinite(lux) || lux < 0f) return;
        rawLux = lux;
        long now = SystemClock.uptimeMillis();
        if (autoEnabled && now - lastSensorWork >= SENSOR_INTERVAL_MS) {
            lastSensorWork = now;
            processLux(lux);
        }
        if (now - lastStatusWork >= STATUS_INTERVAL_MS) {
            lastStatusWork = now;
            refreshStatus(false);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    private void processLux(float lux) {
        if (Float.isNaN(lux) || Float.isInfinite(lux) || lux < 0f) return;
        if (Float.isNaN(filteredLux) || filteredLux < 0f) {
            filteredLux = lux;
        } else {
            filteredLux = filteredLux + 0.20f * (lux - filteredLux);
        }

        float daylight = clamp((float) ((Math.log1p(filteredLux) - Math.log1p(MIN_LUX)) /
                (Math.log1p(MAX_LUX) - Math.log1p(MIN_LUX))));
        daylight = daylight * daylight * (3f - 2f * daylight);
        requestShade(1f - daylight);

        boolean nextDim = dimmed;
        if (filteredLux < 10f) nextDim = true;
        else if (filteredLux > 40f) nextDim = false;
        if (nextDim != dimmed) {
            dimmed = nextDim;
            updateBrightness();
        }
    }

    private void requestShade(float shade) {
        shade = clamp(shade);
        if (Math.abs(shade - targetShade) < 0.025f) return;
        targetShade = shade;
        if (running) scheduleFrame();
        else {
            displayedShade = targetShade;
            paint(displayedShade);
        }
    }

    private void scheduleFrame() {
        if (!frameScheduled) {
            frameScheduled = true;
            handler.postDelayed(frameStep, FRAME_DELAY_MS);
        }
    }

    private void refreshStatus(boolean force) {
        if (sensorStatus == null) return;
        String message;
        if (lightSensor == null) {
            message = "Czujnik światła: niedostępny";
        } else if (rawLux < 0f) {
            message = "Czujnik światła: oczekiwanie na pomiar...";
        } else {
            message = String.format(Locale.getDefault(),
                    "Czujnik światła: %.1f lx • Noc: %d%% (%s)", rawLux,
                    Math.round(targetShade * 100f),
                    autoEnabled ? "automatyczny" : "ręczny");
        }
        // Avoid a new TextView layout if the message is already identical.
        if (force || !message.contentEquals(sensorStatus.getText())) sensorStatus.setText(message);
    }

    private void updateBrightness() {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            float desired = (autoEnabled ? dimmed : manualDark) ? 0.18f :
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            if (Float.compare(desired, lastAppliedBrightness) == 0) return;
            WindowManager.LayoutParams params = activity.getWindow().getAttributes();
            if (params != null) {
                params.screenBrightness = desired;
                activity.getWindow().setAttributes(params);
                lastAppliedBrightness = desired;
            }
        } catch (Exception ignored) {
            // Guard against custom vendor ROMs or restricted permission environments
        }
    }

    private void paint(float amount) {
        amount = clamp(amount);
        int top = blend(LIGHT_TOP, DARK_TOP, amount);
        int bottom = blend(LIGHT_BOTTOM, DARK_BOTTOM, amount);
        background.setColors(new int[]{top, bottom});

        int card = blend(LIGHT_CARD, DARK_CARD, amount);
        int divider = blend(LIGHT_DIVIDER, DARK_DIVIDER, amount);
        for (MaterialCardView view : cards) {
            view.setCardBackgroundColor(card);
            view.setStrokeColor(divider);
        }

        int primary = contrasting(blend(LIGHT_PRIMARY, DARK_PRIMARY, amount), card, 4.5);
        int secondary = contrasting(blend(LIGHT_SECONDARY, DARK_SECONDARY, amount), card, 4.5);
        int header = contrasting(blend(LIGHT_PRIMARY, DARK_PRIMARY, amount), top, 4.5);
        for (TextView label : primaryLabels) label.setTextColor(primary);
        for (TextView label : secondaryLabels) label.setTextColor(secondary);
        for (TextView label : headerLabels) label.setTextColor(header);
        if (roleLabel != null) roleLabel.setTextColor(contrasting(roleBaseColor, card, 4.5));
        for (View view : dividers) view.setBackgroundColor(divider);
        int accent = contrasting(blend(LIGHT_ACCENT, DARK_ACCENT, amount), card, 3.0);
        ColorStateList tint = ColorStateList.valueOf(accent);
        for (ImageView view : icons) view.setImageTintList(tint);

        int primarySurface = blend(LIGHT_PRIMARY_BUTTON, DARK_PRIMARY_BUTTON, amount);
        for (Button view : primaryButtons) styleButton(view, primarySurface, Color.WHITE, card);
        int tonalSurface = blend(LIGHT_TONAL_BUTTON, DARK_TONAL_BUTTON, amount);
        int tonalText = contrasting(blend(LIGHT_TONAL_TEXT, DARK_TONAL_TEXT, amount), tonalSurface, 4.5);
        for (Button view : tonalButtons) styleButton(view, tonalSurface, tonalText, card);
        if (onPaletteApplied != null) onPaletteApplied.run();
    }

    /** Called by the TeamList adapter for visible rows created by ListView. */
    public void styleParticipantRow(View row) {
        if (row == null) return;
        int card = blend(LIGHT_CARD, DARK_CARD, displayedShade);
        int divider = blend(LIGHT_DIVIDER, DARK_DIVIDER, displayedShade);
        if (row instanceof MaterialCardView) {
            MaterialCardView cardView = (MaterialCardView) row;
            cardView.setCardBackgroundColor(card);
            cardView.setStrokeColor(divider);
        }
        TextView name = row.findViewById(R.id.tvParticipantName);
        TextView details = row.findViewById(R.id.tvParticipantDetails);
        if (name != null) name.setTextColor(contrasting(blend(
                LIGHT_PRIMARY, DARK_PRIMARY, displayedShade), card, 4.5));
        if (details != null) details.setTextColor(contrasting(blend(
                LIGHT_SECONDARY, DARK_SECONDARY, displayedShade), card, 4.5));
    }

    private void styleButton(Button button, int bg, int text, int card) {
        int disabledBg = ColorUtils.blendARGB(bg, card, 0.55f);
        int disabledText = ColorUtils.blendARGB(text, disabledBg, 0.4f);
        int[][] states = {new int[]{-android.R.attr.state_enabled}, new int[]{}};
        button.setBackgroundTintList(new ColorStateList(states, new int[]{disabledBg, bg}));
        ColorStateList foreground = new ColorStateList(states, new int[]{disabledText, text});
        button.setTextColor(foreground);
        if (button instanceof MaterialButton) ((MaterialButton) button).setIconTint(foreground);
    }

    private static int blend(int light, int dark, float shade) {
        return ColorUtils.blendARGB(light, dark, clamp(shade));
    }

    private static int contrasting(int intended, int surface, double minimum) {
        try {
            // Force 100% opacity on surface and intended to prevent IllegalArgumentException in ColorUtils.calculateContrast
            int opaqueSurface = surface | 0xFF000000;
            int opaqueIntended = intended | 0xFF000000;

            if (ColorUtils.calculateContrast(opaqueIntended, opaqueSurface) >= minimum) return intended;

            int toward = ColorUtils.calculateContrast(Color.BLACK, opaqueSurface) >
                    ColorUtils.calculateContrast(Color.WHITE, opaqueSurface) ? Color.BLACK : Color.WHITE;

            for (int step = 1; step <= 12; step++) {
                int result = ColorUtils.blendARGB(intended, toward, step / 12f);
                if (ColorUtils.calculateContrast(result | 0xFF000000, opaqueSurface) >= minimum) return result;
            }
            return toward;
        } catch (Exception e) {
            return intended;
        }
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
