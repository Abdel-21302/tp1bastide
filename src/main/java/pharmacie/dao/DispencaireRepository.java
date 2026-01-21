package pharmacie.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pharmacie.entity.Commande;
import pharmacie.entity.Dispensaire;
import pharmacie.entity.Medicament;

public interface DispencaireRepository extends JpaRepository<Dispensaire, Integer> {

    List<Dispensaire> findByAdressePostaleRegion(String region);
}