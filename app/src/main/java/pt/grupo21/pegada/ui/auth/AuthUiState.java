package pt.grupo21.pegada.ui.auth;

/** Estado do ecrã de login: o ViewModel cria-o, o ecrã só o desenha. */
public final class AuthUiState {

    public final boolean registerMode;
    public final boolean loading;
    public final String error;
    public final String loggedInUser;

    public AuthUiState(boolean registerMode, boolean loading, String error, String loggedInUser) {
        this.registerMode = registerMode;
        this.loading = loading;
        this.error = error;
        this.loggedInUser = loggedInUser;
    }

    public static AuthUiState initial() {
        return new AuthUiState(false, false, null, null);
    }
}
