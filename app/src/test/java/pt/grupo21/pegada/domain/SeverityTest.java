package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SeverityTest {

    @Test
    public void niveisPorViagem() {
        assertEquals(Severity.LIMPO, Severity.ofTrip(0));
        assertEquals(Severity.BAIXO, Severity.ofTrip(0.54));
        assertEquals(Severity.MODERADO, Severity.ofTrip(1.53));
        assertEquals(Severity.ALTO, Severity.ofTrip(2.38));
    }

    @Test
    public void niveisPorDia() {
        assertEquals(Severity.LIMPO, Severity.ofDay(0.2));
        assertEquals(Severity.BAIXO, Severity.ofDay(1.2));
        assertEquals(Severity.MODERADO, Severity.ofDay(3.4));
        assertEquals(Severity.ALTO, Severity.ofDay(5));
    }

    @Test
    public void posicaoNaBarraFicaEntre0e1() {
        assertEquals(0f, Severity.position(-1, 6), 0f);
        assertEquals(0.5f, Severity.position(3, 6), 1e-6);
        assertEquals(1f, Severity.position(50, 6), 0f);
    }

    @Test
    public void diaRelativoAMeta() {
        // meta diária de 2 kg: <0,5 limpo, <1,5 baixo, até 2 moderado, acima alto
        assertEquals(Severity.LIMPO, Severity.ofDayWithGoal(0.4, 2.0));
        assertEquals(Severity.BAIXO, Severity.ofDayWithGoal(1.0, 2.0));
        assertEquals(Severity.MODERADO, Severity.ofDayWithGoal(2.0, 2.0));
        assertEquals(Severity.ALTO, Severity.ofDayWithGoal(2.1, 2.0));
    }
}
