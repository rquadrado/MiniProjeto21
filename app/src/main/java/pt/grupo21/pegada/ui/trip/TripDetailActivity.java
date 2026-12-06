package pt.grupo21.pegada.ui.trip;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.time.ZoneId;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ActivityTripDetailBinding;
import pt.grupo21.pegada.databinding.ItemAlternativeBinding;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.Screens;
import pt.grupo21.pegada.ui.common.SeverityStyle;

/** Detalhe de uma viagem: mapa, modo detetado (corrigível), emissões e alternativas lado a lado. */
public class TripDetailActivity extends AppCompatActivity {

    private static final String EXTRA_ID = "trip_id";

    private ActivityTripDetailBinding binding;
    private TripDetailViewModel viewModel;
    private Trip current;

    public static Intent intent(Context context, long tripId) {
        return new Intent(context, TripDetailActivity.class).putExtra(EXTRA_ID, tripId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Screens.edgeToEdge(this);
        super.onCreate(savedInstanceState);
        binding = ActivityTripDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Screens.padForSystemBars(binding.getRoot(), true, true);

        viewModel = new ViewModelProvider(this).get(TripDetailViewModel.class);
        viewModel.load(getIntent().getLongExtra(EXTRA_ID, -1));

        binding.cellDistance.textLabel.setText(R.string.distance);
        binding.cellDuration.textLabel.setText(R.string.duration);
        binding.cellEmissions.textLabel.setText(R.string.emissions);

        binding.buttonBack.setOnClickListener(v -> finish());
        binding.buttonCorrect.setOnClickListener(v -> showCorrectDialog());
        binding.buttonAccept.setOnClickListener(v -> {
            viewModel.acceptBest();
            Snackbar.make(binding.getRoot(), R.string.challenge_accepted, Snackbar.LENGTH_LONG).show();
        });

        viewModel.getState().observe(this, this::render);
    }

    private void render(TripDetailViewModel.State s) {
        current = s.trip;
        Trip t = s.trip;
        ZoneId zone = ZoneId.systemDefault();
        Severity sev = t.getSeverity();
        int color = SeverityStyle.color(this, sev);

        binding.textRoute.setText(t.getRoute());
        binding.textWhen.setText(getString(R.string.trip_when, Format.dayMonth(t.getStartMillis(), zone),
                Format.hour(t.getStartMillis(), zone), Format.hour(t.getEndMillis(), zone)));
        binding.map.setRoute(t.getId(), color);

        binding.iconMode.setImageResource(SeverityStyle.modeIcon(t.getMode()));
        binding.textMode.setText(t.getMode().getLabel());
        binding.cellDistance.textValue.setText(Format.km(t.getDistanceKm()));
        binding.cellDuration.textValue.setText(Format.minutes(t.getDurationMin()));
        binding.cellEmissions.textValue.setText(Format.kg(t.getEmissionsKg()));
        binding.cellEmissions.textValue.setTextColor(SeverityStyle.textColor(this, sev));
        binding.gradientTrip.setPosition(Severity.position(t.getEmissionsKg(), Severity.TRIP_SCALE_MAX));
        binding.gradientTrip.setContentDescription(getString(R.string.gradient_description,
                Format.kg(t.getEmissionsKg()), sev.getLabel()));
        binding.textSeverity.setText(getString(R.string.severity_label, sev.getLabel()));
        binding.textSeverity.setTextColor(SeverityStyle.textColor(this, sev));

        renderAlternatives(s);

        if (s.best == null) {
            binding.buttonAccept.setVisibility(View.GONE);
        } else {
            binding.buttonAccept.setVisibility(View.VISIBLE);
            binding.buttonAccept.setEnabled(!s.accepted);
            binding.buttonAccept.setText(s.accepted
                    ? getString(R.string.challenge_on)
                    : getString(R.string.accept_challenge_with, s.best.getDescription().toLowerCase(Format.PT)));
        }
    }

    /** A viagem feita como referência e, por baixo, cada alternativa com uma barra proporcional ao CO₂. */
    private void renderAlternatives(TripDetailViewModel.State s) {
        binding.listAlternatives.removeAllViews();
        boolean none = s.alternatives.isEmpty();
        binding.cardAlternatives.setVisibility(none ? View.GONE : View.VISIBLE);
        binding.textNoAlternatives.setVisibility(none ? View.VISIBLE : View.GONE);
        if (none) return;

        double max = Math.max(s.trip.getEmissionsKg(), 0.001);
        addAlternativeRow(getString(R.string.your_trip, SeverityStyle.modeShort(s.trip.getMode())),
                s.trip.getMode(), s.trip.getDurationMin(), s.trip.getEmissionsKg(), s.trip.getSeverity(), max);
        for (Alternative a : s.alternatives) {
            addAlternativeRow(a.getDescription(), a.getMode(), a.getDurationMin(), a.getEmissionsKg(),
                    a.getSeverity(), max);
        }
    }

    private void addAlternativeRow(String label, TransportMode mode, int minutes, double kg, Severity sev, double max) {
        ItemAlternativeBinding row = ItemAlternativeBinding.inflate(getLayoutInflater(), binding.listAlternatives, true);
        int color = SeverityStyle.color(this, sev);
        row.textDescription.setText(label);
        row.textDescription.setCompoundDrawablesRelative(SeverityStyle.modeIconDrawable(this, mode, 20,
                ContextCompat.getColor(this, R.color.text_2)), null, null, null);
        row.textDuration.setText(Format.minutes(minutes));
        row.textKg.setText(Format.kg(kg));
        row.textKg.setTextColor(SeverityStyle.textColor(this, sev));
        row.bar.setIndicatorColor(color);
        row.bar.setProgressCompat((int) Math.round(kg / max * 1000), true);
        row.getRoot().setContentDescription(getString(R.string.alternative_description, label,
                Format.minutes(minutes), Format.kg(kg)));
    }

    private void showCorrectDialog() {
        if (current == null) return;
        TransportMode[] modes = TransportMode.values();
        String[] labels = new String[modes.length];
        int checked = 0;
        for (int i = 0; i < modes.length; i++) {
            labels[i] = modes[i].getLabel();
            if (modes[i] == current.getMode()) checked = i;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.correct_title)
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    viewModel.correctMode(modes[which]);
                    d.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
