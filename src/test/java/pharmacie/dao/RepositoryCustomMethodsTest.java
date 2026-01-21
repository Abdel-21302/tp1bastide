package pharmacie.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import pharmacie.entity.*;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class RepositoryCustomMethodsTest {

    @Autowired
    private MedicamentRepository medicamentRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private LigneRepository ligneCommandeRepository;

    @Autowired
    private DispencaireRepository dispensaireRepository;

    // --------------------------------------------------
    // 1️⃣ Un médicament sans catégorie est interdit
    // --------------------------------------------------
    @Test
    void unMedicamentSansCategorieEstInterdit() {
        Medicament m = new Medicament();
        m.setNom("Doliprane");

        assertThrows(
            DataIntegrityViolationException.class,
            () -> medicamentRepository.saveAndFlush(m),
            "Should not save Medicament without Categorie"
        );
    }

    // --------------------------------------------------
    // 2️⃣ Supprimer une catégorie sans médicaments
    // --------------------------------------------------
    @Test
    void supprimerCategorieSansMedicamentsEstAutorise() {
        Categorie c = new Categorie();
        c.setLibelle("CategorieVide");
        categorieRepository.saveAndFlush(c);

        assertDoesNotThrow(() -> {
            categorieRepository.delete(c);
            categorieRepository.flush();
        });
    }

    // --------------------------------------------------
    // 3️⃣ Supprimer une catégorie avec médicaments interdit
    // --------------------------------------------------
    @Test
    void supprimerCategorieAvecMedicamentsEstInterdit() {
        Categorie c = new Categorie();
        c.setLibelle("CategorieAvecMedocs");
        categorieRepository.saveAndFlush(c);

        Medicament m = new Medicament();
        m.setNom("MedocTest");
        m.setCategorie(c);
        medicamentRepository.saveAndFlush(m);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> {
                categorieRepository.delete(c);
                categorieRepository.flush();
            }
        );
    }

    // --------------------------------------------------
    // 4️⃣ Supprimer une commande supprime ses lignes
    // --------------------------------------------------
    @Test
    void supprimerCommandeSupprimeSesLignes() {
        Commande commande = new Commande();
        commandeRepository.saveAndFlush(commande);

        LigneCommande ligne = new LigneCommande();
        ligne.setCommande(commande);
        ligneCommandeRepository.saveAndFlush(ligne);

        commandeRepository.delete(commande);
        commandeRepository.flush();

        assertTrue(ligneCommandeRepository.findAll().isEmpty());
    }

    // --------------------------------------------------
    // 5️⃣ Supprimer un dispensaire supprime ses commandes
    // --------------------------------------------------
    @Test
    void supprimerDispensaireSupprimeSesCommandes() {
        Dispensaire d = new Dispensaire();
        dispensaireRepository.saveAndFlush(d);

        Commande c = new Commande();
        c.setDispensaire(d);
        commandeRepository.saveAndFlush(c);

        dispensaireRepository.delete(d);
        dispensaireRepository.flush();

        assertTrue(commandeRepository.findAll().isEmpty());
    }
}
