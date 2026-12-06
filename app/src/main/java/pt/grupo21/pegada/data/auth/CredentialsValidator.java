package pt.grupo21.pegada.data.auth;

import java.util.regex.Pattern;

/** Regras dos dados de registo. Devolve a mensagem de erro, ou null se estiver tudo bem. */
public final class CredentialsValidator {

    public static final int MIN_PASSWORD = 8;
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private CredentialsValidator() {
    }

    public static String validate(String email, char[] password) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            return "Escreve um email válido, por exemplo nome@exemplo.pt.";
        }
        if (password == null || password.length < MIN_PASSWORD) {
            return "A palavra-passe tem de ter pelo menos " + MIN_PASSWORD + " caracteres.";
        }
        boolean letter = false, digit = false;
        for (char c : password) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!letter || !digit) {
            return "A palavra-passe tem de ter letras e números.";
        }
        return null;
    }

    /** Nome a mostrar a partir do email: "rita.silva@exemplo.pt" → "rita.silva". */
    public static String nameFromEmail(String email) {
        String e = email.trim();
        int at = e.indexOf('@');
        return at > 0 ? e.substring(0, at) : e;
    }
}
