package com.hangulwrite.app;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/** Membacakan karakter/pelafalan Korea menggunakan mesin Text-to-Speech Android. */
public class KoreanVoice {
    private TextToSpeech tts;
    private boolean siap = false;

    public KoreanVoice(Context context) {
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.KOREAN);
                siap = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
                tts.setSpeechRate(0.82f);
                tts.setPitch(1.0f);
            }
        });
    }

    public void ucapkan(String teks) {
        if (tts != null && siap && teks != null && !teks.trim().isEmpty()) {
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "hangulwrite_pronunciation");
        }
    }

    public void tutup() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}
