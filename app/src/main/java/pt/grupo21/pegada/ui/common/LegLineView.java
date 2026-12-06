package pt.grupo21.pegada.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import pt.grupo21.pegada.R;

/** Um troço da "linha do dia": estação de partida, linha na cor das emissões, estação de chegada. */
public class LegLineView extends View {

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stationFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stationRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;

    public LegLineView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        d = getResources().getDisplayMetrics().density;
        linePaint.setStrokeWidth(5 * d);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setColor(ContextCompat.getColor(context, R.color.sev_limpo));
        stationFill.setColor(ContextCompat.getColor(context, R.color.bg));
        stationRing.setStyle(Paint.Style.STROKE);
        stationRing.setStrokeWidth(2.5f * d);
        stationRing.setColor(ContextCompat.getColor(context, R.color.text));
    }

    public void setLineColor(@ColorInt int color) {
        linePaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float top = 13 * d;
        float bottom = getHeight() - 13 * d;
        canvas.drawLine(cx, top, cx, bottom, linePaint);
        float r = 6 * d;
        canvas.drawCircle(cx, top, r, stationFill);
        canvas.drawCircle(cx, top, r, stationRing);
        canvas.drawCircle(cx, bottom, r, stationFill);
        canvas.drawCircle(cx, bottom, r, stationRing);
    }
}
