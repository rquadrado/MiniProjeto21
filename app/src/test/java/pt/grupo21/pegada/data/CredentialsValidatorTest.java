package pt.grupo21.pegada.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import pt.grupo21.pegada.data.auth.CredentialsValidator;

public class CredentialsValidatorTest {

    @Test
    public void aceitaEmailEPalavraPasseValidos() {
        assertNull(CredentialsValidator.validate("rita.silva@ubi.pt", "pegada123".toCharArray()));
    }

    @Test
    public void rejeitaEmailInvalido() {
        assertNotNull(CredentialsValidator.validate("rita", "pegada123".toCharArray()));
        assertNotNull(CredentialsValidator.validate("rita@ubi", "pegada123".toCharArray()));
        assertNotNull(CredentialsValidator.validate("", "pegada123".toCharArray()));
    }

    @Test
    public void rejeitaPalavraPasseFraca() {
        assertNotNull(CredentialsValidator.validate("rita@ubi.pt", "curta1".toCharArray()));
        assertNotNull(CredentialsValidator.validate("rita@ubi.pt", "soletrasaqui".toCharArray()));
    }

    @Test
    public void nomeVemDoEmail() {
        assertEquals("rita.silva", CredentialsValidator.nameFromEmail(" rita.silva@ubi.pt "));
    }
}
