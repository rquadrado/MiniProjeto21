package pt.grupo21.pegada;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.FirebaseApp;

import pt.grupo21.pegada.data.auth.AuthRepository;
import pt.grupo21.pegada.data.auth.FirebaseAuthRepository;
import pt.grupo21.pegada.data.auth.InMemoryAuthRepository;
import pt.grupo21.pegada.data.auth.PasswordHasher;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.challenges.RoomChallengeRepository;
import pt.grupo21.pegada.data.detection.TripDetector;
import pt.grupo21.pegada.data.friends.FirestoreFriendsRepository;
import pt.grupo21.pegada.data.friends.FriendsRepository;
import pt.grupo21.pegada.data.friends.InMemoryFriendsRepository;
import pt.grupo21.pegada.data.friends.LeagueSync;
import pt.grupo21.pegada.data.local.AppDatabase;
import pt.grupo21.pegada.data.settings.PrefsSettingsRepository;
import pt.grupo21.pegada.data.settings.SettingsRepository;
import pt.grupo21.pegada.data.trips.RoomTripRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.ui.notifications.TripNotifier;

/**
 * Cria as dependências num só sítio.
 * <ul>
 *   <li>Viagens e desafios: Room (SQLite no telemóvel).</li>
 *   <li>Meta semanal e data de início: SharedPreferences.</li>
 *   <li>Contas: Firebase Authentication. Liga: Cloud Firestore (só totais semanais).</li>
 * </ul>
 * Sem google-services.json, a app continua a funcionar com contas e liga de exemplo em memória.
 */
public final class AppContainer {

    /** Conta de demonstração: o botão "Entrar com conta de teste" cria-a se ainda não existir. */
    public static final String DEMO_EMAIL = "demo@pegada.app";
    public static final String DEMO_PASSWORD = "pegada123";

    public final TripRepository tripRepository;
    public final AuthRepository authRepository;
    public final FriendsRepository friendsRepository;
    public final SettingsRepository settingsRepository;
    public final ChallengeRepository challengeRepository;
    public final TripDetector tripDetector;
    public final LeagueSync leagueSync;
    /** true quando o Firebase está configurado (há google-services.json). */
    public final boolean firebaseEnabled;

    AppContainer(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("pegada", Context.MODE_PRIVATE);
        AppDatabase db = AppDatabase.get(context);

        tripRepository = new RoomTripRepository(db.tripDao(), prefs, true);
        challengeRepository = new RoomChallengeRepository(db.challengeDao());
        settingsRepository = new PrefsSettingsRepository(prefs);

        firebaseEnabled = !FirebaseApp.getApps(context).isEmpty();
        if (firebaseEnabled) {
            authRepository = new FirebaseAuthRepository();
            friendsRepository = new FirestoreFriendsRepository();
        } else {
            authRepository = new InMemoryAuthRepository(new PasswordHasher());
            friendsRepository = new InMemoryFriendsRepository();
        }
        leagueSync = new LeagueSync(tripRepository, friendsRepository);
        leagueSync.start();

        tripDetector = new TripDetector(tripRepository, challengeRepository);
        TripNotifier.createChannels(context);
        tripDetector.addDetectionListener(new TripNotifier(context, tripRepository, challengeRepository));
    }
}
