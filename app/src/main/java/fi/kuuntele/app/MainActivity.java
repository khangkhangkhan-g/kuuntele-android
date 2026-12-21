package fi.kuuntele.app;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

/**
 * Shows the Kuuntele web page from assets and gives it Android's own
 * text-to-speech engine, because Android WebView has no speechSynthesis.
 * The page talks to it through window.AndroidTTS.
 */
public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ready = false;
    private volatile boolean finnish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "AndroidTTS");

        tts = new TextToSpeech(this, this);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) {
            js("window.__ttsReady && window.__ttsReady(false)");
            return;
        }
        int r = tts.setLanguage(new Locale("fi", "FI"));
        finnish = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { js("window.__ttsStart && window.__ttsStart()"); }
            @Override public void onDone(String id) { js("window.__ttsEnd && window.__ttsEnd()"); }
            @Override public void onError(String id) { js("window.__ttsEnd && window.__ttsEnd()"); }
        });
        ready = true;
        js("window.__ttsReady && window.__ttsReady(" + finnish + ")");
    }

    private void js(final String code) {
        if (web != null) web.post(() -> web.evaluateJavascript(code, null));
    }

    private class Bridge {
        @JavascriptInterface public boolean isReady() { return ready; }
        @JavascriptInterface public boolean hasFinnish() { return finnish; }

        @JavascriptInterface
        public void speak(String text, float rate) {
            if (!ready || text == null) return;
            tts.setSpeechRate(rate);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "u" + System.nanoTime());
        }

        @JavascriptInterface
        public void stop() { if (ready) tts.stop(); }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
