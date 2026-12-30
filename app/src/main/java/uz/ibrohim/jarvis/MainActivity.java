package uz.ibrohim.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.os.BatteryManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView text;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);
        text = new TextView(this);
        text.setTextSize(24);
        text.setText("Salom, janob Ibrohim!");
        box.addView(text);
        add(box, "Gapirish", null);
        add(box, "Soat", "soat");
        add(box, "Batareya", "batareya");
        add(box, "YouTube", "youtube");
        add(box, "Telegram", "telegram");
        setContentView(box);
                tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) {
                text.setText("Ovoz dvigateli ishlamadi");
                return;
            }
            if (tts.setLanguage(new Locale("uz", "UZ")) < 0) {
                turk = true;
                if (tts.setLanguage(new Locale("tr", "TR")) < 0) {
                    text.setText("Turkcha ovozni o‘rnating");
                }
            }
        });
    }

    private void add(LinearLayout box, String name, String command) {
        Button b = new Button(this);
        b.setText(name);
        b.setOnClickListener(v -> {
            if (command == null) listen();
            else run(command);
        });
        box.addView(b);
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ");
        try {
            startActivityForResult(i, 1);
        } catch (Exception e) {
            say("Ovozni tanish topilmadi");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1 || result != RESULT_OK || data == null) return;
        ArrayList<String> words =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty()) run(words.get(0));
    }

    private void run(String command) {
        String c = command.toLowerCase(Locale.ROOT);
        if (c.contains("salom") || c.contains("qale")) {
            say("Va alaykum assalom! Yaxshimisiz, janob Ibrohim?");
        } else if (c.contains("soat")) {
            say("Hozir soat " + new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date()));
        } else if (c.contains("batareya")) {
            BatteryManager m = (BatteryManager) getSystemService(BATTERY_SERVICE);
            say("Batareya " + m.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + " foiz");
        } else if (c.contains("youtube") || c.contains("yutub")) {
            open("com.google.android.youtube");
        } else if (c.contains("telegram")) {
            open("org.telegram.messenger");
        } else {
            say("Tushunmadim: " + command);
        }
    }

    private void open(String app) {
        Intent i = getPackageManager().getLaunchIntentForPackage(app);
        if (i != null) startActivity(i);
        else say("Bu ilova topilmadi");
    }

        private boolean turk = false;

    private void say(String message) {
        text.setText(message);
        String s = message;
        if (turk) {
            s = s.toLowerCase(Locale.ROOT)
                 .replace("sh", "ş").replace("ch", "ç")
                 .replaceAll("o[‘’ʻ']", "ö")
                 .replaceAll("g[‘’ʻ']", "ğ")
                 .replace("j", "c").replace("x", "h").replace("q", "k");
        }
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }
}
