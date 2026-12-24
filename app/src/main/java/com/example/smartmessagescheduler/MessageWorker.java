
package com.example.smartmessagescheduler;

import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.ArrayList;

public class MessageWorker extends Worker {

    public MessageWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        String phone = getInputData().getString("phone");
        String message = getInputData().getString("message");

        if (phone == null || message == null ||
                phone.trim().isEmpty() ||
                message.trim().isEmpty()) {
            return Result.failure();
        }

        if (ContextCompat.checkSelfPermission(
                getApplicationContext(),
                android.Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return Result.failure();
        }

        try {
            SmsManager manager =
                    getApplicationContext()
                            .getSystemService(SmsManager.class);

            if (manager == null) {
                return Result.failure();
            }

            ArrayList<String> parts =
                    manager.divideMessage(message);

            if (parts.size() > 1) {
                manager.sendMultipartTextMessage(
                        phone, null, parts, null, null
                );
            } else {
                manager.sendTextMessage(
                        phone, null, message, null, null
                );
            }

            return Result.success();

        } catch (Exception e) {
            return Result.failure();
        }
    }
}
