package pt.grupo21.pegada.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import pt.grupo21.pegada.ui.common.Format;

public class FormatTest {

    @Test
    public void quilos() {
        assertEquals("0 g", Format.kg(0));
        assertEquals("45 g", Format.kg(0.045));
        assertEquals("2,8 kg", Format.kg(2.8));
        assertEquals("182 kg", Format.kg(182.4));
    }

    @Test
    public void variacao() {
        assertEquals("▼ 12% face à semana anterior", Format.change(-12.3, "à semana anterior"));
        assertEquals("Ainda sem dados para comparar", Format.change(null, "à semana anterior"));
    }

    @Test
    public void percentagemEPoupanca() {
        assertEquals("80%", Format.percent(0.8));
        assertEquals("−1 kg", Format.saving(1.0));
        assertEquals("0", Format.kgNumber(0));
        assertEquals("1,6", Format.kgNumber(1.56));
    }
}
