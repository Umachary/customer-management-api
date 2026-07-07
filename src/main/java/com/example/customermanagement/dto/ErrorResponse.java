package com.example.customermanagement.dto;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ErrorResponse {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> validationErrors;
}
