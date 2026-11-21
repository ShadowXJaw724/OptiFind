package com.szukajmysie.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.Participant;
import com.szukajmysie.service.MapPresenter;

/**
 * Niestandardowy widok mapy renderujący uczestników, punkty stałe oraz siatkę taktyczną.
 */
public class InteractiveMapView extends View {

    private MapPresenter mapPresenter;
    private Paint paintGrid;
    private Paint paintText;
    private Paint paintParticipant;
    private Paint paintFixedPoint;

    public InteractiveMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintGrid = new Paint();
        paintGrid.setColor(0xFFE0E0E0);
        paintGrid.setStrokeWidth(2f);

        paintText = new Paint();
        paintText.setColor(0xFF333333);
        paintText.setTextSize(32f);
        paintText.setAntiAlias(true);

        paintParticipant = new Paint();
        paintParticipant.setAntiAlias(true);

        paintFixedPoint = new Paint();
        paintFixedPoint.setColor(0xFFFF9800); // Pomarańczowy dla punktów stałych
        paintFixedPoint.setStyle(Paint.Style.FILL);
        paintFixedPoint.setAntiAlias(true);
    }

    public void setMapPresenter(MapPresenter presenter) {
        this.mapPresenter = presenter;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Rysowanie siatki taktycznej
        int step = 100;
        for (int x = 0; x < width; x += step) {
            canvas.drawLine(x, 0, x, height, paintGrid);
        }
        for (int y = 0; y < height; y += step) {
            canvas.drawLine(0, y, width, y, paintGrid);
        }

        // Wskaźnik środka operacji
        float centerX = width / 2f;
        float centerY = height / 2f;

        paintGrid.setColor(0xFFB0BEC5);
        canvas.drawCircle(centerX, centerY, 15f, paintGrid);
        canvas.drawText("Centrum Operacji (GPS)", centerX + 20f, centerY + 10f, paintText);
        paintGrid.setColor(0xFFE0E0E0);

        if (mapPresenter == null) {
            canvas.drawText("Brak danych prezentera mapy", 50f, 100f, paintText);
            return;
        }

        // Renderowanie punktów stałych
        for (FixedPoint fp : mapPresenter.getFixedPoints()) {
            float fx = centerX + 150f;
            float fy = centerY - 180f;
            canvas.drawCircle(fx, fy, 18f, paintFixedPoint);
            canvas.drawText("Punkt: " + fp.getLabel(), fx + 25f, fy + 6f, paintText);
        }

        // Renderowanie uczestników
        int index = 0;
        for (Participant p : mapPresenter.getParticipants()) {
            float px = centerX - 200f + (index * 110f);
            float py = centerY + 180f + (index % 2 == 0 ? 60f : -60f);

            paintParticipant.setColor(mapPresenter.resolveIcon(p));
            canvas.drawCircle(px, py, 22f, paintParticipant);

            canvas.drawText(p.getName() + " (" + p.getRole() + ")", px - 50f, py + 45f, paintText);
            index++;
        }
    }
}
