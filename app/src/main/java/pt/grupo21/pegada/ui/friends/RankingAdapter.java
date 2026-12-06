package pt.grupo21.pegada.ui.friends;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ItemRankingBinding;
import pt.grupo21.pegada.domain.RankingEntry;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.SeverityStyle;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.Holder> {

    private final List<RankingEntry> items = new ArrayList<>();
    private double periodGoalKg = 1;

    public void submit(List<RankingEntry> entries, double periodGoalKg) {
        items.clear();
        items.addAll(entries);
        this.periodGoalKg = periodGoalKg;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemRankingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        RankingEntry e = items.get(position);
        Context c = h.b.getRoot().getContext();
        String name = e.isMe() ? c.getString(R.string.you) : e.getName();

        h.b.textPosition.setText(String.valueOf(e.getPosition()));
        h.b.textInitial.setText(e.getName().substring(0, 1).toUpperCase(Format.PT));
        h.b.textName.setText(name);
        h.b.textKg.setText(Format.kg(e.getKg()));
        h.b.row.setBackgroundColor(ContextCompat.getColor(c, e.isMe() ? R.color.surface_2 : R.color.surface));

        // A cor de cada pessoa compara o seu CO₂ com a meta do período.
        Severity sev = Severity.ofDayWithGoal(e.getKg(), periodGoalKg);
        ViewCompat.setBackgroundTintList(h.b.dot, ColorStateList.valueOf(SeverityStyle.color(c, sev)));
        h.b.getRoot().setContentDescription(c.getString(R.string.ranking_description,
                e.getPosition(), name, Format.kg(e.getKg())));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemRankingBinding b;

        Holder(ItemRankingBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
