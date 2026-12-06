package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EmissionCalculatorTest {

    @Test
    public void carro10kmDa1Virgula7kg() {
        assertEquals(1.7, EmissionCalculator.emissionsKg(TransportMode.CARRO, 10), 1e-9);
    }

    @Test
    public void aPeNaoEmite() {
        assertEquals(0.0, EmissionCalculator.emissionsKg(TransportMode.A_PE, 5), 0.0);
    }

    @Test
    public void transportesPublicosEmitemMenosQueCarro() {
        double tp = EmissionCalculator.emissionsKg(TransportMode.TRANSPORTE_PUBLICO, 9);
        double carro = EmissionCalculator.emissionsKg(TransportMode.CARRO, 9);
        assertEquals(0.54, tp, 1e-9);
        assertEquals(true, tp < carro);
    }

    @Test(expected = IllegalArgumentException.class)
    public void distanciaNegativaDaErro() {
        EmissionCalculator.emissionsKg(TransportMode.CARRO, -1);
    }
}
