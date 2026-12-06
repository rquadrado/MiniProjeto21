package pt.grupo21.pegada.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import pt.grupo21.pegada.R;

/** A escala de emissões (verde → vermelho) com um marcador na posição do valor (0 a 1). */
public class GradientBarView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private final float barHeight;
    private final float knobRadius;
    private final Paint goalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float position = 0f;
    /** Posição do traço da meta (0 a 1), ou negativo para não o desenhar. */
    private float goalPosition = -1f;
    private boolean showMarker = true;

    public GradientBarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;
        barHeight = 8 * d;
        knobRadius = 8 * d;
        knobPaint.setColor(ContextCompat.getColor(context, R.color.text));
        knobRing.setStyle(Paint.Style.STROKE);
        knobRing.setStrokeWidth(3 * d);
        knobRing.setColor(ContextCompat.getColor(context, R.color.surface));
        goalPaint.setColor(ContextCompat.getColor(context, R.color.text));
        goalPaint.setStrokeWidth(2.5f * d);
    }

    public void setGoalPosition(float goal) {
        goalPosition = goal;
        invalidate();
    }

    public void setPosition(float position) {
        this.position = Math.max(0f, Math.min(1f, position));
        invalidate();
    }

    public void setShowMarker(boolean show) {
        showMarker = show;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int h = (int) (getResources().getDisplayMetrics().density * 22);
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        Context c = getContext();
        barPaint.setShader(new LinearGradient(knobRadius, 0, w - knobRadius, 0,
                new int[]{
                        ContextCompat.getColor(c, R.color.sev_limpo),
                        ContextCompat.getColor(c, R.color.sev_baixo),
                        ContextCompat.getColor(c, R.color.sev_moderado),
                        ContextCompat.getColor(c, R.color.sev_alto)},
                null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cy = getHeight() / 2f;
        float inset = showMarker ? knobRadius : 0;
        bar.set(inset, cy - barHeight / 2, getWidth() - inset, cy + barHeight / 2);
        canvas.drawRoundRect(bar, barHeight / 2, barHeight / 2, barPaint);
        if (goalPosition >= 0) {
            float gx = knobRadius + Math.min(1f, goalPosition) * (getWidth() - 2 * knobRadius);
            canvas.drawLine(gx, cy - barHeight, gx, cy + barHeight, goalPaint);
        }
        if (showMarker) {
            float x = knobRadius + position * (getWidth() - 2 * knobRadius);
            canvas.drawCircle(x, cy, knobRadius, knobPaint);
            canvas.drawCircle(x, cy, knobRadius, knobRing);
        }
    }
}
