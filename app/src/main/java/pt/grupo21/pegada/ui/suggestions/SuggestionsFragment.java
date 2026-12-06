package pt.grupo21.pegada.ui.suggestions;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.FragmentSuggestionsBinding;
import pt.grupo21.pegada.databinding.ItemChallengeBinding;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.trip.TripDetailActivity;

public class SuggestionsFragment extends Fragment {

    private FragmentSuggestionsBinding binding;
    private SuggestionsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSuggestionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(SuggestionsViewModel.class);
        SuggestionAdapter adapter = new SuggestionAdapter(new SuggestionAdapter.Actions() {
            @Override
            public void onOpen(Suggestion s) {
                startActivity(TripDetailActivity.intent(requireContext(), s.getExampleTripId()));
            }

            @Override
            public void onAccept(Suggestion s) {
                viewModel.accept(s);
                Snackbar.make(binding.getRoot(), R.string.challenge_accepted, Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void onDismiss(Suggestion s) {
                viewModel.dismiss(s);
            }
        });
        binding.listSuggestions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listSuggestions.setAdapter(adapter);

        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            boolean hasSuggestions = !s.suggestions.isEmpty();
            binding.textSaving.setText(hasSuggestions ? Format.saving(s.weeklySavingKg) : Format.kg(0));
            binding.textSavingDetail.setText(hasSuggestions
                    ? getString(R.string.saving_detail, Format.percent(s.weeklySavingKg / s.weeklyGoalKg))
                    : getString(R.string.saving_none));
            adapter.submitList(s.suggestions);
            binding.textSuggestionsTitle.setVisibility(hasSuggestions ? View.VISIBLE : View.GONE);
            binding.textEmpty.setVisibility(hasSuggestions ? View.GONE : View.VISIBLE);
            renderChallenges(s);
        });
    }

    private void renderChallenges(SuggestionsViewModel.State s) {
        Context c = requireContext();
        binding.listChallenges.removeAllViews();
        boolean any = !s.challenges.isEmpty();
        binding.textChallengesTitle.setVisibility(any ? View.VISIBLE : View.GONE);
        binding.listChallenges.setVisibility(any ? View.VISIBLE : View.GONE);

        for (SuggestionsViewModel.ChallengeItem item : s.challenges) {
            Challenge ch = item.challenge;
            ItemChallengeBinding row = ItemChallengeBinding.inflate(getLayoutInflater(), binding.listChallenges, true);
            row.textRoute.setText(ch.getRoute());
            row.textDetail.setText(getString(R.string.challenge_detail, ch.getAltDescription(),
                    Format.kg(ch.getSavingKg())));

            int accent = ContextCompat.getColor(c, item.done ? R.color.sev_limpo : R.color.text_2);
            row.icon.setImageResource(item.done ? R.drawable.ic_check : R.drawable.ic_target);
            ImageViewCompat.setImageTintList(row.icon, ColorStateList.valueOf(accent));
            row.textStatus.setText(item.done ? R.string.challenge_done : R.string.challenge_pending);
            row.textStatus.setTextColor(ContextCompat.getColor(c, item.done ? R.color.sev_limpo_text : R.color.text));
            ViewCompat.setBackgroundTintList(row.textStatus, ColorStateList.valueOf(
                    ContextCompat.getColor(c, item.done ? R.color.sev_limpo_bg : R.color.surface_2)));

            row.buttonRemove.setVisibility(item.done ? View.GONE : View.VISIBLE);
            row.buttonRemove.setOnClickListener(v -> viewModel.removeChallenge(ch.getId()));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
