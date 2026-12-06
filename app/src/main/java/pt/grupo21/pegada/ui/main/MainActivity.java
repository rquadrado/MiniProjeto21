package pt.grupo21.pegada.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ActivityMainBinding;
import pt.grupo21.pegada.ui.common.Screens;
import pt.grupo21.pegada.ui.evolution.EvolutionFragment;
import pt.grupo21.pegada.ui.friends.FriendsFragment;
import pt.grupo21.pegada.ui.suggestions.SuggestionsFragment;
import pt.grupo21.pegada.ui.today.TodayFragment;

/** Contém a barra de baixo e troca entre Hoje, Evolução, Trocas e Liga. */
public class MainActivity extends AppCompatActivity {

    /** Extra opcional para abrir num separador (ex.: a partir de uma notificação). */
    public static final String EXTRA_TAB = "tab";
    public static final String TAB_SWAPS = "swaps";
    public static final String TAB_LEAGUE = "league";

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Screens.edgeToEdge(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Em cima, o espaço da barra de estado; em baixo a barra de navegação trata disso sozinha.
        Screens.padForSystemBars(binding.container, true, false);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            show(item.getItemId());
            return true;
        });
        binding.bottomNav.setOnItemReselectedListener(item -> { });

        // Depois de uma rotação o FragmentManager repõe o separador sozinho.
        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(tabFromIntent(getIntent(), R.id.nav_today));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int tab = tabFromIntent(intent, 0);
        if (tab != 0) binding.bottomNav.setSelectedItemId(tab);
    }

    /** Permite aos separadores mudar de separador (ex.: Hoje → Trocas). */
    public void selectTab(@IdRes int itemId) {
        binding.bottomNav.setSelectedItemId(itemId);
    }

    private static int tabFromIntent(Intent intent, int fallback) {
        String tab = intent == null ? null : intent.getStringExtra(EXTRA_TAB);
        if (TAB_LEAGUE.equals(tab)) return R.id.nav_league;
        if (TAB_SWAPS.equals(tab)) return R.id.nav_swaps;
        return fallback;
    }

    private void show(@IdRes int itemId) {
        Fragment f;
        if (itemId == R.id.nav_evolution) f = new EvolutionFragment();
        else if (itemId == R.id.nav_swaps) f = new SuggestionsFragment();
        else if (itemId == R.id.nav_league) f = new FriendsFragment();
        else f = new TodayFragment();
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.container, f)
                .commit();
    }
}
