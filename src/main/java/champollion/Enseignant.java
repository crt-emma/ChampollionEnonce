package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private final Map<UE, ServicePrevu> enseignements = new HashMap<>();

    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total += s.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0;
        }
        return (int) Math.round(s.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            enseignements.put(ue, new ServicePrevu(ue, volumeCM, volumeTD, volumeTP));
        } else {
            s.ajoute(volumeCM, volumeTD, volumeTP);
        }
    }

    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    public void ajouteIntervention(Intervention inter) {
        UE ue = inter.getMatiere();
        if (!enseignements.containsKey(ue)) {
            throw new IllegalArgumentException("L'enseignant n'enseigne pas dans cette UE");
        }
        if (inter.getDuree() > resteAPlanifier(ue, inter.getType())) {
            throw new IllegalArgumentException("Cette intervention dépasse le service prévu");
        }
        interventionsPlanifiees.add(inter);
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0;
        }
        int planifie = 0;
        for (Intervention i : interventionsPlanifiees) {
            if (!i.isAnnulee() && i.getMatiere() == ue && i.getType() == type) {
                planifie += i.getDuree();
            }
        }
        return s.getVolume(type) - planifie;
    }

}