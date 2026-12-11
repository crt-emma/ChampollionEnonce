package champollion;

public class ServicePrevu {
	// TODO : implémenter cette classe

	private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        this.ue = ue;
        ajoute(volumeCM, volumeTD, volumeTP);
    }

    /** Ajoute des heures à ce service */
    public void ajoute(int cm, int td, int tp) {
        if (cm < 0 || td < 0 || tp < 0) {
            throw new IllegalArgumentException("Les volumes doivent être positifs");
        }
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    public UE getUe() { return ue; }
    public int getVolumeCM() { return volumeCM; }
    public int getVolumeTD() { return volumeTD; }
    public int getVolumeTP() { return volumeTP; }

    /** Volume prévu pour un type d'intervention donné */
    public int getVolume(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    /** Total en heures "équivalent TD" (pas encore arrondi) */
    public double equivalentTD() {
        return 1.5 * volumeCM + volumeTD + 0.75 * volumeTP;
    }
}



