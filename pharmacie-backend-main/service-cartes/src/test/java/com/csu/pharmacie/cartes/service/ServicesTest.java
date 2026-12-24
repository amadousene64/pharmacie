package com.csu.pharmacie.cartes.service;

import com.csu.pharmacie.entity.cartes.CarteBeneficiaire;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ServicesTest {

    private static CarteBeneficiaire carte(String numero, String code) {
        return CarteBeneficiaire.builder().numeroNormalise(numero).codeNormalise(code).build();
    }

    private static CarteBeneficiaire saisie(String agent, int jour) {
        return CarteBeneficiaire.builder().saisieCle(agent).dateEnregistrement(LocalDate.of(2026, 11, jour)).build();
    }

    @Test
    void doublonParNumeroPuisParCode() {
        CarteBeneficiaire connue = carte("SN1", "A1");
        Map<String, CarteBeneficiaire> numeros = Map.of("SN1", connue);
        Map<String, CarteBeneficiaire> codes = Map.of("A1", connue);
        assertSame(connue, ServiceImport.doublon(carte("SN1", "A9"), numeros, codes));
        assertSame(connue, ServiceImport.doublon(carte(null, "A1"), numeros, codes));
        assertNull(ServiceImport.doublon(carte("SN2", "A1"), numeros, codes), "une carte refaite a un nouveau numéro");
        assertNull(ServiceImport.doublon(carte(null, "A2"), numeros, codes));
    }

    @Test
    void lesJoursSeparesDeuxJoursAuPlusFormentUnGroupe() {
        List<CarteBeneficiaire> cartes = List.of(saisie("AWA", 1), saisie("AWA", 3), saisie("AWA", 5), saisie("AWA", 9), saisie("MODOU", 3));
        assertEquals(List.of(3, 1, 1), ServiceGroupes.parAgentEtJours(cartes, 2).stream().map(List::size).toList());
        assertEquals(List.of(1, 1, 1, 1, 1), ServiceGroupes.parAgentEtJours(cartes, 0).stream().map(List::size).toList());
    }

    @Test
    void lesDatesDeProductionSontLuesDansTousLesFormats() {
        LocalDate attendue = LocalDate.of(1990, 5, 4);
        assertEquals(attendue, LecteurProduction.date("04/05/1990"));
        assertEquals(attendue, LecteurProduction.date("4/5/1990 00:00"));
        assertEquals(attendue, LecteurProduction.date("1990-05-04T10:00:00"));
        assertNull(LecteurProduction.date("inconnue"));
    }

    @Test
    void uneReponseSansNomDeLaBaseSenCsuEstInattendue() throws Exception {
        ObjectMapper json = new ObjectMapper();
        assertNull(ClientBaseSenCsu.lire(json.readTree("{\"message\":\"ok\"}"), "A1"));
        Adherent lu = ClientBaseSenCsu.lire(json.readTree(
                "{\"prenom\":\"AWA\",\"nom\":\"FALL\",\"sexe\":\"FEMININ\",\"dateNaissance\":\"1980-01-02\",\"lienParente\":{\"libelle\":\"Épouse\"}}"), "A1");
        assertEquals("A1", lu.code());
        assertEquals("F", lu.sexe());
        assertEquals("Épouse", lu.qualite());
    }
}
