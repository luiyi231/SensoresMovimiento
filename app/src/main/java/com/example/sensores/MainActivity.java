package com.example.sensores;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor acelerometro, giroscopio, magnetometro;

    private TextView txtAcelX, txtAcelY, txtAcelZ, txtEstadoAcel;
    private TextView txtGiroX, txtGiroY, txtGiroZ, txtEstadoGiro;
    private TextView txtMagX, txtMagY, txtMagZ, txtGradosMag, txtDireccionMag;

    private float[] datosAcel = new float[3];
    private float[] datosMag = new float[3];
    private float[] matrizRot = new float[9];
    private float[] orientacion = new float[3];

    private boolean hasAcel = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        magnetometro = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        // Acelerómetro
        txtAcelX = findViewById(R.id.txtAcelX);
        txtAcelY = findViewById(R.id.txtAcelY);
        txtAcelZ = findViewById(R.id.txtAcelZ);
        txtEstadoAcel = findViewById(R.id.txtEstadoAcel);

        // Giroscopio
        txtGiroX = findViewById(R.id.txtGiroX);
        txtGiroY = findViewById(R.id.txtGiroY);
        txtGiroZ = findViewById(R.id.txtGiroZ);
        txtEstadoGiro = findViewById(R.id.txtEstadoGiro);

        txtMagX = findViewById(R.id.txtMagX);
        txtMagY = findViewById(R.id.txtMagY);
        txtMagZ = findViewById(R.id.txtMagZ);
        txtGradosMag = findViewById(R.id.txtGradosMag);
        txtDireccionMag = findViewById(R.id.txtDireccionMag);

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null)
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        if (giroscopio != null)
            sensorManager.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_UI);
        if (magnetometro != null)
            sensorManager.registerListener(this, magnetometro, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null) return;

        int type = event.sensor.getType();

        if (type == Sensor.TYPE_ACCELEROMETER) {
            datosAcel = event.values.clone();
            hasAcel = true;

            txtAcelX.setText("X: " + String.format("%.2f", datosAcel[0]));
            txtAcelY.setText("Y: " + String.format("%.2f", datosAcel[1]));
            txtAcelZ.setText("Z: " + String.format("%.2f", datosAcel[2]));

            // Estado del acelerómetro (magnitud)
            double mag = Math.sqrt(datosAcel[0]*datosAcel[0] + datosAcel[1]*datosAcel[1] + datosAcel[2]*datosAcel[2]);
            // en reposo ~9.8, pero aquí usamos umbrales relativos a variaciones
            if (mag > 14.0) {
                txtEstadoAcel.setText("Vibración fuerte");
            } else if (mag > 11.0) {
                txtEstadoAcel.setText("En movimiento");
            } else {
                txtEstadoAcel.setText("Estable");
            }
        }

        if (type == Sensor.TYPE_GYROSCOPE) {
            float gx = event.values[0];
            float gy = event.values[1];
            float gz = event.values[2];

            txtGiroX.setText("X: " + String.format("%.3f", gx));
            txtGiroY.setText("Y: " + String.format("%.3f", gy));
            txtGiroZ.setText("Z: " + String.format("%.3f", gz));

            double spin = Math.sqrt(gx*gx + gy*gy + gz*gz);
            if (spin > 3.0) {
                txtEstadoGiro.setText("Rotación rápida");
            } else if (spin > 0.5) {
                txtEstadoGiro.setText("Rotación media");
            } else {
                txtEstadoGiro.setText("Sin rotación apreciable");
            }
        }

        if (type == Sensor.TYPE_MAGNETIC_FIELD) {
            datosMag = event.values.clone();

            txtMagX.setText("X: " + String.format("%.2f", datosMag[0]));
            txtMagY.setText("Y: " + String.format("%.2f", datosMag[1]));
            txtMagZ.setText("Z: " + String.format("%.2f", datosMag[2]));

            if (hasAcel && datosAcel != null && datosMag != null) {
                boolean ok = SensorManager.getRotationMatrix(matrizRot, null, datosAcel, datosMag);
                if (ok) {
                    SensorManager.getOrientation(matrizRot, orientacion);
                    float azimut = (float) Math.toDegrees(orientacion[0]);
                    azimut = (azimut + 360) % 360;

                    txtGradosMag.setText("Grados: " + (int) azimut + "°");
                    txtDireccionMag.setText("Dirección: " + getDireccionCardinal(azimut));
                }
            }
        }
    }

    private String getDireccionCardinal(float grados) {
        if (grados >= 350 || grados < 10) return "Norte";
        else if (grados < 80) return "Noreste";
        else if (grados < 100) return "Este";
        else if (grados < 170) return "Sureste";
        else if (grados < 190) return "Sur";
        else if (grados < 260) return "Suroeste";
        else if (grados < 280) return "Oeste";
        else return "Noroeste";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
