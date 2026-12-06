package pt.grupo21.pegada.data.auth;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Contas com Firebase Authentication (email e palavra-passe, plano gratuito).
 * As palavras-passe nunca ficam no telemóvel nem na nossa base de dados: é o Firebase que as guarda.
 * Os métodos bloqueiam até haver resposta: chamar sempre fora da thread principal (o AuthViewModel faz isso).
 */
public class FirebaseAuthRepository implements AuthRepository {

    private static final long TIMEOUT_S = 20;

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Override
    public AuthResult register(String email, char[] password) {
        try {
            String error = CredentialsValidator.validate(email, password);
            if (error != null) return AuthResult.fail(error);
            String e = email.trim();
            Tasks.await(auth.createUserWithEmailAndPassword(e, new String(password)), TIMEOUT_S, TimeUnit.SECONDS);
            FirebaseUser user = auth.getCurrentUser();
            if (user != null) {
                UserProfileChangeRequest profile = new UserProfileChangeRequest.Builder()
                        .setDisplayName(CredentialsValidator.nameFromEmail(e))
                        .build();
                Tasks.await(user.updateProfile(profile), TIMEOUT_S, TimeUnit.SECONDS);
            }
            return AuthResult.ok(getCurrentUser());
        } catch (Exception ex) {
            return AuthResult.fail(message(ex));
        } finally {
            wipe(password);
        }
    }

    @Override
    public AuthResult login(String email, char[] password) {
        try {
            if (email == null || email.trim().isEmpty() || password == null || password.length == 0) {
                return AuthResult.fail("Escreve o email e a palavra-passe.");
            }
            Tasks.await(auth.signInWithEmailAndPassword(email.trim(), new String(password)),
                    TIMEOUT_S, TimeUnit.SECONDS);
            return AuthResult.ok(getCurrentUser());
        } catch (Exception ex) {
            return AuthResult.fail(message(ex));
        } finally {
            wipe(password);
        }
    }

    @Override
    public void logout() {
        auth.signOut();
    }

    @Override
    public String getCurrentUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return null;
        String name = user.getDisplayName();
        if (name != null && !name.isEmpty()) return name;
        String email = user.getEmail();
        return email == null ? "Tu" : CredentialsValidator.nameFromEmail(email);
    }

    /** Mensagens claras em português, sem detalhes técnicos. */
    private static String message(Exception ex) {
        Throwable cause = ex instanceof ExecutionException && ex.getCause() != null ? ex.getCause() : ex;
        if (cause instanceof InterruptedException) Thread.currentThread().interrupt();
        if (cause instanceof FirebaseAuthUserCollisionException) return "Já existe uma conta com esse email.";
        if (cause instanceof FirebaseAuthWeakPasswordException) return "A palavra-passe é demasiado fraca.";
        if (cause instanceof FirebaseAuthInvalidCredentialsException || cause instanceof FirebaseAuthInvalidUserException) {
            return "Email ou palavra-passe incorretos.";
        }
        if (cause instanceof FirebaseNetworkException || cause instanceof TimeoutException) {
            return "Sem ligação à internet. Tenta outra vez.";
        }
        return "Não foi possível entrar. Tenta outra vez.";
    }

    private static void wipe(char[] password) {
        if (password != null) Arrays.fill(password, '\0');
    }
}
