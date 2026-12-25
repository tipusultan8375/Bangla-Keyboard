package com.banglapro.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 48, 32, 32);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("Bangla Pro Keyboard");
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView info = new TextView(this);
        info.setText("\n১. Enable Keyboard চাপুন।\n২. Bangla Pro Keyboard চালু করুন।\n৩. Select Keyboard চাপুন এবং Bangla Pro নির্বাচন করুন।");
        info.setTextSize(17);
        box.addView(info);
        Button enable = new Button(this);
        enable.setText("Enable Keyboard");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        box.addView(enable);
        Button choose = new Button(this);
        choose.setText("Select Keyboard");
        choose.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        box.addView(choose);
        setContentView(box);
    }
}
