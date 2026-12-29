package com.mentalhealth.community.event;
import lombok.*;
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class PublicationCreeeEvent { private String publicationId; private String groupeId; private String auteurId; }
