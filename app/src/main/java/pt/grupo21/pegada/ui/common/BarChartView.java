package pt.grupo21.pegada.ui.common;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.domain.Severity;

/**
 * Gráfico de barras com a linha da meta. Cada barra tem a cor da sua severidade;
 * o dia de hoje fica destacado e os dias que ainda não chegaram aparecem vazios.
 */
public class BarChartView extends View {

    public interface SeverityRule {
        Severity of(double value);
    }

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint futurePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint goalLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path goalPath = new Path();
    private final float d;
    private final int textColor;
    private final int mutedColor;

    private double[] values = new double[0];
    private String[] labels = new String[0];
    private double goal;
    private int todayIndex = -1;
    private int futureFrom = Integer.MAX_VALUE;
    private SeverityRule rule = v -> Severity.LIMPO;
    private float grow = 1f;
    private ValueAnimator animator;

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        d = getResources().getDisplayMetrics().density;
        textColor = ContextCompat.getColor(context, R.color.text);
        mutedColor = ContextCompat.getColor(context, R.color.text_3);

        futurePaint.setStyle(Paint.Style.STROKE);
        futurePaint.setStrokeWidth(1.5f * d);
        futurePaint.setColor(ContextCompat.getColor(context, R.color.outline));
        goalPaint.setStyle(Paint.Style.STROKE);
        goalPaint.setStrokeWidth(1.5f * d);
        goalPaint.setColor(ContextCompat.getColor(context, R.color.text_2));
        goalPaint.setPathEffect(new DashPathEffect(new float[]{6 * d, 5 * d}, 0));
        axisPaint.setStrokeWidth(d);
        axisPaint.setColor(ContextCompat.getColor(context, R.color.line));
        labelPaint.setTextSize(11 * d);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        goalLabelPaint.setTextSize(11 * d);
        goalLabelPaint.setTextAlign(Paint.Align.RIGHT);
        goalLabelPaint.setColor(ContextCompat.getColor(context, R.color.text_2));
    }

    /**
     * @param goal       valor da meta (desenhada como linha tracejada)
     * @param todayIndex índice da barra de hoje (-1 se não houver)
     * @param futureFrom a partir deste índice os dias ainda não chegaram
     */
    public void setData(double[] values, String[] labels, double goal, int todayIndex, int futureFrom,
                        SeverityRule rule) {
        this.values = values;
        this.labels = labels;
        this.goal = goal;
        this.todayIndex = todayIndex;
        this.futureFrom = futureFrom;
        this.rule = rule;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(700);
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.addUpdateListener(a -> {
            grow = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec),
                resolveSize((int) (190 * d), heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = values.length;
        if (n == 0) return;
        float labelSpace = 22 * d;
        float chartTop = 18 * d;
        float chartBottom = getHeight() - labelSpace;
        float chartHeight = chartBottom - chartTop;

        double max = Math.max(goal * 1.2, 0.1);
        for (double v : values) max = Math.max(max, v);

        float slot = getWidth() / (float) n;
        float barWidth = Math.min(slot * 0.58f, 26 * d);
        float radius = Math.min(barWidth / 2f, 6 * d);
        boolean dense = n > 12;

        for (int i = 0; i < n; i++) {
            float cx = slot * i + slot / 2f;
            float left = cx - barWidth / 2f;
            float right = cx + barWidth / 2f;
            if (i >= futureFrom) {
                rect.set(left, chartBottom - 6 * d, right, chartBottom);
                canvas.drawRoundRect(rect, radius, radius, futurePaint);
            } else if (values[i] > 0) {
                float h = (float) (values[i] / max) * chartHeight * grow;
                h = Math.max(h, 3 * d);
                rect.set(left, chartBottom - h, right, chartBottom);
                barPaint.setColor(SeverityStyle.color(getContext(), rule.of(values[i])));
                canvas.drawRoundRect(rect, radius, radius, barPaint);
                canvas.drawRect(left, Math.max(rect.top, chartBottom - radius), right, chartBottom, barPaint);
            }
            if (i < labels.length && labels[i] != null) {
                boolean today = i == todayIndex;
                labelPaint.setColor(today ? textColor : mutedColor);
                labelPaint.setTypeface(today ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                canvas.drawText(labels[i], cx, getHeight() - 5 * d, labelPaint);
            } else if (dense && i == todayIndex) {
                labelPaint.setColor(textColor);
                canvas.drawText("•", cx, getHeight() - 5 * d, labelPaint);
            }
        }

        canvas.drawLine(0, chartBottom, getWidth(), chartBottom, axisPaint);
        if (goal > 0) {
            float gy = chartBottom - (float) (goal / max) * chartHeight;
            goalPath.reset();
            goalPath.moveTo(0, gy);
            goalPath.lineTo(getWidth(), gy);
            canvas.drawPath(goalPath, goalPaint);
            canvas.drawText(getContext().getString(R.string.chart_goal), getWidth(), gy - 5 * d, goalLabelPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }
}
