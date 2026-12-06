package pt.grupo21.pegada.data.settings;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Preferências em memória (ainda não há base de dados). */
public class InMemorySettingsRepository implements SettingsRepository {

    public static final double DEFAULT_WEEKLY_GOAL_KG = 14.0;
    public static final double MIN_WEEKLY_GOAL_KG = 5.0;
    public static final double MAX_WEEKLY_GOAL_KG = 40.0;

    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private volatile double weeklyGoalKg = DEFAULT_WEEKLY_GOAL_KG;

    @Override
    public double getWeeklyGoalKg() {
        return weeklyGoalKg;
    }

    @Override
    public void setWeeklyGoalKg(double kg) {
        double clamped = Math.max(MIN_WEEKLY_GOAL_KG, Math.min(MAX_WEEKLY_GOAL_KG, kg));
        if (clamped == weeklyGoalKg) return;
        weeklyGoalKg = clamped;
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
