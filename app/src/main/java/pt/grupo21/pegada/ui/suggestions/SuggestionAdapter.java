package pt.grupo21.pegada.ui.suggestions;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ItemSuggestionBinding;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.ModeChips;

/** Cartões de troca: de onde para onde, quanto poupa e quanto tempo custa. */
public class SuggestionAdapter extends ListAdapter<Suggestion, SuggestionAdapter.Holder> {

    public interface Actions {
        void onOpen(Suggestion s);

        void onAccept(Suggestion s);

        void onDismiss(Suggestion s);
    }

    private final Actions actions;

    public SuggestionAdapter(Actions actions) {
        super(new DiffUtil.ItemCallback<Suggestion>() {
            @Override
            public boolean areItemsTheSame(@NonNull Suggestion a, @NonNull Suggestion b) {
                return a.getRouteKey().equals(b.getRouteKey());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Suggestion a, @NonNull Suggestion b) {
                return a.getText().equals(b.getText()) && a.getTotalSavingKg() == b.getTotalSavingKg();
            }
        });
        this.actions = actions;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemSuggestionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Suggestion s = getItem(position);
        Context c = h.b.getRoot().getContext();
        Trip example = s.getExample();
        Alternative alt = s.getAlternative();

        h.b.textKind.setText(s.getKind().getLabel());
        h.b.textSaving.setText(c.getString(R.string.saving_per_trip, Format.saving(s.getSavingPerTripKg())));
        h.b.textRoute.setText(s.getRoute());
        ModeChips.style(h.b.textFrom, example.getMode(), example.getEmissionsKg(), example.getSeverity());
        ModeChips.style(h.b.textTo, alt.getMode(), alt.getEmissionsKg(), alt.getSeverity());
        h.b.textBody.setText(s.getText());

        h.b.getRoot().setOnClickListener(v -> actions.onOpen(s));
        h.b.buttonAccept.setOnClickListener(v -> actions.onAccept(s));
        h.b.buttonDismiss.setOnClickListener(v -> actions.onDismiss(s));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemSuggestionBinding b;

        Holder(ItemSuggestionBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
