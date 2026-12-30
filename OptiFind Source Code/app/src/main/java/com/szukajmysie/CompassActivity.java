package com.szukajmysie;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Surface;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * Modern Operational Compass module matching OptiFind theme and adaptive light controls.
 */
public class CompassActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor rotationVectorSensor;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private ImageView ivCompassArrow;
    private TextView tvCompassHeading;
    private TextView tvCompassDirection;
    private TextView tvCompassStatus;
    private TextView tvLightStatus;
    private Button btnToggleTheme;
    private Button btnAutoTheme;

    private AdaptiveThemeController themeController;

    private final float[] gravity = new float[3];
    private final float[] geomagnetic = new float[3];
    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    private float currentAzimuth = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass);

        setTitle("Kompas Operacyjny - OptiFind");

        ivCompassArrow = findViewById(R.id.ivCompassArrow);
        tvCompassHeading = findViewById(R.id.tvCompassHeading);
        tvCompassDirection = findViewById(R.id.tvCompassDirection);
        tvCompassStatus = findViewById(R.id.tvCompassStatus);
        tvLightStatus = findViewById(R.id.tvLightStatus);
        btnToggleTheme = findViewById(R.id.btnToggleTheme);
        btnAutoTheme = findViewById(R.id.btnAutoTheme);

        themeController = new AdaptiveThemeController(this, findViewById(R.id.compassRoot));
        if (tvLightStatus != null) themeController.bindSensorStatus(tvLightStatus);
        if (btnAutoTheme != null) themeController.bindAutoButton(btnAutoTheme);

        if (btnToggleTheme != null) {
            btnToggleTheme.setOnClickListener(v -> {
                themeController.toggleManualTheme();
                Toast.makeText(this, "Motyw ręczny (czujnik automatyczny wyłączony)", Toast.LENGTH_SHORT).show();
            });
        }
        if (btnAutoTheme != null) {
            btnAutoTheme.setOnClickListener(v -> {
                themeController.toggleAutoMode();
                Toast.makeText(this, themeController.isAutoEnabled() ?
                        "Automatyczny motyw włączony" : "Automatyczny motyw wyłączony", Toast.LENGTH_SHORT).show();
            });
        }

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
            if (rotationVectorSensor == null) {
                accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            }
        }

        if (rotationVectorSensor == null && (accelerometer == null || magnetometer == null)) {
            if (tvCompassStatus != null) {
                tvCompassStatus.setText("Czujnik kompasu niedostępny na tym urządzeniu");
            }
        } else {
            if (tvCompassStatus != null) {
                tvCompassStatus.setText(rotationVectorSensor != null ?
                        "Czujnik: Wektor Rotacji (Wysoka dokładność)" :
                        "Czujnik: Magnetometr / Akcelerometr");
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (themeController != null) themeController.onResume();
        if (sensorManager != null) {
            if (rotationVectorSensor != null) {
                sensorManager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI);
            } else {
                if (accelerometer != null) {
                    sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
                }
                if (magnetometer != null) {
                    sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
                }
            }
        }
    }

    @Override
    protected void onPause() {
        if (themeController != null) themeController.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (themeController != null) themeController.close();
        super.onDestroy();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            float[] rotationMatrix = new float[9];
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values);
            updateOrientation(rotationMatrix);
        } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravity, 0, event.values.length);
            hasGravity = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomagnetic, 0, event.values.length);
            hasGeomagnetic = true;
        }

        if (hasGravity && hasGeomagnetic) {
            float[] r = new float[9];
            float[] i = new float[9];
            if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                updateOrientation(r);
            }
        }
    }

    private void updateOrientation(float[] rotationMatrix) {
        float[] remappedMatrix = new float[9];
        int axisX = SensorManager.AXIS_X;
        int axisY = SensorManager.AXIS_Y;

        int rotation = getWindowManager().getDefaultDisplay().getRotation();
        if (rotation == Surface.ROTATION_90) {
            axisX = SensorManager.AXIS_Y;
            axisY = SensorManager.AXIS_MINUS_X;
        } else if (rotation == Surface.ROTATION_180) {
            axisX = SensorManager.AXIS_MINUS_X;
            axisY = SensorManager.AXIS_MINUS_Y;
        } else if (rotation == Surface.ROTATION_270) {
            axisX = SensorManager.AXIS_MINUS_Y;
            axisY = SensorManager.AXIS_X;
        }

        SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix);

        float[] orientation = new float[3];
        SensorManager.getOrientation(remappedMatrix, orientation);

        float azimuthInDegrees = (float) (Math.toDegrees(orientation[0]) + 360) % 360;

        // Smooth rotation easing
        float azimuthDelta = azimuthInDegrees - currentAzimuth;
        if (azimuthDelta > 180) azimuthDelta -= 360;
        if (azimuthDelta < -180) azimuthDelta += 360;
        currentAzimuth = (currentAzimuth + azimuthDelta * 0.2f + 360) % 360;

        int heading = Math.round(currentAzimuth) % 360;
        String directionStr = getCardinalDirection(heading);

        if (tvCompassHeading != null) {
            tvCompassHeading.setText(String.format(Locale.getDefault(), "Azymut: %d°", heading));
        }

        if (tvCompassDirection != null) {
            tvCompassDirection.setText(String.format(Locale.getDefault(), "Kierunek: %s", directionStr));
        }

        if (ivCompassArrow != null) {
            ivCompassArrow.setRotation(-currentAzimuth);
        }
    }

    private String getCardinalDirection(int degrees) {
        if (degrees >= 337.5 || degrees < 22.5) return "Północ (N)";
        if (degrees >= 22.5 && degrees < 67.5) return "Północny Wschód (NE)";
        if (degrees >= 67.5 && degrees < 112.5) return "Wschód (E)";
        if (degrees >= 112.5 && degrees < 157.5) return "Południowy Wschód (SE)";
        if (degrees >= 157.5 && degrees < 202.5) return "Południe (S)";
        if (degrees >= 202.5 && degrees < 247.5) return "Południowy Zachód (SW)";
        if (degrees >= 247.5 && degrees < 292.5) return "Zachód (W)";
        return "Północny Zachód (NW)";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}