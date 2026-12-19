package com.nova.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.Manifest;
import android.content.pm.PackageManager;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    TextToSpeech tts;
    TextView status;
    final int SPEECH_CODE = 100;
    final int MIC_PERMISSION = 101;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 60, 30, 30);

        TextView title = new TextView(this);
        title.setText("NOVA AI");
        title.setTextSize(32);
        title.setGravity(17);
        layout.addView(title);

        status = new TextView(this);
        status.setText("नमस्ते! मैं NOVA AI हूँ।");
        status.setTextSize(20);
        status.setPadding(10, 40, 10, 40);
        layout.addView(status);

        Button speak = new Button(this);
        speak.setText("🎤 बोलकर आदेश दें");
        layout.addView(speak);

        Button youtube = new Button(this);
        youtube.setText("YouTube खोलें");
        layout.addView(youtube);

        Button whatsapp = new Button(this);
        whatsapp.setText("WhatsApp खोलें");
        layout.addView(whatsapp);

        Button chrome = new Button(this);
        chrome.setText("Chrome खोलें");
        layout.addView(chrome);

        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("hi", "IN"));
            }
        });

        speak.setOnClickListener(v -> listen());

        youtube.setOnClickListener(v ->
            openApp("com.google.android.youtube",
                    "https://youtube.com"));

        whatsapp.setOnClickListener(v ->
            openApp("com.whatsapp",
                    "https://whatsapp.com"));

        chrome.setOnClickListener(v ->
            openApp("com.android.chrome",
                    "https://google.com"));
    }

    void listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO},
                MIC_PERMISSION);
            return;
        }

        try {
            Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN");
            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "NOVA को अपना आदेश बोलें");

            startActivityForResult(intent, SPEECH_CODE);
        } catch (ActivityNotFoundException e) {
            say("फोन में आवाज पहचानने की सुविधा उपलब्ध नहीं है।");
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results);

        if (requestCode == MIC_PERMISSION &&
                results.length > 0 &&
                results[0] == PackageManager.PERMISSION_GRANTED) {
            listen();
        } else {
            say("माइक्रोफोन की अनुमति दें।");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_CODE &&
                resultCode == RESULT_OK && data != null) {
            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                handleCommand(results.get(0));
            }
        }
    }

    void handleCommand(String command) {
        String c = command.toLowerCase(Locale.ROOT);
        status.setText("आपने कहा: " + command);

        if (c.contains("youtube")) {
            openApp("com.google.android.youtube",
                    "https://youtube.com");
        } else if (c.contains("whatsapp")) {
            openApp("com.whatsapp",
                    "https://whatsapp.com");
        } else if (c.contains("chrome")) {
            openApp("com.android.chrome",
                    "https://google.com");
        } else if (c.contains("खोजो") ||
                   c.contains("सर्च") ||
                   c.contains("search")) {
            String query = command
                .replace("खोजो", "")
                .replace("सर्च", "")
                .replace("search", "").trim();

            Intent i = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=" +
                    Uri.encode(query)));
            startActivity(i);
        } else {
            say("यह आदेश अभी मेरे पास उपलब्ध नहीं है।");
        }
    }

    void openApp(String packageName, String webUrl) {
        Intent intent =
            getPackageManager().getLaunchIntentForPackage(packageName);

        if (intent != null) {
            startActivity(intent);
        } else {
            startActivity(new Intent(
                Intent.ACTION_VIEW, Uri.parse(webUrl)));
        }
    }

    void say(String message) {
        status.setText(message);
        if (tts != null) {
            tts.speak(message,
                TextToSpeech.QUEUE_FLUSH, null, "nova");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
