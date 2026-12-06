package pt.grupo21.pegada.ui.evolution;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.List;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.settings.SettingsRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Stats;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.MainThread;

/** Acumulado desde o primeiro dia, CO₂ evitado e evolução por semana, mês ou desde sempre. */
public class EvolutionViewModel extends ViewModel {

    private static final int MONTH_DAYS = 30;
    private static final int MAX_WEEKS = 12;

    private final AppContainer app = PegadaApp.container();
    private final TripRepository trips = app.tripRepository;
    private final SettingsRepository settings = app.settingsRepository;
    private final ZoneId zone = ZoneId.systemDefault();
    private final MutableLiveData<EvolutionState> state = new MutableLiveData<>();
    private final TripRepository.Listener tripsListener = this::refresh;
    private final SettingsRepository.Listener settingsListener = this::refresh;
    private EvolutionState.Period period = EvolutionState.Period.SEMANA;

    public EvolutionViewModel() {
        trips.addListener(tripsListener);
        settings.addListener(settingsListener);
        refresh();
    }

    public LiveData<EvolutionState> getState() {
        return state;
    }

    public void setPeriod(EvolutionState.Period p) {
        if (p == period) return;
        period = p;
        refresh();
    }

    private void refresh() {
        List<Trip> all = trips.getAll();
        LocalDate today = LocalDate.now(zone);
        long firstUse = trips.getFirstUseMillis();
        double weekly = settings.getWeeklyGoalKg();
        double daily = weekly / 7.0;

        double[] values;
        String[] labels;
        double goal;
        int todayIndex;
        int futureFrom;
        boolean perWeek = false;
        List<Trip> inPeriod;
        Double change;

        switch (period) {
            case MES: {
                values = Stats.dailyTotals(all, today, MONTH_DAYS, zone);
                labels = new String[MONTH_DAYS];
                for (int i = 0; i < MONTH_DAYS; i++) {
                    // Etiqueta em hoje e a cada 5 dias para trás.
                    if ((MONTH_DAYS - 1 - i) % 5 == 0) {
                        labels[i] = String.valueOf(today.minusDays(MONTH_DAYS - 1 - i).getDayOfMonth());
                    }
                }
                goal = daily;
                todayIndex = MONTH_DAYS - 1;
                futureFrom = MONTH_DAYS;
                inPeriod = Stats.tripsBetween(all, today.minusDays(MONTH_DAYS - 1), today, zone);
                List<Trip> previous = Stats.tripsBetween(all, today.minusDays(2 * MONTH_DAYS - 1),
                        today.minusDays(MONTH_DAYS), zone);
                change = Stats.changePercent(Stats.totalKg(inPeriod), Stats.totalKg(previous));
                break;
            }
            case TOTAL: {
                perWeek = true;
                LocalDate firstMonday = Stats.mondayOf(Stats.dayOf(firstUse, zone));
                LocalDate thisMonday = Stats.mondayOf(today);
                int weeks = (int) ((thisMonday.toEpochDay() - firstMonday.toEpochDay()) / 7) + 1;
                weeks = Math.max(1, Math.min(MAX_WEEKS, weeks));
                values = new double[weeks];
                labels = new String[weeks];
                for (int w = 0; w < weeks; w++) {
                    LocalDate monday = thisMonday.minusWeeks(weeks - 1 - w);
                    values[w] = Stats.totalKg(Stats.tripsBetween(all, monday, monday.plusDays(6), zone));
                    labels[w] = monday.getDayOfMonth() + "/" + monday.getMonthValue();
                }
                goal = weekly;
                todayIndex = weeks - 1;
                futureFrom = weeks;
                inPeriod = all;
                change = null;
                break;
            }
            default: {
                // Semana de calendário: segunda a domingo, com os dias que faltam vazios.
                LocalDate monday = Stats.mondayOf(today);
                values = Stats.dailyTotals(all, monday.plusDays(6), 7, zone);
                labels = new String[7];
                for (int i = 0; i < 7; i++) {
                    labels[i] = monday.plusDays(i).getDayOfWeek()
                            .getDisplayName(TextStyle.NARROW, Format.PT).toUpperCase(Format.PT);
                }
                goal = daily;
                todayIndex = today.getDayOfWeek().getValue() - 1;
                futureFrom = todayIndex + 1;
                inPeriod = Stats.tripsBetween(all, monday, today, zone);
                // Compara com os mesmos dias da semana passada.
                List<Trip> previous = Stats.tripsBetween(all, monday.minusWeeks(1), today.minusWeeks(1), zone);
                change = Stats.changePercent(Stats.totalKg(inPeriod), Stats.totalKg(previous));
            }
        }

        MainThread.publish(state, new EvolutionState(period, Stats.totalKg(all), Stats.avoidedKg(all),
                Stats.kmWithoutEmissions(all), firstUse, change, values, labels, goal, todayIndex, futureFrom,
                perWeek, Stats.totalKg(inPeriod), weekly, Stats.byMode(inPeriod), Stats.kmByMode(inPeriod)));
    }

    @Override
    protected void onCleared() {
        trips.removeListener(tripsListener);
        settings.removeListener(settingsListener);
    }
}
