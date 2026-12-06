package pt.grupo21.pegada.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ActivityLoginBinding;
import pt.grupo21.pegada.ui.common.Screens;
import pt.grupo21.pegada.ui.main.MainActivity;

/** Entrar ou criar conta. O ecrã só desenha o estado do AuthViewModel. */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Screens.edgeToEdge(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Screens.padForSystemBars(binding.getRoot(), true, true);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toggleMode.addOnButtonCheckedListener((group, id, checked) -> {
            if (checked) viewModel.setRegisterMode(id == R.id.buttonModeRegister);
        });
        binding.buttonSubmit.setOnClickListener(v -> submit());
        binding.inputPassword.setOnEditorActionListener((v, action, event) -> {
            submit();
            return true;
        });
        // A conta de demonstração só existe no modo em memória: com Firebase seria uma conta real
        // com palavra-passe pública no repositório.
        if (PegadaApp.container().firebaseEnabled) binding.cardDemo.setVisibility(View.GONE);
        binding.buttonDemo.setOnClickListener(v -> {
            binding.toggleMode.check(R.id.buttonModeLogin);
            binding.inputUsername.setText(AppContainer.DEMO_EMAIL);
            binding.inputPassword.setText(AppContainer.DEMO_PASSWORD);
            viewModel.loginDemo(AppContainer.DEMO_EMAIL, AppContainer.DEMO_PASSWORD.toCharArray());
        });

        viewModel.getState().observe(this, this::render);
    }

    private void submit() {
        String user = text(binding.inputUsername.getText());
        Editable pass = binding.inputPassword.getText();
        char[] password = new char[pass == null ? 0 : pass.length()];
        if (pass != null) pass.getChars(0, pass.length(), password, 0);
        viewModel.submit(user, password);
    }

    private void render(AuthUiState s) {
        binding.title.setText(s.registerMode ? R.string.register_title : R.string.login_title);
        binding.buttonSubmit.setText(s.registerMode ? R.string.register_submit : R.string.login_submit);
        binding.buttonSubmit.setEnabled(!s.loading);
        binding.progress.setVisibility(s.loading ? View.VISIBLE : View.INVISIBLE);
        binding.textError.setVisibility(s.error == null ? View.GONE : View.VISIBLE);
        binding.textError.setText(s.error);

        if (s.loggedInUser != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }

    private static String text(Editable e) {
        return e == null ? "" : e.toString();
    }
}
