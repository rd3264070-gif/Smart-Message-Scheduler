
package com.example.smartmessagescheduler;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.ContactsContract;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    static {
        System.loadLibrary("native-lib");
    }

    public native boolean validateMessage(String message);
    public native String getAppName();

    private EditText recipientBox, messageBox;
    private TextView recipientTitle, status;
    private Button dateButton, timeButton;

    private String platform = "SMS";

    private Calendar scheduledDate = Calendar.getInstance();
    private boolean dateSelected = false;
    private boolean timeSelected = false;
    private boolean pendingSchedule = false;

    private static final int SMS_PERMISSION_CODE = 101;
    private static final int CONTACT_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(30, 30, 30, 30);
        main.setBackgroundColor(Color.rgb(248, 250, 252));

        scroll.addView(main);

        TextView title = new TextView(this);
        title.setText(getAppName());
        title.setTextSize(25);
        title.setTextColor(Color.rgb(37, 99, 235));
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Schedule Today. Send On Time.");
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(Color.DKGRAY);
        main.addView(subtitle);

        TextView heading = new TextView(this);
        heading.setText("\nSelect Application");
        heading.setTextSize(18);
        main.addView(heading);

        LinearLayout buttons = new LinearLayout(this);

        String[] apps = {"SMS", "WhatsApp", "Instagram"};

        for (String app : apps) {
            Button button = new Button(this);
            button.setText(app);
            buttons.addView(button);

            button.setOnClickListener(v -> {
                platform = app;
                updateRecipientField();

                Toast.makeText(this,
                        app + " selected",
                        Toast.LENGTH_SHORT).show();
            });
        }

        main.addView(buttons);

        recipientTitle = new TextView(this);
        recipientTitle.setText("\nMobile Number");
        recipientTitle.setTextSize(18);
        main.addView(recipientTitle);

        recipientBox = new EditText(this);
        recipientBox.setHint("Enter mobile number");
        recipientBox.setInputType(InputType.TYPE_CLASS_PHONE);
        main.addView(recipientBox);

        Button contact = new Button(this);
        contact.setText("Choose Contact");
        main.addView(contact);

        contact.setOnClickListener(v -> {
            if (platform.equals("Instagram")) {
                Toast.makeText(this,
                        "Enter Instagram username",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    Intent.ACTION_PICK,
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            );

            startActivityForResult(intent, CONTACT_REQUEST_CODE);
        });

        TextView messageTitle = new TextView(this);
        messageTitle.setText("\nWrite Your Message");
        messageTitle.setTextSize(18);
        main.addView(messageTitle);

        messageBox = new EditText(this);
        messageBox.setHint("Enter your message...");
        messageBox.setMinLines(4);
        messageBox.setGravity(Gravity.TOP);
        main.addView(messageBox);

        TextView scheduleTitle = new TextView(this);
        scheduleTitle.setText("\nSchedule Date");
        scheduleTitle.setTextSize(18);
        main.addView(scheduleTitle);

        dateButton = new Button(this);
        dateButton.setText("Choose Date");
        main.addView(dateButton);

        dateButton.setOnClickListener(v -> chooseDate());

        TextView timeTitle = new TextView(this);
        timeTitle.setText("\nSchedule Time");
        timeTitle.setTextSize(18);
        main.addView(timeTitle);

        timeButton = new Button(this);
        timeButton.setText("Choose Time");
        main.addView(timeButton);

        timeButton.setOnClickListener(v -> chooseTime());

        Button schedule = new Button(this);
        schedule.setText("SCHEDULE MESSAGE");
        main.addView(schedule);

        status = new TextView(this);
        status.setTextColor(Color.rgb(37, 99, 235));
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 20, 0, 10);
        main.addView(status);

        schedule.setOnClickListener(v -> scheduleMessage());

        setContentView(scroll);
    }

    private void updateRecipientField() {

        if (platform.equals("Instagram")) {
            recipientTitle.setText("\nInstagram Username / ID");
            recipientBox.setHint("Enter Instagram username");
            recipientBox.setInputType(
                    InputType.TYPE_CLASS_TEXT
            );
        } else {
            recipientTitle.setText("\nMobile Number");
            recipientBox.setHint("Enter mobile number");
            recipientBox.setInputType(
                    InputType.TYPE_CLASS_PHONE
            );
        }

        recipientBox.setText("");
    }

    private void chooseDate() {

        Calendar now = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    scheduledDate.set(
                            Calendar.YEAR, year
                    );

                    scheduledDate.set(
                            Calendar.MONTH, month
                    );

                    scheduledDate.set(
                            Calendar.DAY_OF_MONTH, day
                    );

                    dateSelected = true;

                    dateButton.setText(
                            day + "/" + (month + 1) + "/" + year
                    );
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(now.getTimeInMillis());
        dialog.show();
    }

    private void chooseTime() {

        Calendar now = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    scheduledDate.set(
                            Calendar.HOUR_OF_DAY, hour
                    );

                    scheduledDate.set(
                            Calendar.MINUTE, minute
                    );

                    scheduledDate.set(Calendar.SECOND, 0);
                    scheduledDate.set(Calendar.MILLISECOND, 0);

                    timeSelected = true;

                    timeButton.setText(
                            String.format("%02d:%02d", hour, minute)
                    );
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    private void scheduleMessage() {

        String recipient = recipientBox.getText().toString().trim();
        String message = messageBox.getText().toString();

        if (recipient.isEmpty()) {
            status.setText("Please enter recipient details.");
            return;
        }

        if (!validateMessage(message)) {
            status.setText("Please enter a message.");
            return;
        }

        if (!dateSelected || !timeSelected) {
            status.setText("Please select date and time.");
            return;
        }

        if (scheduledDate.getTimeInMillis() <=
                System.currentTimeMillis()) {

            status.setText("Please select a future time.");
            return;
        }

        if (!platform.equals("SMS")) {
            status.setText(
                    platform +
                    " cannot be automatically sent by this app. " +
                    "You must send it in the selected app."
            );
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) != PackageManager.PERMISSION_GRANTED) {

            pendingSchedule = true;

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE
            );

            return;
        }

        createSmsSchedule(recipient, message);
    }

    private void createSmsSchedule(
            String phone, String message) {

        long delay = scheduledDate.getTimeInMillis()
                - System.currentTimeMillis();

        Data data = new Data.Builder()
                .putString("phone", phone)
                .putString("message", message)
                .build();

        OneTimeWorkRequest request =
                new OneTimeWorkRequest.Builder(MessageWorker.class)
                        .setInputData(data)
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .build();

        WorkManager.getInstance(this)
                .enqueue(request);

        status.setText(
                "SMS scheduling request created successfully!"
        );

        pendingSchedule = false;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults
        );

        if (requestCode == SMS_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if (pendingSchedule) {
                    createSmsSchedule(
                            recipientBox.getText().toString().trim(),
                            messageBox.getText().toString()
                    );
                }

            } else {
                pendingSchedule = false;
                status.setText("SMS permission was not granted.");
            }
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CONTACT_REQUEST_CODE &&
                resultCode == RESULT_OK &&
                data != null) {

            Cursor cursor = getContentResolver().query(
                    data.getData(),
                    new String[]{
                            ContactsContract.CommonDataKinds.Phone.NUMBER
                    },
                    null,
                    null,
                    null
            );

            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    String number = cursor.getString(0);
                    recipientBox.setText(number);
                }
                cursor.close();
            }
        }
    }
}
