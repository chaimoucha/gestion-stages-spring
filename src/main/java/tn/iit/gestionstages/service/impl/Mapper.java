package tn.iit.gestionstages.service.impl;

import tn.iit.gestionstages.domain.*;
import tn.iit.gestionstages.dto.*;

import java.util.Comparator;

/**
 * Conversions entite <-> DTO. Utilise uniquement par les services (dans une transaction).
 */
final class Mapper {

    private Mapper() {
    }

    // ---------- Noms ----------

    static String nomComplet(Etudiant e) {
        return e == null ? null : e.getPrenom() + " " + e.getNom();
    }

    static String nomComplet(Enseignant e) {
        return e == null ? null : e.getPrenom() + " " + e.getNom();
    }

    // ---------- Entite -> Response ----------

    static EtudiantResponse toEtudiantResponse(Etudiant e) {
        Enseignant enc = e.getEncadrant();
        return new EtudiantResponse(
                e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(), e.getEmail(),
                e.getFiliere(), e.getNiveau(),
                enc == null ? null : enc.getId(), nomComplet(enc),
                e.getStage() == null ? null : e.getStage().getId());
    }

    static EnseignantResponse toEnseignantResponse(Enseignant e) {
        return new EnseignantResponse(
                e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getGrade(), e.getDepartement(),
                e.getEtudiants().size());
    }

    static EntrepriseResponse toEntrepriseResponse(Entreprise e) {
        return new EntrepriseResponse(
                e.getId(), e.getNom(), e.getSecteur(), e.getAdresse(), e.getVille(), e.getEmail(),
                e.getTelephone(), e.getStages().size());
    }

    static StageResponse toStageResponse(Stage s) {
        Etudiant et = s.getEtudiant();
        Enseignant enc = et.getEncadrant();
        int pourcentage = s.getAvancements().stream()
                .max(Comparator.comparing(Avancement::getDateDeclaration).thenComparing(Avancement::getId,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(Avancement::getPourcentage)
                .orElse(0);
        return new StageResponse(
                s.getId(), s.getSujet(), s.getDescription(), s.getDateDebut(), s.getDateFin(),
                s.getTuteurEntreprise(), s.getStatut(),
                et.getId(), nomComplet(et),
                s.getEntreprise().getId(), s.getEntreprise().getNom(),
                enc == null ? null : enc.getId(), nomComplet(enc),
                pourcentage);
    }

    static EtapeResponse toEtapeResponse(EtapeProgression e) {
        return new EtapeResponse(
                e.getId(), e.getTitre(), e.getDescription(), e.getOrdre(), e.getDateEcheance(),
                e.getStatut(), e.getDateValidation(), e.getCommentaireValidation(), e.getStage().getId());
    }

    static ReunionResponse toReunionResponse(ReunionSuivi r) {
        return new ReunionResponse(
                r.getId(), r.getDateHeure(), r.getLieu(), r.getOrdreDuJour(), r.getCompteRendu(),
                r.getStatut(), r.getStage().getId(), nomComplet(r.getStage().getEtudiant()));
    }

    static ObservationResponse toObservationResponse(Observation o) {
        return new ObservationResponse(
                o.getId(), o.getContenu(), o.getType(), o.getDateCreation(), o.getStage().getId(),
                o.getAuteur().getId(), nomComplet(o.getAuteur()));
    }

    static AvancementResponse toAvancementResponse(Avancement a) {
        EtapeProgression etape = a.getEtape();
        return new AvancementResponse(
                a.getId(), a.getDateDeclaration(), a.getDescription(), a.getPourcentage(),
                a.getStage().getId(),
                etape == null ? null : etape.getId(), etape == null ? null : etape.getTitre());
    }

    static LivrableResponse toLivrableResponse(Livrable l) {
        return new LivrableResponse(
                l.getId(), l.getTitre(), l.getDescription(), l.getLien(), l.getDateDepot(), l.getStage().getId());
    }

    // ---------- Request -> Entite (copie des champs simples) ----------

    static void copier(EtudiantRequest r, Etudiant e) {
        e.setMatricule(r.matricule().trim());
        e.setNom(r.nom().trim());
        e.setPrenom(r.prenom().trim());
        e.setEmail(r.email().trim().toLowerCase());
        e.setFiliere(r.filiere());
        e.setNiveau(r.niveau());
    }

    static void copier(EnseignantRequest r, Enseignant e) {
        e.setNom(r.nom().trim());
        e.setPrenom(r.prenom().trim());
        e.setEmail(r.email().trim().toLowerCase());
        e.setGrade(r.grade());
        e.setDepartement(r.departement());
    }

    static void copier(EntrepriseRequest r, Entreprise e) {
        e.setNom(r.nom().trim());
        e.setSecteur(r.secteur());
        e.setAdresse(r.adresse());
        e.setVille(r.ville());
        e.setEmail(r.email());
        e.setTelephone(r.telephone());
    }

    static void copier(StageRequest r, Stage s) {
        s.setSujet(r.sujet().trim());
        s.setDescription(r.description());
        s.setDateDebut(r.dateDebut());
        s.setDateFin(r.dateFin());
        s.setTuteurEntreprise(r.tuteurEntreprise());
    }

    static void copier(EtapeRequest r, EtapeProgression e) {
        e.setTitre(r.titre().trim());
        e.setDescription(r.description());
        e.setOrdre(r.ordre());
        e.setDateEcheance(r.dateEcheance());
    }

    static void copier(ReunionRequest r, ReunionSuivi reunion) {
        reunion.setDateHeure(r.dateHeure());
        reunion.setLieu(r.lieu());
        reunion.setOrdreDuJour(r.ordreDuJour());
    }

    static void copier(LivrableRequest r, Livrable l) {
        l.setTitre(r.titre().trim());
        l.setDescription(r.description());
        l.setLien(r.lien().trim());
    }
}
