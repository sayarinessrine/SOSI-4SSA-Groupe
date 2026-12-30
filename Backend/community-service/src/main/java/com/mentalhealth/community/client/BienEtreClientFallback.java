package com.mentalhealth.community.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Repli : la communauté continue de fonctionner même si le service Bien-être est en panne. */
@Slf4j
@Component
public class BienEtreClientFallback implements BienEtreClient {

    @Override
    public AnalyseStress maDerniereAnalyse() {
        log.warn("Service Bien-être indisponible : on propose les groupes populaires");
        return AnalyseStress.INDISPONIBLE;
    }
}
