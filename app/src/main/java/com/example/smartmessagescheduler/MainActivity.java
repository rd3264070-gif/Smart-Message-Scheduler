
package com.example.smartmessagescheduler;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.Intent;
import android.provider.ContactsContract;

public class MainActivity extends Activity {

    static {
        System.loadLibrary("native-lib");
    }

    public native boolean validateMessage(String message);
    public native String getAppName();

    private EditText messageBox;
    private TextView status;

    private String platform = "SMS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(30, 40, 30, 30);
        main.setBackgroundColor(Color.rgb(248,250,252));

        TextView title = new TextView(this);
        title.setText(getAppName());
        title.setTextSize(25);
        title.setTextColor(Color.rgb(37,99,235));
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);

        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Schedule Today. Send On Time.");
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(Color.DKGRAY);

        main.addView(subtitle);

        TextView heading = new TextView(this);
        heading.setText("\nSelect Platform");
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
                Toast.makeText(this,
                    app + " selected",
                    Toast.LENGTH_SHORT).show();
            });
        }

        main.addView(buttons);

        Button contact = new Button(this);
        contact.setText("Choose Contact");
        main.addView(contact);

        contact.setOnClickListener(v -> {
            Intent intent = new Intent(
                Intent.ACTION_PICK,
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI
            );
            startActivityForResult(intent, 100);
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

        Button save = new Button(this);
        save.setText("SAVE MESSAGE");
        main.addView(save);

        status = new TextView(this);
        status.setTextColor(Color.rgb(37,99,235));
        status.setGravity(Gravity.CENTER);
        main.addView(status);

        save.setOnClickListener(v -> {

            String message = messageBox.getText()
                .toString();

            if (!validateMessage(message)) {
                status.setText("Please enter a message.");
                return;
            }

            status.setText(
                "Message ready for " + platform
            );
        });

        setContentView(main);
    }
}
