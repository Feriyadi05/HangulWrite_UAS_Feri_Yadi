package com.hangulwrite.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.mlkit.vision.digitalink.Ink;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {

    // Satu titik sentuhan: posisi dan waktu
    private static class Titik {
        final float x, y;
        final long t;

        Titik(float x, float y, long t) {
            this.x = x;
            this.y = y;
            this.t = t;
        }
    }

    private final List<List<Titik>> goresan = new ArrayList<>();
    private List<Titik> goresanSaatIni;

    private final Paint paintTulis = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintPanduan = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintGaris = new Paint(Paint.ANTI_ALIAS_FLAG);

    private String karakterPanduan = "";
    private boolean panduanTampil = true;

    public DrawingView(Context context) {
        super(context);
        init();
    }

    public DrawingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintTulis.setColor(ContextCompat.getColor(getContext(), R.color.hangul_dark));
        paintTulis.setStyle(Paint.Style.STROKE);
        paintTulis.setStrokeWidth(18f);
        paintTulis.setStrokeCap(Paint.Cap.ROUND);
        paintTulis.setStrokeJoin(Paint.Join.ROUND);

        paintPanduan.setColor(0xFFDDE5DF);
        paintPanduan.setTextAlign(Paint.Align.CENTER);
        paintPanduan.setFakeBoldText(true);

        paintGaris.setColor(0xFFE3E8E3);
        paintGaris.setStyle(Paint.Style.STROKE);
        paintGaris.setStrokeWidth(2f);
    }

    public void setKarakterPanduan(String karakter) {
        this.karakterPanduan = karakter;
        invalidate();
    }

    public void setPanduanTampil(boolean tampil) {
        this.panduanTampil = tampil;
        invalidate();
    }

    public boolean isPanduanTampil() {
        return panduanTampil;
    }

    public boolean adaGoresan() {
        return !goresan.isEmpty();
    }

    public void hapus() {
        goresan.clear();
        goresanSaatIni = null;
        invalidate();
    }

    // Mengubah rekaman coretan menjadi Ink untuk dikirim ke ML Kit
    public Ink buatInk() {
        Ink.Builder inkBuilder = Ink.builder();
        for (List<Titik> g : goresan) {
            Ink.Stroke.Builder strokeBuilder = Ink.Stroke.builder();
            for (Titik p : g) {
                strokeBuilder.addPoint(Ink.Point.create(p.x, p.y, p.t));
            }
            inkBuilder.addStroke(strokeBuilder.build());
        }
        return inkBuilder.build();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        // Garis bantu silang di tengah
        canvas.drawLine(w / 2f, 0, w / 2f, h, paintGaris);
        canvas.drawLine(0, h / 2f, w, h / 2f, paintGaris);

        // Karakter panduan berwarna pudar
        if (panduanTampil && !karakterPanduan.isEmpty()) {
            paintPanduan.setTextSize(h * 0.7f);
            Rect batas = new Rect();
            paintPanduan.getTextBounds(karakterPanduan, 0, karakterPanduan.length(), batas);
            float y = h / 2f - batas.exactCenterY();
            canvas.drawText(karakterPanduan, w / 2f, y, paintPanduan);
        }

        // Goresan pengguna
        for (List<Titik> g : goresan) {
            if (g.size() == 1) {
                canvas.drawPoint(g.get(0).x, g.get(0).y, paintTulis);
                continue;
            }
            Path path = new Path();
            path.moveTo(g.get(0).x, g.get(0).y);
            for (int i = 1; i < g.size(); i++) {
                path.lineTo(g.get(i).x, g.get(i).y);
            }
            canvas.drawPath(path, paintTulis);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        long t = event.getEventTime();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Cegah ScrollView menggulir saat pengguna menulis
                getParent().requestDisallowInterceptTouchEvent(true);
                goresanSaatIni = new ArrayList<>();
                goresanSaatIni.add(new Titik(x, y, t));
                goresan.add(goresanSaatIni);
                break;
            case MotionEvent.ACTION_MOVE:
                if (goresanSaatIni != null) {
                    goresanSaatIni.add(new Titik(x, y, t));
                }
                break;
            case MotionEvent.ACTION_UP:
                if (goresanSaatIni != null) {
                    goresanSaatIni.add(new Titik(x, y, t));
                }
                goresanSaatIni = null;
                performClick();
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}