package champollion;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;
		
	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");		
		salle = new Salle("A12", 40);
	}
	

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
                        "Un nouvel enseignant doit avoir 0 heures prévues");
	}
	
	@Test
	public void testAjouteHeures() {
                // 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
                        "L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);
                
		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
                         "L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");		
		
	}

	private Intervention creerIntervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(new Date(), duree, 10, salle, ue, type);
	}

	@Test
	public void testCalculHeures() {
		// 15 + 10 + 7.5 = 32.5 -> 33
		untel.ajouteEnseignement(uml, 10, 10, 10);
		assertEquals(33, untel.heuresPrevuesPourUE(uml));

		untel.ajouteEnseignement(java, 2, 0, 0);
		assertEquals(36, untel.heuresPrevues());
	}

	@Test
	public void testSousService() {
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService());

		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService());
	}

	@Test
	public void testUEInconnue() {
		assertEquals(0, untel.heuresPrevuesPourUE(java));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.CM));
	}

	@Test
	public void testResteAPlanifier() {
		untel.ajouteEnseignement(uml, 10, 20, 0);
		untel.ajouteEnseignement(java, 0, 10, 0);

		untel.ajouteIntervention(creerIntervention(uml, TypeIntervention.CM, 2));
		untel.ajouteIntervention(creerIntervention(java, TypeIntervention.TD, 3));

		assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testDepassementService() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(creerIntervention(uml, TypeIntervention.TD, 3));

		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(creerIntervention(uml, TypeIntervention.TD, 2)));
	}

	@Test
	public void testInterventionHorsService() {
		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(creerIntervention(java, TypeIntervention.TD, 2)));
	}

	@Test
	public void testInterventionAnnulee() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		Intervention i = creerIntervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(i);
		assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.TD));

		i.annule();
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}
	
}