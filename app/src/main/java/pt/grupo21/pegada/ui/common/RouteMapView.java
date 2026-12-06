package pt.grupo21.pegada.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.CornerPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import java.util.Random;

import pt.grupo21.pegada.R;

/**
 * Mapa ILUSTRATIVO do trajeto (ruas em grelha e o percurso na cor das emissões).
 * Na versão final é substituído por um mapa real com o percurso gravado.
 */
public class RouteMapView extends View {

    private final Paint streetPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint avenuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint routePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path route = new Path();
    private final float d;
    private long seed = 1;
    @ColorInt
    private int color;

    public RouteMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        d = getResources().getDisplayMetrics().density;
        color = ContextCompat.getColor(context, R.color.sev_moderado);

        streetPaint.setStyle(Paint.Style.STROKE);
        streetPaint.setStrokeWidth(1.5f * d);
        streetPaint.setColor(ContextCompat.getColor(context, R.color.line));
        avenuePaint.setStyle(Paint.Style.STROKE);
        avenuePaint.setStrokeWidth(5 * d);
        avenuePaint.setColor(ContextCompat.getColor(context, R.color.surface_2));

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(14 * d);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setPathEffect(new CornerPathEffect(14 * d));
        routePaint.setStyle(Paint.Style.STROKE);
        routePaint.setStrokeWidth(5 * d);
        routePaint.setStrokeCap(Paint.Cap.ROUND);
        routePaint.setStrokeJoin(Paint.Join.ROUND);
        routePaint.setPathEffect(new CornerPathEffect(14 * d));

        dotFill.setColor(ContextCompat.getColor(context, R.color.text));
        dotRing.setStyle(Paint.Style.STROKE);
        dotRing.setStrokeWidth(3 * d);
        dotRing.setColor(ContextCompat.getColor(context, R.color.bg));
    }

    /** O mesmo seed desenha sempre o mesmo mapa (usamos o id da viagem). */
    public void setRoute(long seed, @ColorInt int color) {
        this.seed = seed;
        this.color = color;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        Random r = new Random(seed * 7919L + 17);

        // Ruas: grelha irregular, com duas avenidas mais largas.
        for (float y = 18 * d + r.nextInt((int) (20 * d)); y < h; y += 26 * d + r.nextInt((int) (22 * d))) {
            canvas.drawLine(0, y, w, y, streetPaint);
        }
        for (float x = 14 * d + r.nextInt((int) (20 * d)); x < w; x += 30 * d + r.nextInt((int) (26 * d))) {
            canvas.drawLine(x, 0, x, h, streetPaint);
        }
        float avenueY = h * (0.35f + r.nextFloat() * 0.3f);
        canvas.drawLine(0, avenueY, w, avenueY - h * 0.25f, avenuePaint);
        float avenueX = w * (0.3f + r.nextFloat() * 0.4f);
        canvas.drawLine(avenueX, 0, avenueX + w * 0.08f, h, avenuePaint);

        // Percurso em "L" com curvas suaves, da partida (em baixo à esquerda) à chegada.
        float sx = w * 0.14f;
        float sy = h * 0.76f;
        float ex = w * 0.86f;
        float ey = h * 0.24f;
        float x1 = w * (0.3f + r.nextFloat() * 0.2f);
        float y1 = h * (0.4f + r.nextFloat() * 0.2f);
        float x2 = w * (0.58f + r.nextFloat() * 0.18f);
        route.reset();
        route.moveTo(sx, sy);
        route.lineTo(x1, sy);
        route.lineTo(x1, y1);
        route.lineTo(x2, y1);
        route.lineTo(x2, ey);
        route.lineTo(ex, ey);

        glowPaint.setColor(ColorUtils.setAlphaComponent(color, 60));
        routePaint.setColor(color);
        canvas.drawPath(route, glowPaint);
        canvas.drawPath(route, routePaint);

        canvas.drawCircle(sx, sy, 7 * d, dotFill);
        canvas.drawCircle(sx, sy, 7 * d, dotRing);
        dotFill.setColor(color);
        canvas.drawCircle(ex, ey, 9 * d, dotFill);
        canvas.drawCircle(ex, ey, 9 * d, dotRing);
        dotFill.setColor(ContextCompat.getColor(getContext(), R.color.text));
    }
}
