package com.banglapro.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.HapticFeedbackConstants;
import android.view.inputmethod.InputConnection;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Toast;

public class BanglaKeyboardService extends InputMethodService {
    private int page = 0; // 0 Bangla, 1 English, 2 vowels, 3 numbers/symbols
    private boolean emojiOpen = false;
    private boolean settingsOpen = false;
    private int heightPercent = 34, fontSize = 21, spacing = 2;
    private boolean dark = true, vibration = false;
    private LinearLayout root;
    private float downX, downY;
    private int bgColor() { return dark ? Color.rgb(25,27,33) : Color.rgb(235,238,244); }
    private int keyColor() { return dark ? Color.rgb(58,62,72) : Color.WHITE; }
    private int textColor() { return dark ? Color.WHITE : Color.rgb(25,28,35); }
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    private final String[][][] layouts = {
        {
            {"ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"},
            {"ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ","ন"},
            {"প","ফ","ব","ভ","ম","য","র","ল","শ","ষ"},
            {"স","হ","ড়","ঢ়","য়","ৎ","ং","ঃ","ঁ","্"}
        },
        {
            {"q","w","e","r","t","y","u","i","o","p"},
            {"a","s","d","f","g","h","j","k","l"},
            {"z","x","c","v","b","n","m"}
        },
        {
            {"অ","আ","ই","ঈ","উ","ঊ","ঋ","এ","ঐ"},
            {"া","ি","ী","ু","ূ","ৃ","ে","ৈ","ো"},
            {"ৌ","ং","ঃ","ঁ","্","ৎ","ৗ"}
        },
        {
            {"1","2","3","4","5","6","7","8","9","0"},
            {"@","#","$","%","&","-","+","(",")","/"},
            {"*","\"","'",":",";","!","?","৳","।"}
        }
    };
    @Override public View onCreateInputView() {
        loadPrefs();
        return build();
    }
    private void loadPrefs() {
        SharedPreferences p = getSharedPreferences("bp_settings", MODE_PRIVATE);
        heightPercent = p.getInt("height",34);
        fontSize = p.getInt("font",21);
        spacing = p.getInt("spacing",2);
        dark = p.getBoolean("dark",true);
        vibration = p.getBoolean("vibration",false);
    }
    private void savePrefs() {
        getSharedPreferences("bp_settings", MODE_PRIVATE).edit()
            .putInt("height",heightPercent).putInt("font",fontSize)
            .putInt("spacing",spacing).putBoolean("dark",dark)
            .putBoolean("vibration",vibration).apply();
    }
    private View build() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(4),dp(4),dp(4),dp(4));
        root.setBackgroundColor(bgColor());
        int sh = getResources().getDisplayMetrics().heightPixels;
        root.setLayoutParams(new LinearLayout.LayoutParams(-1, sh * heightPercent / 100));
        root.setOnTouchListener((v,e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { downX=e.getX(); downY=e.getY(); }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                float dx=e.getX()-downX, dy=e.getY()-downY;
                if (Math.abs(dx)>dp(85) && Math.abs(dx)>Math.abs(dy)*1.3f) {
                    page=(page+(dx<0?1:3))%4; emojiOpen=false; settingsOpen=false;
                    setInputView(build()); return true;
                }
            }
            return false;
        });
        if (settingsOpen) { buildSettings(); return root; }
        buildToolbar();
        if (emojiOpen) buildEmoji();
        else buildKeys();
        return root;
    }
    private void buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = text("Bangla Pro • " + new String[]{"বাংলা","English","স্বর/কার","123"}[page],17);
        bar.addView(label,new LinearLayout.LayoutParams(0,dp(38),1));
        tool(bar,"😊",()->{emojiOpen=!emojiOpen;setInputView(build());});
        tool(bar,"📋",this::pasteClipboard);
        tool(bar,"⚙",()->{settingsOpen=true;setInputView(build());});
        root.addView(bar,new LinearLayout.LayoutParams(-1,dp(40)));
    }
    private void buildKeys() {
        // Number row remains available above the main layout.
        LinearLayout nums = new LinearLayout(this);
        nums.setGravity(Gravity.CENTER);
        for(String n:new String[]{"১","২","৩","৪","৫","৬","৭","৮","৯","০"})
            key(nums,n,1,()->type(n));
        root.addView(nums,new LinearLayout.LayoutParams(-1,0,0.72f));
        for(String[] row:layouts[page]) {
            LinearLayout line=new LinearLayout(this); line.setGravity(Gravity.CENTER);
            for(String s:row) key(line,s,1,()->type(s));
            root.addView(line,new LinearLayout.LayoutParams(-1,0,1));
        }
        LinearLayout bottom=new LinearLayout(this); bottom.setGravity(Gravity.CENTER);
        key(bottom,"?123",1,()->{page=3;setInputView(build());});
        key(bottom,"🌐",1,()->{page=(page+1)%4;setInputView(build());});
        key(bottom,"Space",3,()->type(" "));
        key(bottom,"⌫",1,this::backspace);
        key(bottom,"↵",1,()->type("\n"));
        root.addView(bottom,new LinearLayout.LayoutParams(-1,dp(47)));
    }
    private void buildEmoji() {
        String[] emojis={"😀","😁","😂","🤣","😊","😍","🥰","😘","😎","😭","🙏","👍","❤️","🔥","🎉","😢","👏","💯","🌹","🙂","😉","🤔","😴","🙌","💙","✨","🤝","😡","🤗","😇"};
        LinearLayout row=null;
        for(int i=0;i<emojis.length;i++){
            if(i%6==0){row=new LinearLayout(this);root.addView(row,new LinearLayout.LayoutParams(-1,0,1));}
            String e=emojis[i]; key(row,e,1,()->type(e));
        }
        TextView back=text("ABC  •  Back to keyboard",16);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(v->{emojiOpen=false;setInputView(build());});
        root.addView(back,new LinearLayout.LayoutParams(-1,dp(40)));
    }
    private void buildSettings() {
        TextView heading=text("Keyboard Settings",20); heading.setGravity(Gravity.CENTER);
        root.addView(heading,new LinearLayout.LayoutParams(-1,dp(42)));
        ScrollView scroll=new ScrollView(this);
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(panel);
        setting(panel,"Height (%)",25,60,heightPercent,v->{heightPercent=v;savePrefs();});
        setting(panel,"Font Size",14,30,fontSize,v->{fontSize=v;savePrefs();});
        setting(panel,"Key Spacing",0,8,spacing,v->{spacing=v;savePrefs();});
        option(panel,"Dark / Light: "+(dark?"Dark":"Light"),()->{dark=!dark;savePrefs();});
        option(panel,"Vibration: "+(vibration?"On":"Off"),()->{vibration=!vibration;savePrefs();});
        option(panel,"Save & Return",()->{settingsOpen=false;setInputView(build());});
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    }
    private interface Change { void update(int n); }
    private void setting(LinearLayout p,String name,int min,int max,int value,Change c) {
        TextView t=text(name+": "+value,15);p.addView(t);
        SeekBar s=new SeekBar(this);s.setMax(max-min);s.setProgress(value-min);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int n,boolean user){int v=n+min;t.setText(name+": "+v);if(user)c.update(v);}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){savePrefs();}
        });p.addView(s);
    }
    private void option(LinearLayout p,String label,Runnable r) {
        TextView t=text(label,16);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(10),0,dp(10));
        t.setBackground(round(keyColor()));t.setOnClickListener(v->r.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(45));lp.setMargins(0,dp(3),0,dp(3));p.addView(t,lp);
    }
    private TextView text(String s,int size) {
        TextView t=new TextView(this);t.setText(s);t.setTextColor(textColor());t.setTextSize(size);t.setGravity(Gravity.CENTER_VERTICAL);return t;
    }
    private GradientDrawable round(int color) {
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(8));return d;
    }
    private void tool(LinearLayout p,String s,Runnable r) { key(p,s,1,r); }
    private void key(LinearLayout p,String s,int weight,Runnable action) {
        TextView t=text(s,(s.length()>5?14:fontSize));t.setTypeface(Typeface.DEFAULT_BOLD);t.setGravity(Gravity.CENTER);t.setBackground(round(s.equals("↵")?0xffffbb22:keyColor()));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,weight);
        lp.setMargins(dp(spacing),dp(spacing),dp(spacing),dp(spacing));p.addView(t,lp);
        t.setOnClickListener(v->{if(vibration)t.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);action.run();});
    }
    private void type(String s) { InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(s,1); }
    private void backspace() { InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0); }
    private void pasteClipboard() {
        ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        if(cm!=null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount()>0) {
            CharSequence s=cm.getPrimaryClip().getItemAt(0).coerceToText(this);if(s!=null)type(s.toString());
        } else Toast.makeText(this,"Clipboard is empty",Toast.LENGTH_SHORT).show();
    }
}
