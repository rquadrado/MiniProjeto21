package pt.grupo21.pegada.data.auth;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Contas em memória: só o hash da palavra-passe é guardado.
 * Usado nos testes e quando a app corre sem Firebase (sem google-services.json).
 */
public class InMemoryAuthRepository implements AuthRepository {

    private static final String GENERIC_ERROR = "Email ou palavra-passe incorretos.";

    private final PasswordHasher hasher;
    private final Map<String, String> hashes = new HashMap<>();
    private String currentUser;

    public InMemoryAuthRepository(PasswordHasher hasher) {
        this.hasher = hasher;
    }

    @Override
    public synchronized AuthResult register(String username, char[] password) {
        try {
            String error = CredentialsValidator.validate(username, password);
            if (error != null) return AuthResult.fail(error);
            String key = key(username);
            if (hashes.containsKey(key)) return AuthResult.fail("Já existe uma conta com esse email.");
            hashes.put(key, hasher.hash(password));
            currentUser = CredentialsValidator.nameFromEmail(username);
            return AuthResult.ok(currentUser);
        } finally {
            wipe(password);
        }
    }

    @Override
    public synchronized AuthResult login(String username, char[] password) {
        try {
            if (username == null || password == null) return AuthResult.fail(GENERIC_ERROR);
            String stored = hashes.get(key(username));
            // A mesma mensagem para "não existe" e "palavra-passe errada".
            if (stored == null || !hasher.verify(password, stored)) return AuthResult.fail(GENERIC_ERROR);
            currentUser = CredentialsValidator.nameFromEmail(username);
            return AuthResult.ok(currentUser);
        } finally {
            wipe(password);
        }
    }

    @Override
    public synchronized void logout() {
        currentUser = null;
    }

    @Override
    public synchronized String getCurrentUser() {
        return currentUser;
    }

    private static String key(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private static void wipe(char[] password) {
        if (password != null) Arrays.fill(password, '\0');
    }
}
