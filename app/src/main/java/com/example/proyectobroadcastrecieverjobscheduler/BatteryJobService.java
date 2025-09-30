package com.example.proyectobroadcastrecieverjobscheduler;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BatteryJobService extends JobService {
    private ExecutorService executorService;

    @Override
    public boolean onStartJob(final JobParameters params) {
        executorService = Executors.newSingleThreadExecutor();

        executorService.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(3000); // Simulación de "limpieza"
                } catch (InterruptedException e) {
                    Log.e("BatteryJobService", "Hilo interrumpido", e);
                }

                Handler handler = new Handler(Looper.getMainLooper());
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(BatteryJobService.this, "Job: limpieza automática ejecutada", Toast.LENGTH_SHORT).show();
                    }
                });

                jobFinished(params, false);
            }
        });

        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
