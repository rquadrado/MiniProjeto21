package pt.grupo21.pegada.ui.friends;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pt.grupo21.pegada.R;
import pt.grupo21.pegada.databinding.ItemAchievementBinding;
import pt.grupo21.pegada.domain.Achievement;

public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.Holder> {

    private final List<Achievement> items = new ArrayList<>();

    public void submit(List<Achievement> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemAchievementBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Achievement a = items.get(position);
        Context c = h.b.getRoot().getContext();
        boolean on = a.isUnlocked();

        h.b.badge.setBackgroundResource(on ? R.drawable.bg_badge : R.drawable.bg_badge_locked);
        ImageViewCompat.setImageTintList(h.b.icon, ColorStateList.valueOf(
                ContextCompat.getColor(c, on ? R.color.sev_limpo : R.color.text_3)));
        h.b.textTitle.setText(a.getTitle());
        h.b.textTitle.setTextColor(ContextCompat.getColor(c, on ? R.color.text : R.color.text_3));
        h.b.textDescription.setText(a.getDescription());
        h.b.getRoot().setContentDescription(c.getString(on ? R.string.achievement_on : R.string.achievement_off,
                a.getTitle(), a.getDescription()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemAchievementBinding b;

        Holder(ItemAchievementBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
