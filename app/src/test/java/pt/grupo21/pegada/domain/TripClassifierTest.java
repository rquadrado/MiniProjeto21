package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TripClassifierTest {

    @Test
    public void lentoComPassosEAPe() {
        assertEquals(TransportMode.A_PE, TripClassifier.classify(0.8, 10, 0, true));
    }

    @Test
    public void velocidadeDeBicicletaSemParagens() {
        assertEquals(TransportMode.OUTRO, TripClassifier.classify(4.5, 20, 0, false));
    }

    @Test
    public void muitasParagensSaoTransportesPublicos() {
        assertEquals(TransportMode.TRANSPORTE_PUBLICO, TripClassifier.classify(9, 30, 6, false));
    }

    @Test
    public void rapidoSemParagensECarro() {
        assertEquals(TransportMode.CARRO, TripClassifier.classify(14, 25, 1, false));
    }

    @Test(expected = IllegalArgumentException.class)
    public void duracaoZeroDaErro() {
        TripClassifier.classify(1, 0, 0, false);
    }
}
