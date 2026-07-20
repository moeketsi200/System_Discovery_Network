package com.sdn.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterSystemRequest {

    @NotBlank(message = "System name is required")
    private String name;

    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Version is required")
    private String version;

    @NotBlank(message = "Endpoint URL is required")
    @Pattern(regexp = "^https?://.*", message = "Endpoint URL must start with http:// or https://")
    private String endpointUrl;

    @NotEmpty(message = "At least one system capability is required")
    @Valid
    private List<CapabilityRequest> capabilities;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CapabilityRequest {
        @NotBlank(message = "Capability name is required")
        private String name;

        @NotBlank(message = "Capability type is required (e.g. REST, SOAP, WEBSOCKET)")
        private String type;

        @NotBlank(message = "Protocol is required (e.g. HTTP, HTTPS, WS)")
        private String protocol;

        @NotBlank(message = "Data format is required (e.g. JSON, XML)")
        private String dataFormat;

        @NotBlank(message = "Endpoint path is required")
        private String endpointPath;

        @NotBlank(message = "Request method is required (e.g. GET, POST)")
        private String requestMethod;

        private String schemaDefinition; // JSON string format

        @NotBlank(message = "Security type is required (e.g. NONE, API_KEY, JWT, OAUTH2)")
        private String securityType;
    }
}
