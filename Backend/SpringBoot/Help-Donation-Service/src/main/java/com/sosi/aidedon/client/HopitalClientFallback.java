package com.sosi.aidedon.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Repli si le service Médical ne répond pas : on donne le numéro du SAMU.
 * Une urgence ne doit jamais être bloquée par la panne d'un autre service.
 */
@Component
public class HopitalClientFallback implements HopitalClient {

    private static final Logger log = LoggerFactory.getLogger(HopitalClientFallback.class);

    @Override
    public List<HopitalDto> hopitaux(boolean serviceUrgenceDispo) {
        log.warn("Service Médical indisponible : repli sur le SAMU (190)");
        return List.of(HopitalDto.SAMU);
    }
}
