package com.mentalhealth.community.exception;
import lombok.*; import java.time.LocalDateTime;
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ApiError { private int status; private String message; private LocalDateTime timestamp; private String path; }
