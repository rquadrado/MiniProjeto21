package pt.grupo21.pegada.ui.common;

import android.graphics.Color;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Ecrã inteiro (edge-to-edge) e margens para as barras do sistema. */
public final class Screens {

    private Screens() {
    }

    /** Chamar no onCreate, antes do super.onCreate. Ícones das barras escuros: o tema é claro. */
    public static void edgeToEdge(ComponentActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
    }

    /** Acrescenta ao padding da vista o espaço das barras do sistema (em cima e/ou em baixo). */
    public static void padForSystemBars(View view, boolean top, boolean bottom) {
        final int left = view.getPaddingLeft();
        final int startTop = view.getPaddingTop();
        final int right = view.getPaddingRight();
        final int startBottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(left + bars.left, startTop + (top ? bars.top : 0),
                    right + bars.right, startBottom + (bottom ? bars.bottom : 0));
            return insets;
        });
    }
}
