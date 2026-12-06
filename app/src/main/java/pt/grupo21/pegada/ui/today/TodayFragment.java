package pt.grupo21.pegada.ui.today;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.time.ZoneId;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.DialogAddTripBinding;
import pt.grupo21.pegada.databinding.FragmentTodayBinding;
import pt.grupo21.pegada.databinding.SheetProfileBinding;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.auth.LoginActivity;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.ModeChips;
import pt.grupo21.pegada.ui.common.SeverityStyle;
import pt.grupo21.pegada.ui.main.MainActivity;
import pt.grupo21.pegada.ui.trip.TripDetailActivity;

/** Ecrã principal: o anel do dia, a semana, a linha do dia e a troca do dia. */
public class TodayFragment extends Fragment {

    private FragmentTodayBinding binding;
    private TodayViewModel viewModel;
    private LegAdapter adapter;
    /** O medidor vai até 150% da meta diária. */
    private static final float METER_MAX = 1.5f;
    private boolean rendering;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTodayBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(TodayViewModel.class);

        adapter = new LegAdapter(trip -> startActivity(TripDetailActivity.intent(requireContext(), trip.getId())));
        binding.listTrips.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listTrips.setAdapter(adapter);

        binding.switchDetection.setOnCheckedChangeListener((b, checked) -> {
            if (!rendering) viewModel.setDetection(checked);
        });
        binding.fabAdd.setOnClickListener(v -> showAddTripDialog());
        binding.buttonProfile.setOnClickListener(v -> showProfileSheet());
        binding.buttonMoreTrades.setOnClickListener(v -> openSwaps());
        binding.buttonAcceptTrade.setOnClickListener(v -> {
            viewModel.acceptTrade();
            Snackbar.make(binding.getRoot(), R.string.challenge_accepted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.see, x -> openSwaps())
                    .setAnchorView(binding.fabAdd)
                    .show();
        });

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void render(TodayState s) {
        rendering = true;
        Context c = requireContext();
        ZoneId zone = ZoneId.systemDefault();

        binding.textDate.setText(Format.weekday(s.nowMillis, zone));
        binding.buttonProfile.setText(initial(s.userName));

        // Placa do dia e medidor: a escala vai até 150% da meta, com o traço da meta a 2/3.
        String status = s.overGoal ? getString(R.string.over_goal) : s.daySeverity.getLabel();
        binding.textDayKg.setText(getString(R.string.day_kg, Format.kgNumber(s.dayKg)));
        binding.textGoal.setText(getString(R.string.goal_line, Format.percent(s.goalFraction), Format.kg(s.dailyGoalKg)));
        binding.sign.setContentDescription(getString(R.string.ring_description,
                Format.kg(s.dayKg), Format.percent(s.goalFraction), status));
        binding.meter.setPosition(Math.min(1f, s.goalFraction / METER_MAX));
        binding.meter.setGoalPosition(1f / METER_MAX);
        binding.textStatus.setText(status);
        binding.textStatus.setTextColor(SeverityStyle.textColor(c, s.daySeverity));
        ViewCompat.setBackgroundTintList(binding.textStatus,
                ColorStateList.valueOf(SeverityStyle.chipColor(c, s.daySeverity)));

        binding.textWeek.setText(getString(R.string.week_line, Format.kg(s.weekKg), Format.kg(s.weeklyGoalKg)));
        binding.textStreak.setText(getResources().getQuantityString(R.plurals.streak_days, s.streakDays, s.streakDays));

        // Deteção automática
        binding.switchDetection.setChecked(s.detectionOn);
        binding.textDetectionStatus.setText(s.detectionOn ? R.string.detection_on : R.string.detection_off);
        ViewCompat.setBackgroundTintList(binding.detectionDot, ColorStateList.valueOf(
                ContextCompat.getColor(c, s.detectionOn ? R.color.sev_limpo : R.color.outline)));

        // Linha do dia
        adapter.submitList(s.trips);
        int n = s.trips.size();
        binding.textTripCount.setText(getResources().getQuantityString(R.plurals.trips_count, n, n));
        binding.textEmpty.setVisibility(n == 0 ? View.VISIBLE : View.GONE);

        renderTrade(s);
        rendering = false;
    }

    private void renderTrade(TodayState s) {
        if (s.trade == null) {
            binding.cardTrade.setVisibility(View.GONE);
            return;
        }
        binding.cardTrade.setVisibility(View.VISIBLE);
        Suggestion t = s.trade;
        Trip example = t.getExample();
        Alternative alt = t.getAlternative();

        binding.textTradeSaving.setText(getString(R.string.saving_per_trip, Format.saving(t.getSavingPerTripKg())));
        binding.textTradeRoute.setText(t.getRoute());
        ModeChips.style(binding.textTradeFrom, example.getMode(), example.getEmissionsKg(), example.getSeverity());
        ModeChips.style(binding.textTradeTo, alt.getMode(), alt.getEmissionsKg(), alt.getSeverity());
        int extra = t.getExtraMinutes();
        binding.textTradeDetail.setText(extra > 0
                ? getString(R.string.trade_detail_slower, alt.getDescription(), alt.getDurationMin(), extra)
                : getString(R.string.trade_detail_same, alt.getDescription(), alt.getDurationMin()));
        binding.buttonAcceptTrade.setEnabled(!s.tradeAccepted);
        binding.buttonAcceptTrade.setText(s.tradeAccepted ? R.string.challenge_on : R.string.accept_challenge);
    }

    private void openSwaps() {
        ((MainActivity) requireActivity()).selectTab(R.id.nav_swaps);
    }

    private void showProfileSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        SheetProfileBinding b = SheetProfileBinding.inflate(getLayoutInflater());
        dialog.setContentView(b.getRoot());

        String name = viewModel.getUserName();
        b.textInitial.setText(initial(name));
        b.textName.setText(name);

        float goal = (float) Math.round(viewModel.getWeeklyGoalKg());
        goal = Math.max(b.sliderGoal.getValueFrom(), Math.min(b.sliderGoal.getValueTo(), goal));
        b.sliderGoal.setValue(goal);
        updateGoalTexts(b, goal);
        b.sliderGoal.addOnChangeListener((slider, value, fromUser) -> {
            updateGoalTexts(b, value);
            if (fromUser) viewModel.setWeeklyGoalKg(value);
        });
        b.buttonLogout.setOnClickListener(v -> {
            dialog.dismiss();
            logout();
        });
        dialog.show();
    }

    private void updateGoalTexts(SheetProfileBinding b, float weeklyKg) {
        b.textGoalValue.setText(Format.kg(weeklyKg));
        b.textGoalDaily.setText(getString(R.string.goal_daily, Format.kg(weeklyKg / 7.0)));
    }

    private void logout() {
        viewModel.logout();
        Intent i = new Intent(requireContext(), LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    private void showAddTripDialog() {
        DialogAddTripBinding d = DialogAddTripBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_trip)
                .setView(d.getRoot())
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        // O botão Guardar só fecha o diálogo se os dados forem válidos.
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String error = viewModel.addManualTrip(text(d.inputOrigin), text(d.inputDestination),
                    modeFromChip(d.chipGroupMode.getCheckedChipId()), text(d.inputKm), text(d.inputMinutes));
            if (error == null) dialog.dismiss();
            else Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
        }));
        dialog.show();
    }

    private static TransportMode modeFromChip(int chipId) {
        if (chipId == R.id.chipWalk) return TransportMode.A_PE;
        if (chipId == R.id.chipBike) return TransportMode.OUTRO;
        if (chipId == R.id.chipTransit) return TransportMode.TRANSPORTE_PUBLICO;
        return TransportMode.CARRO;
    }

    private static String initial(String name) {
        return name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Format.PT);
    }

    private static String text(TextView v) {
        return v.getText() == null ? "" : v.getText().toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
