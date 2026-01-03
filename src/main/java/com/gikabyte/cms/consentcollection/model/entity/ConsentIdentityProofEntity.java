package com.gikabyte.cms.consentcollection.model.entity;

import tools.jackson.databind.JsonNode;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("table_consent_identity_proofs")
public class ConsentIdentityProofEntity {

    @Id
    private UUID consentId;

    private UUID principalId;

    @Column("identity_docs")
    private JsonNode identityDocs; // ✅ tools.jackson JsonNode

    private String verificationStatus;
    private OffsetDateTime createdAt;
}
