package com.sdn.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "capabilities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Capability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_profile_id", nullable = false)
    @JsonIgnore
    private SystemProfile systemProfile;

    @Column(nullable = false)
    private String name;

    private String type;           // e.g. "REST", "SOAP", "WEBSOCKET", "GRPC"
    private String protocol;       // e.g. "HTTP", "HTTPS", "WS", "WSS"
    private String dataFormat;     // e.g. "JSON", "XML", "PROTOBUF"

    @Column(name = "endpoint_path")
    private String endpointPath;   // e.g. "/api/v1/users"

    @Column(name = "request_method")
    private String requestMethod;  // e.g. "GET", "POST", "PUT", "DELETE"

    @Lob
    @Column(name = "schema_definition", length = 4000)
    private String schemaDefinition; // JSON representing input/output schemas

    @Column(name = "security_type")
    private String securityType;   // e.g. "NONE", "API_KEY", "JWT", "OAUTH2"
}
