package pt.grupo21.pegada.ui.evolution;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.time.ZoneId;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.FragmentEvolutionBinding;
import pt.grupo21.pegada.databinding.ItemModeBarBinding;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.SeverityStyle;

public class EvolutionFragment extends Fragment {

    private FragmentEvolutionBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEvolutionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        EvolutionViewModel viewModel = new ViewModelProvider(this).get(EvolutionViewModel.class);
        binding.togglePeriod.addOnButtonCheckedListener((group, id, checked) -> {
            if (!checked) return;
            if (id == R.id.buttonMonth) viewModel.setPeriod(EvolutionState.Period.MES);
            else if (id == R.id.buttonAll) viewModel.setPeriod(EvolutionState.Period.TOTAL);
            else viewModel.setPeriod(EvolutionState.Period.SEMANA);
        });
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(EvolutionState s) {
        Context c = requireContext();

        binding.textTotal.setText(Format.kg(s.emittedKg));
        binding.textSince.setText(getString(R.string.since_date, Format.dayMonth(s.firstUseMillis, ZoneId.systemDefault())));
        binding.textAvoided.setText(Format.kg(s.avoidedKg));
        binding.textKmClean.setText(getString(R.string.km_clean, Format.km(s.kmClean)));

        // Gráfico com a linha da meta
        binding.textChartTitle.setText(s.chartPerWeek ? R.string.chart_per_week : R.string.chart_per_day);
        double goal = s.chartGoal;
        binding.chart.setData(s.chartValues, s.chartLabels, goal, s.todayIndex, s.futureFrom,
                v -> Severity.ofDayWithGoal(v, goal));
        binding.chart.setContentDescription(getString(R.string.chart_description, Format.kg(s.periodKg)));

        if (s.period == EvolutionState.Period.TOTAL) {
            binding.textChange.setVisibility(View.GONE);
            binding.textPeriodTotal.setText(getString(R.string.period_total_all, Format.kg(s.periodKg)));
        } else {
            binding.textChange.setVisibility(View.VISIBLE);
            binding.textChange.setText(Format.change(s.changePercent,
                    s.period == EvolutionState.Period.MES ? getString(R.string.vs_previous_30)
                            : getString(R.string.vs_last_week)));
            int color = s.changePercent == null ? R.color.text_2
                    : s.changePercent > 0 ? R.color.sev_alto_text : R.color.sev_limpo_text;
            binding.textChange.setTextColor(ContextCompat.getColor(c, color));
            binding.textPeriodTotal.setText(s.period == EvolutionState.Period.SEMANA
                    ? getString(R.string.period_total_goal, Format.kg(s.periodKg), Format.kg(s.weeklyGoalKg))
                    : getString(R.string.period_total, Format.kg(s.periodKg)));
        }

        // Por modo de transporte
        binding.listModes.removeAllViews();
        double max = 0.001;
        for (double v : s.kgByMode.values()) max = Math.max(max, v);
        for (TransportMode m : TransportMode.values()) {
            double kg = s.kgByMode.get(m);
            double km = s.kmByMode.get(m);
            ItemModeBarBinding row = ItemModeBarBinding.inflate(getLayoutInflater(), binding.listModes, true);
            row.icon.setImageResource(SeverityStyle.modeIcon(m));
            row.textLabel.setText(m.getLabel());
            row.textKm.setText(Format.km(km));
            row.textValue.setText(Format.kg(kg));
            row.bar.setIndicatorColor(SeverityStyle.color(c, modeSeverity(m)));
            row.bar.setProgressCompat((int) Math.round(kg / max * 1000), true);
        }
    }

    /** Cor fixa de cada modo, pela sua intensidade de emissões. */
    private static Severity modeSeverity(TransportMode m) {
        switch (m) {
            case CARRO: return Severity.ALTO;
            case TRANSPORTE_PUBLICO: return Severity.BAIXO;
            default: return Severity.LIMPO;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
