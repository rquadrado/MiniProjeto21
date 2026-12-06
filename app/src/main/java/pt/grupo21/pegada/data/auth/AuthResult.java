package pt.grupo21.pegada.data.auth;

/** Resultado de login ou registo. */
public final class AuthResult {

    private final boolean success;
    private final String username;
    private final String error;

    private AuthResult(boolean success, String username, String error) {
        this.success = success;
        this.username = username;
        this.error = error;
    }

    public static AuthResult ok(String username) {
        return new AuthResult(true, username, null);
    }

    public static AuthResult fail(String error) {
        return new AuthResult(false, null, error);
    }

    public boolean isSuccess() { return success; }
    public String getUsername() { return username; }
    public String getError() { return error; }
}
