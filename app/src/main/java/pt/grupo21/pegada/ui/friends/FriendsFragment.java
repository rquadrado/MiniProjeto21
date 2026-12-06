package pt.grupo21.pegada.ui.friends;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.FragmentFriendsBinding;
import pt.grupo21.pegada.databinding.ItemDayDotBinding;
import pt.grupo21.pegada.domain.Ranking;
import pt.grupo21.pegada.domain.RankingEntry;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.SeverityStyle;

public class FriendsFragment extends Fragment {

    private FragmentFriendsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFriendsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FriendsViewModel vm = new ViewModelProvider(this).get(FriendsViewModel.class);

        RankingAdapter ranking = new RankingAdapter();
        binding.listRanking.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listRanking.setAdapter(ranking);

        AchievementAdapter achievements = new AchievementAdapter();
        binding.listAchievements.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        binding.listAchievements.setAdapter(achievements);

        binding.togglePeriod.addOnButtonCheckedListener((g, id, checked) -> {
            if (checked) vm.setPeriod(id == R.id.buttonAlways ? Ranking.Period.SEMPRE : Ranking.Period.SEMANA);
        });
        binding.buttonInvite.setOnClickListener(v -> share(R.string.invite_text));
        binding.buttonGroup.setOnClickListener(v -> share(R.string.group_invite_text));

        vm.getState().observe(getViewLifecycleOwner(), s -> {
            binding.textDaysLeft.setText(s.daysLeft == 0
                    ? getString(R.string.ends_today)
                    : getResources().getQuantityString(R.plurals.days_left, s.daysLeft, s.daysLeft));

            renderPodium(s);
            binding.textPosition.setText(s.kgToOvertake == null
                    ? getString(R.string.you_lead)
                    : getString(R.string.position_text, s.myPosition, Format.kg(s.kgToOvertake), s.nameAhead));

            ranking.submit(s.ranking, s.periodGoalKg);

            binding.textStreak.setText(getResources().getQuantityString(R.plurals.streak_days,
                    s.streakDays, s.streakDays));
            renderWeekDots(s);

            achievements.submit(s.achievements);
            binding.textAchievementsCount.setText(getString(R.string.achievements_count,
                    s.unlocked, s.achievements.size()));
        });
    }

    private void renderPodium(FriendsState s) {
        bindPodium(s, 0, binding.podium1Initial, binding.podium1Name, binding.podium1Kg, binding.podium1Bar);
        bindPodium(s, 1, binding.podium2Initial, binding.podium2Name, binding.podium2Kg, binding.podium2Bar);
        bindPodium(s, 2, binding.podium3Initial, binding.podium3Name, binding.podium3Kg, binding.podium3Bar);
    }

    private void bindPodium(FriendsState s, int index, TextView initial, TextView name, TextView kg, TextView bar) {
        int visibility = index < s.ranking.size() ? View.VISIBLE : View.INVISIBLE;
        initial.setVisibility(visibility);
        name.setVisibility(visibility);
        kg.setVisibility(visibility);
        bar.setVisibility(visibility);
        if (index >= s.ranking.size()) return;

        Context c = requireContext();
        RankingEntry e = s.ranking.get(index);
        initial.setText(e.getName().substring(0, 1).toUpperCase(Format.PT));
        name.setText(e.isMe() ? getString(R.string.you) : e.getName());
        name.setTextColor(ContextCompat.getColor(c, e.isMe() ? R.color.sev_limpo_text : R.color.text));
        kg.setText(Format.kg(e.getKg()));
        ViewCompat.setBackgroundTintList(bar, ColorStateList.valueOf(
                ContextCompat.getColor(c, e.isMe() ? R.color.outline : R.color.surface_2)));
    }

    private void renderWeekDots(FriendsState s) {
        Context c = requireContext();
        binding.weekDots.removeAllViews();
        for (int i = 0; i < s.lastDays.length; i++) {
            ItemDayDotBinding dot = ItemDayDotBinding.inflate(getLayoutInflater(), binding.weekDots, true);
            int color = s.lastDays[i] == null
                    ? ContextCompat.getColor(c, R.color.surface_2)
                    : SeverityStyle.color(c, s.lastDays[i]);
            ViewCompat.setBackgroundTintList(dot.dot, ColorStateList.valueOf(color));
            dot.textLetter.setText(s.lastDayLetters[i]);
            if (i == s.lastDays.length - 1) dot.textLetter.setTextColor(ContextCompat.getColor(c, R.color.text));
        }
    }

    /** Convida através da folha de partilha do Android. */
    private void share(@StringRes int text) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(text));
        startActivity(Intent.createChooser(send, getString(R.string.invite)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
