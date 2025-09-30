package com.example.proyectobroadcastrecieverjobscheduler;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int JOB_ID = 1;
    private static TextView txtMensaje;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        txtMensaje = findViewById(R.id.txtMensaje);
    }

    private BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            String mensaje = "";

            if (Intent.ACTION_BATTERY_LOW.equals(action)) {
                mensaje = "Batería baja";
            } else if (Intent.ACTION_POWER_CONNECTED.equals(action)) {
                mensaje = "Cargando...";
            } else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {
                mensaje = "Cargador desconectado";
            }

            txtMensaje.setText("Broadcast dinámico: " + mensaje);
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();

            JobInfo jobInfo = getJobInfo(MainActivity.this);
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);

            if (scheduler != null) {
                scheduler.cancel(JOB_ID);
                int result = scheduler.schedule(jobInfo);

                if (result == JobScheduler.RESULT_SUCCESS) {
                    Toast.makeText(context, "Job programado al detectar batería", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Fallo al programar el job", Toast.LENGTH_SHORT).show();
                }
            }
        }
    };

    public static JobInfo getJobInfo(MainActivity mainActivity) {
        ComponentName componentName = new ComponentName(mainActivity, BatteryJobService.class);
        return new JobInfo.Builder(JOB_ID, componentName)
                .setMinimumLatency(2000)
                .setOverrideDeadline(5000)
                .setPersisted(false)
                .build();
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_LOW);
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        registerReceiver(batteryReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(batteryReceiver);
    }
}