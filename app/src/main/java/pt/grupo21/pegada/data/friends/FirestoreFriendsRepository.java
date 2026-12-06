package pt.grupo21.pegada.data.friends;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import pt.grupo21.pegada.data.auth.CredentialsValidator;
import pt.grupo21.pegada.domain.Friend;
import pt.grupo21.pegada.domain.Ranking;
import pt.grupo21.pegada.domain.Stats;

/**
 * Liga com Cloud Firestore (plano gratuito Spark). Estrutura:
 * <pre>
 * league/{segunda-feira da semana}/members/{uid} → { name, kg, updatedAt }   (liga semanal)
 * totals/{uid}                                     → { name, kg, updatedAt }   (desde sempre)
 * </pre>
 * Só estes totais vão para a nuvem; as viagens ficam no telemóvel (Room).
 */
public class FirestoreFriendsRepository implements FriendsRepository {

    private static final int MAX_PLAYERS = 50;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    private List<Friend> week = Collections.emptyList();
    private List<Friend> total = Collections.emptyList();
    private ListenerRegistration weekRegistration;
    private ListenerRegistration totalRegistration;
    private String attachedUid;
    private String attachedWeek;

    public FirestoreFriendsRepository() {
        // Liga e desliga a escuta da liga conforme a sessão.
        auth.addAuthStateListener(a -> attach());
    }

    @Override
    public synchronized List<Friend> getFriends(Ranking.Period period) {
        return period == Ranking.Period.SEMANA ? week : total;
    }

    @Override
    public void publishMyTotals(double weekKg, double totalKg) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;
        attach(); // muda de semana à segunda-feira
        String name = displayName(user);

        Map<String, Object> weekDoc = new HashMap<>();
        weekDoc.put("name", name);
        weekDoc.put("kg", round(weekKg));
        weekDoc.put("updatedAt", FieldValue.serverTimestamp());
        db.collection("league").document(currentWeek()).collection("members").document(user.getUid()).set(weekDoc);

        Map<String, Object> totalDoc = new HashMap<>();
        totalDoc.put("name", name);
        totalDoc.put("kg", round(totalKg));
        totalDoc.put("updatedAt", FieldValue.serverTimestamp());
        db.collection("totals").document(user.getUid()).set(totalDoc);
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private void attach() {
        FirebaseUser user = auth.getCurrentUser();
        String uid = user == null ? null : user.getUid();
        String weekId = currentWeek();
        if (uid != null && uid.equals(attachedUid) && weekId.equals(attachedWeek)) return;

        if (weekRegistration != null) weekRegistration.remove();
        if (totalRegistration != null) totalRegistration.remove();
        weekRegistration = null;
        totalRegistration = null;
        attachedUid = uid;
        attachedWeek = weekId;

        if (uid == null) {
            synchronized (this) {
                week = Collections.emptyList();
                total = Collections.emptyList();
            }
            notifyListeners();
            return;
        }

        Query weekQuery = db.collection("league").document(weekId).collection("members")
                .orderBy("kg").limit(MAX_PLAYERS);
        weekRegistration = weekQuery.addSnapshotListener((snapshot, error) -> {
            if (error != null || snapshot == null) return; // sem ligação: fica o que já havia
            List<Friend> list = parse(snapshot, uid, true);
            synchronized (this) {
                week = list;
            }
            notifyListeners();
        });

        Query totalQuery = db.collection("totals").orderBy("kg").limit(MAX_PLAYERS);
        totalRegistration = totalQuery.addSnapshotListener((snapshot, error) -> {
            if (error != null || snapshot == null) return;
            List<Friend> list = parse(snapshot, uid, false);
            synchronized (this) {
                total = list;
            }
            notifyListeners();
        });
    }

    private static List<Friend> parse(QuerySnapshot snapshot, String myUid, boolean weekly) {
        List<Friend> list = new ArrayList<>();
        for (DocumentSnapshot d : snapshot.getDocuments()) {
            if (d.getId().equals(myUid)) continue;
            String name = d.getString("name");
            Double kg = d.getDouble("kg");
            if (name == null || kg == null) continue;
            list.add(weekly ? new Friend(name, kg, 0) : new Friend(name, 0, kg));
        }
        return Collections.unmodifiableList(list);
    }

    private static String currentWeek() {
        return Stats.mondayOf(LocalDate.now()).toString();
    }

    private static String displayName(FirebaseUser user) {
        String name = user.getDisplayName();
        if (name != null && !name.isEmpty()) return name;
        return user.getEmail() == null ? "Anónimo" : CredentialsValidator.nameFromEmail(user.getEmail());
    }

    private static double round(double kg) {
        return Math.round(kg * 100) / 100.0;
    }

    private void notifyListeners() {
        for (Listener l : listeners) l.onFriendsChanged();
    }
}
