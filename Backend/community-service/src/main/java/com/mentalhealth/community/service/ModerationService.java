package com.mentalhealth.community.service;

import com.mentalhealth.community.config.ReglesCommunaute;
import com.mentalhealth.community.exception.ContenuRefuseException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Modération automatique, avec les règles du Config Server. */
@Service
@RequiredArgsConstructor
public class ModerationService {

    private final ReglesCommunaute regles;

    /** Refuse un texte qui contient un mot interdit. On compare des mots entiers, sans tenir compte des accents ni des majuscules. */
    public void verifier(String texte) {
        List<String> mots = Arrays.asList(simplifier(texte).split("[^\\p{L}\\p{N}]+"));
        for (String interdit : regles.getMotsInterdits()) {
            if (mots.contains(simplifier(interdit))) {
                throw new ContenuRefuseException("Votre message contient un mot contraire à la charte : « " + interdit + " »");
            }
        }
    }

    public boolean seuilAtteint(int nombreSignalements) {
        return nombreSignalements >= regles.getSeuilSignalements();
    }

    /** "Imbécile" devient "imbecile". */
    private static String simplifier(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
