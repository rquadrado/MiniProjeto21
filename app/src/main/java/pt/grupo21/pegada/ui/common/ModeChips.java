package pt.grupo21.pegada.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.TransportMode;

/** Etiquetas de modo de transporte: ícone + nome (+ emissões, na cor da severidade). */
public final class ModeChips {

    private ModeChips() {
    }

    /** "Carro, 1 kg" em âmbar, por exemplo. */
    public static void style(TextView chip, TransportMode mode, double kg, Severity severity) {
        Context c = chip.getContext();
        int color = SeverityStyle.textColor(c, severity);
        chip.setText(c.getString(R.string.mode_kg, SeverityStyle.modeShort(mode), Format.kg(kg)));
        chip.setTextColor(color);
        ViewCompat.setBackgroundTintList(chip, ColorStateList.valueOf(SeverityStyle.chipColor(c, severity)));
        chip.setCompoundDrawablesRelative(SeverityStyle.modeIconDrawable(c, mode, 16, color), null, null, null);
    }

    /** Etiqueta neutra, só com o modo. */
    public static void styleMode(TextView chip, TransportMode mode) {
        Context c = chip.getContext();
        chip.setText(SeverityStyle.modeShort(mode));
        chip.setTextColor(ContextCompat.getColor(c, R.color.text));
        ViewCompat.setBackgroundTintList(chip, ColorStateList.valueOf(ContextCompat.getColor(c, R.color.surface_2)));
        chip.setCompoundDrawablesRelative(SeverityStyle.modeIconDrawable(c, mode, 16,
                ContextCompat.getColor(c, R.color.text_2)), null, null, null);
    }
}
