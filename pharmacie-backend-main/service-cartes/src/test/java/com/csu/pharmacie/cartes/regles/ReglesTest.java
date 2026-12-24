package com.csu.pharmacie.cartes.regles;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Règles métier de la spécification SEN-CSU v27, reprises à l'identique. */
class ReglesTest {

    private final Adresses adresses = new Adresses(List.of("THIES", "MBOUR", "TIVAOUANE", "THIES NORD", "THIES EST"));

    @Test
    void leNomSeCompareSansAccentNiCasseNiOrdre() {
        assertEquals(Normalisation.cleNom("Sam", "Oumou"), Normalisation.cleNom("OUMOU", "SAM"));
        assertEquals(Normalisation.cleNom("Aïssata", "Sœur"), Normalisation.cleNom("SOEUR  aissata"));
    }

    @Test
    void leTelephoneGardeNeufChiffres() {
        assertEquals("771234567", Normalisation.telephone("+221 77 123 45 67"));
        assertEquals("771234567", Normalisation.telephone("77 123 45 67"));
        assertNull(Normalisation.telephone("1234"));
        assertTrue(Normalisation.mobileValide("70 123 45 67"));
        assertFalse(Normalisation.mobileValide("33 123 45 67"));
    }

    @Test
    void leNinAUnFormatPrecis() {
        assertTrue(Normalisation.ninValide("1756197500122"));
        assertFalse(Normalisation.ninValide("3756197500122"));
        assertFalse(Normalisation.ninValide("1756187500122"));
        assertFalse(Normalisation.ninValide("175619750012"));
    }

    @Test
    void lesFautesDeFrappeSontTolerees() {
        assertTrue(adresses.proches("Quartier Tefess", "TEFES"));
        assertTrue(adresses.proches("Qrt Teffesse", "tefess"));
        assertTrue(adresses.proches("Grand Standing", "Standing Grand Thies"));
        assertFalse(adresses.proches("Médina", "Escale"));
    }

    @Test
    void deuxQuartiersDUneMemeVilleRestentDistincts() {
        assertFalse(adresses.proches("Medina Thies", "Escale Thies"));
        assertTrue(adresses.proches("Thiès", "Thiès Est"));
        assertTrue(adresses.proches("Mbour", "mbour"));
    }

    @Test
    void desNumerosDifferentsSontDesLieuxDifferents() {
        assertFalse(adresses.proches("Cité 12", "Cité 13"));
        assertFalse(adresses.proches("Parcelles Unité 3", "Parcelles Unité 5"));
    }

    @Test
    void seulUnChefDeFamilleEstAdherent() {
        assertTrue(QualiteAdherent.estACharge("Fils"));
        assertTrue(QualiteAdherent.estACharge("2e Épouse"));
        assertFalse(QualiteAdherent.estACharge("Chef de famille"));
        assertFalse(QualiteAdherent.estACharge("Adhérent"));
        assertFalse(QualiteAdherent.estACharge(null));
    }

    @Test
    void lesFeuillesInconnuSontReconnues() {
        assertTrue(FeuillesInconnu.estInconnu("Inconnu 2"));
        assertTrue(FeuillesInconnu.estInconnu("VIDE"));
        assertTrue(FeuillesInconnu.estInconnu("Fall Cheikh"));
        assertFalse(FeuillesInconnu.estInconnu("Awa Ndiaye"));
    }

    @Test
    void lesColonnesSontReconnuesParSynonyme() {
        Map<ColonnesProduction, Integer> positions = ColonnesProduction.reperer(
                List.of("Prénoms", "NOM", "Code d'immatriculation", "STATUT_CARTE", "Saisie par Nom", "N° Adhésion"));
        assertEquals(0, positions.get(ColonnesProduction.PRENOM));
        assertEquals(1, positions.get(ColonnesProduction.NOM));
        assertEquals(2, positions.get(ColonnesProduction.CODE));
        assertEquals(3, positions.get(ColonnesProduction.STATUT));
        assertEquals(4, positions.get(ColonnesProduction.SAISIE_NOM));
        assertEquals(5, positions.get(ColonnesProduction.FAMILLE));
        assertFalse(positions.containsKey(ColonnesProduction.NUMERO));
    }
}
