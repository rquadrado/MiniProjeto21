package pt.grupo21.pegada.ui.welcome;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.databinding.ActivityWelcomeBinding;
import pt.grupo21.pegada.ui.auth.LoginActivity;
import pt.grupo21.pegada.ui.common.Screens;
import pt.grupo21.pegada.ui.main.MainActivity;

/** Boas-vindas em dois passos: o problema e a promessa, depois as permissões. */
public class WelcomeActivity extends AppCompatActivity {

    private static final String KEY_STEP = "step";

    private ActivityWelcomeBinding binding;
    private int step = 1;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> goToLogin());

    private final OnBackPressedCallback backToIntro = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            showStep(1);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Screens.edgeToEdge(this);
        super.onCreate(savedInstanceState);

        // Sessão já iniciada: salta diretamente para a app.
        if (PegadaApp.container().authRepository.getCurrentUser() != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Screens.padForSystemBars(binding.getRoot(), true, true);
        getOnBackPressedDispatcher().addCallback(this, backToIntro);

        binding.scale.setShowMarker(false);
        binding.buttonStart.setOnClickListener(v -> showStep(2));
        binding.buttonHaveAccount.setOnClickListener(v -> goToLogin());
        binding.buttonContinue.setOnClickListener(v -> requestPermissionsThenContinue());

        if (savedInstanceState != null) showStep(savedInstanceState.getInt(KEY_STEP, 1));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_STEP, step);
    }

    private void showStep(int newStep) {
        step = newStep;
        binding.stepIntro.setVisibility(newStep == 1 ? View.VISIBLE : View.GONE);
        binding.stepPermissions.setVisibility(newStep == 2 ? View.VISIBLE : View.GONE);
        backToIntro.setEnabled(newStep == 2);
        binding.getRoot().scrollTo(0, 0);
    }

    private void requestPermissionsThenContinue() {
        List<String> wanted = new ArrayList<>();
        if (binding.switchLocation.isChecked()) {
            wanted.add(Manifest.permission.ACCESS_FINE_LOCATION);
            wanted.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (binding.switchActivity.isChecked() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            wanted.add(Manifest.permission.ACTIVITY_RECOGNITION);
        }
        if (binding.switchNotifications.isChecked() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            wanted.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (wanted.isEmpty()) {
            goToLogin();
        } else {
            permissionLauncher.launch(wanted.toArray(new String[0]));
        }
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
