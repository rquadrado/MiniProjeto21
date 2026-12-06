package pt.grupo21.pegada.data.auth;

/** Contas e sessão. Implementação atual em memória; a base de dados entra depois. */
public interface AuthRepository {

    AuthResult register(String username, char[] password);

    AuthResult login(String username, char[] password);

    void logout();

    /** Utilizador com sessão iniciada, ou null. */
    String getCurrentUser();
}
