package pt.grupo21.pegada.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.auth.AuthRepository;
import pt.grupo21.pegada.data.auth.AuthResult;

public class AuthViewModel extends ViewModel {

    private final AuthRepository repository = PegadaApp.container().authRepository;
    // O login espera pela resposta do Firebase (rede): corre fora da thread principal.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<AuthUiState> state = new MutableLiveData<>(AuthUiState.initial());

    public LiveData<AuthUiState> getState() {
        return state;
    }

    public void setRegisterMode(boolean register) {
        AuthUiState s = state.getValue();
        if (s.registerMode == register) return;
        state.setValue(new AuthUiState(register, false, null, null));
    }

    public void submit(String username, char[] password) {
        AuthUiState s = state.getValue();
        if (s.loading) return;
        boolean register = s.registerMode;
        state.setValue(new AuthUiState(register, true, null, null));

        executor.execute(() -> {
            AuthResult r = register
                    ? repository.register(username, password)
                    : repository.login(username, password);
            publish(register, r);
        });
    }

    /** Conta de teste: tenta entrar e, se ainda não existir, cria-a. */
    public void loginDemo(String email, char[] password) {
        AuthUiState s = state.getValue();
        if (s.loading) return;
        state.setValue(new AuthUiState(false, true, null, null));
        executor.execute(() -> {
            AuthResult r = repository.login(email, password.clone());
            if (!r.isSuccess()) r = repository.register(email, password.clone());
            java.util.Arrays.fill(password, '\0');
            publish(false, r);
        });
    }

    private void publish(boolean register, AuthResult r) {
        if (r.isSuccess()) PegadaApp.container().leagueSync.syncSoon();
        state.postValue(r.isSuccess()
                ? new AuthUiState(register, false, null, r.getUsername())
                : new AuthUiState(register, false, r.getError(), null));
    }

    @Override
    protected void onCleared() {
        executor.shutdown();
    }
}
