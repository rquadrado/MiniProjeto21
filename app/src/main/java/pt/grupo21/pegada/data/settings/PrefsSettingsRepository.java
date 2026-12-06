package pt.grupo21.pegada.data.settings;

import android.content.SharedPreferences;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** A meta semanal, guardada no telemóvel em SharedPreferences (um único valor: não precisa de tabela). */
public class PrefsSettingsRepository implements SettingsRepository {

    private static final String KEY_WEEKLY_GOAL = "weekly_goal_kg";

    private final SharedPreferences prefs;
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    public PrefsSettingsRepository(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    @Override
    public double getWeeklyGoalKg() {
        return prefs.getFloat(KEY_WEEKLY_GOAL, (float) InMemorySettingsRepository.DEFAULT_WEEKLY_GOAL_KG);
    }

    @Override
    public void setWeeklyGoalKg(double kg) {
        double clamped = Math.max(InMemorySettingsRepository.MIN_WEEKLY_GOAL_KG,
                Math.min(InMemorySettingsRepository.MAX_WEEKLY_GOAL_KG, kg));
        if ((float) clamped == (float) getWeeklyGoalKg()) return;
        prefs.edit().putFloat(KEY_WEEKLY_GOAL, (float) clamped).apply();
        for (Listener l : listeners) l.onSettingsChanged();
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }
}
