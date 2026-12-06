package pt.grupo21.pegada.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import pt.grupo21.pegada.data.auth.AuthResult;
import pt.grupo21.pegada.data.auth.InMemoryAuthRepository;
import pt.grupo21.pegada.data.auth.PasswordHasher;

public class InMemoryAuthRepositoryTest {

    private final InMemoryAuthRepository repo = new InMemoryAuthRepository(new PasswordHasher());

    @Test
    public void registarEDepoisEntrar() {
        assertTrue(repo.register("afonso@exemplo.pt", "segredo123".toCharArray()).isSuccess());
        repo.logout();
        assertNull(repo.getCurrentUser());
        AuthResult r = repo.login("Afonso@Exemplo.pt", "segredo123".toCharArray());
        assertTrue(r.isSuccess());
        assertEquals("Afonso", repo.getCurrentUser());
    }

    @Test
    public void palavraPasseErradaDaErroGenerico() {
        repo.register("afonso@exemplo.pt", "segredo123".toCharArray());
        AuthResult errada = repo.login("afonso@exemplo.pt", "outra1234".toCharArray());
        AuthResult inexistente = repo.login("ninguem@exemplo.pt", "outra1234".toCharArray());
        assertFalse(errada.isSuccess());
        assertEquals(errada.getError(), inexistente.getError());
    }

    @Test
    public void palavraPasseFracaERecusada() {
        assertFalse(repo.register("afonso@exemplo.pt", "curta".toCharArray()).isSuccess());
        assertFalse(repo.register("afonso@exemplo.pt", "sonumerossss".toCharArray()).isSuccess());
    }

    @Test
    public void naoGuardaAPalavraPasseEmTexto() {
        PasswordHasher h = new PasswordHasher();
        String stored = h.hash("segredo123".toCharArray());
        assertFalse(stored.contains("segredo123"));
        assertTrue(h.verify("segredo123".toCharArray(), stored));
        assertFalse(h.verify("errada1234".toCharArray(), stored));
    }
}
