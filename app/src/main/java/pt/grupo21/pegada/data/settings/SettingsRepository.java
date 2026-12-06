package pt.grupo21.pegada.data.settings;

/** Preferências do utilizador. Por agora só a meta semanal de CO₂. */
public interface SettingsRepository {

    interface Listener {
        void onSettingsChanged();
    }

    double getWeeklyGoalKg();

    void setWeeklyGoalKg(double kg);

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
