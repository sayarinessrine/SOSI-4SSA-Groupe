package com.mentalhealth.community.dto;

import java.util.List;

/** Règles de la communauté, telles que le Config Server les fournit en ce moment. */
public record ReglesResponse(String messageBienvenue, int seuilSignalements, List<String> motsInterdits) {
}
