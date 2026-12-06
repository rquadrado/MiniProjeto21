package pt.grupo21.pegada.ui.common;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.TransportMode;

/** Cores da escala de emissões e ícones dos modos. A cor só é usada para emissões. */
public final class SeverityStyle {

    private SeverityStyle() {
    }

    @ColorInt
    public static int color(Context c, Severity s) {
        switch (s) {
            case LIMPO: return ContextCompat.getColor(c, R.color.sev_limpo);
            case BAIXO: return ContextCompat.getColor(c, R.color.sev_baixo);
            case MODERADO: return ContextCompat.getColor(c, R.color.sev_moderado);
            default: return ContextCompat.getColor(c, R.color.sev_alto);
        }
    }

    /** Versão escura da cor, para texto sobre fundo claro. */
    @ColorInt
    public static int textColor(Context c, Severity s) {
        switch (s) {
            case LIMPO: return ContextCompat.getColor(c, R.color.sev_limpo_text);
            case BAIXO: return ContextCompat.getColor(c, R.color.sev_baixo_text);
            case MODERADO: return ContextCompat.getColor(c, R.color.sev_moderado_text);
            default: return ContextCompat.getColor(c, R.color.sev_alto_text);
        }
    }

    /** Fundo claro das etiquetas ("Moderado", "Alto"…), onde o texto usa {@link #color}. */
    @ColorInt
    public static int chipColor(Context c, Severity s) {
        switch (s) {
            case LIMPO: return ContextCompat.getColor(c, R.color.sev_limpo_bg);
            case BAIXO: return ContextCompat.getColor(c, R.color.sev_baixo_bg);
            case MODERADO: return ContextCompat.getColor(c, R.color.sev_moderado_bg);
            default: return ContextCompat.getColor(c, R.color.sev_alto_bg);
        }
    }

    @DrawableRes
    public static int modeIcon(TransportMode m) {
        switch (m) {
            case A_PE: return R.drawable.ic_walk;
            case OUTRO: return R.drawable.ic_bike;
            case TRANSPORTE_PUBLICO: return R.drawable.ic_transit;
            default: return R.drawable.ic_car;
        }
    }

    /** Nome curto do modo, para etiquetas pequenas. */
    public static String modeShort(TransportMode m) {
        switch (m) {
            case A_PE: return "A pé";
            case OUTRO: return "Bicicleta";
            case TRANSPORTE_PUBLICO: return "Transportes";
            default: return "Carro";
        }
    }

    /** Ícone do modo já pintado e com tamanho, para usar ao lado de texto. */
    @Nullable
    public static Drawable modeIconDrawable(Context c, TransportMode m, int sizeDp, @ColorInt int tint) {
        Drawable d = AppCompatResources.getDrawable(c, modeIcon(m));
        if (d == null) return null;
        d = DrawableCompat.wrap(d.mutate());
        DrawableCompat.setTint(d, tint);
        int px = Math.round(sizeDp * c.getResources().getDisplayMetrics().density);
        d.setBounds(0, 0, px, px);
        return d;
    }
}
