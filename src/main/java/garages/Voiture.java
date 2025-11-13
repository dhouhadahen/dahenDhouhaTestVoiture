package garages;

import java.io.PrintStream;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/**
 * Représente une voiture qui peut être stationnée dans des garages.
 */
@RequiredArgsConstructor
@ToString
public class Voiture {

	@Getter
	@NonNull
	private final String immatriculation;
	@ToString.Exclude // On ne veut pas afficher les stationnements dans toString
	private final List<Stationnement> myStationnements = new LinkedList<>();

	/**
	 * Fait rentrer la voiture au garage
	 * Précondition : la voiture ne doit pas être déjà dans un garage
	 *
	 * @param g le garage où la voiture va stationner
	 * @throws IllegalStateException Si déjà dans un garage
	 */
	public void entreAuGarage(Garage g) throws IllegalStateException {
		// Précondition : la voiture ne doit pas être déjà dans un garage
		if (estDansUnGarage()) {
			throw new IllegalStateException("La voiture est déjà dans un garage, elle doit en sortir d'abord.");
		}

		Stationnement s = new Stationnement(this, g);
		myStationnements.add(s);
	}

	/**
	 * Fait sortir la voiture du garage
	 * Précondition : la voiture doit être dans un garage
	 *
	 * @throws IllegalStateException si la voiture n'est pas dans un garage
	 */
	public void sortDuGarage() throws IllegalStateException {
		// Précondition : la voiture doit être dans un garage
		if (!estDansUnGarage()) {
			throw new IllegalStateException("La voiture n'est pas dans un garage, elle ne peut pas en sortir.");
		}

		// Trouver le dernier stationnement de la voiture
		Stationnement dernierStationnement = myStationnements.get(myStationnements.size() - 1);
		
		// Terminer ce stationnement
		dernierStationnement.terminer();
	}

	/**
	 * Calcule l'ensemble des garages visités par cette voiture
	 *
	 * @return l'ensemble des garages visités par cette voiture
	 */
	public Set<Garage> garagesVisites() {
		return myStationnements.stream()
			   .map(Stationnement::getGarageVisite) // On récupère le garage pour chaque stationnement
			   .collect(Collectors.toSet()); // On collecte dans un Set pour avoir des éléments uniques
	}

	/**
	 * Détermine si la voiture est actuellement dans un garage
	 *
	 * @return vrai si la voiture est dans un garage, faux sinon
	 */
	public boolean estDansUnGarage() {
		// Vrai si il y a des stationnements et le dernier stationnement est en cours
		if (myStationnements.isEmpty()) {
			return false;
		}
		
		// On récupère le dernier stationnement
		Stationnement dernierStationnement = myStationnements.get(myStationnements.size() - 1);
		
		// On vérifie s'il est en cours
		return dernierStationnement.estEnCours();
	}

	/**
	 * Pour chaque garage visité, imprime le nom de ce garage suivi de la liste des
	 * stationnements dans ce garage
	 * <br>
	 * Exemple :
	 *
	 * <pre>
	 * Garage(name=Universite Champollion Albi):
	 * Stationnement{ entree=13/11/2024, sortie=13/11/2024 }
	 * Garage(name=ISIS Castres):
	 * Stationnement{ entree=13/11/2024, sortie=13/11/2024 }
	 * Stationnement{ entree=13/11/2024, en cours }
	 * </pre>
	 *
	 * @param out l'endroit où imprimer (ex: System.out pour imprimer dans la
	 * console)
	 */

	public void imprimeStationnements(PrintStream out) {
		// 1. On récupère l'ensemble des garages visités
		Set<Garage> garages = this.garagesVisites();

		// 2. Pour chaque garage
		for (Garage g : garages) {
			// Imprimer le nom du garage (sa méthode toString())
			out.printf("%s:\n", g.toString());

			// Filtrer et imprimer les stationnements pour ce garage
			myStationnements.stream()
					.filter(s -> s.getGarageVisite().equals(g)) // On filtre les stationnements de ce garage
					.forEach(s -> out.printf("\t%s\n", s.toString())); // On imprime la représentation du stationnement avec une tabulation
		}
	}

}