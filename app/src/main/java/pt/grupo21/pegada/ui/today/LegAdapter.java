package pt.grupo21.pegada.ui.today;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.time.ZoneId;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ItemLegBinding;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.ModeChips;
import pt.grupo21.pegada.ui.common.SeverityStyle;

/** A "linha do dia": cada viagem é um troço, como numa linha de metro, na cor das suas emissões. */
public class LegAdapter extends ListAdapter<Trip, LegAdapter.Holder> {

    public interface OnTripClick {
        void onClick(Trip trip);
    }

    private final OnTripClick onClick;
    private final ZoneId zone = ZoneId.systemDefault();

    public LegAdapter(OnTripClick onClick) {
        super(new DiffUtil.ItemCallback<Trip>() {
            @Override
            public boolean areItemsTheSame(@NonNull Trip a, @NonNull Trip b) {
                return a.getId() == b.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull Trip a, @NonNull Trip b) {
                return a.getMode() == b.getMode() && a.getDistanceKm() == b.getDistanceKm()
                        && a.getRoute().equals(b.getRoute()) && a.getStartMillis() == b.getStartMillis();
            }
        });
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemLegBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Trip t = getItem(position);
        Context c = h.b.getRoot().getContext();
        int color = SeverityStyle.color(c, t.getSeverity());

        h.b.line.setLineColor(color);
        h.b.textOrigin.setText(t.getOrigin());
        h.b.textStartTime.setText(Format.hour(t.getStartMillis(), zone));
        h.b.textDestination.setText(t.getDestination());
        h.b.textEndTime.setText(Format.hour(t.getEndMillis(), zone));
        ModeChips.styleMode(h.b.textMode, t.getMode());
        h.b.textInfo.setText(c.getString(R.string.km_in_minutes, Format.km(t.getDistanceKm()), Format.minutes(t.getDurationMin())));
        h.b.textKg.setText(Format.kg(t.getEmissionsKg()));
        h.b.textKg.setTextColor(SeverityStyle.textColor(c, t.getSeverity()));

        h.b.getRoot().setContentDescription(c.getString(R.string.leg_description, t.getRoute(),
                t.getMode().getLabel(), Format.kg(t.getEmissionsKg()), t.getSeverity().getLabel()));
        h.b.getRoot().setOnClickListener(v -> onClick.onClick(t));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemLegBinding b;

        Holder(ItemLegBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
