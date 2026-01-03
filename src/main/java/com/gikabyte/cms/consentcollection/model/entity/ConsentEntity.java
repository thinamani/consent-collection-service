package com.gikabyte.cms.consentcollection.model.entity;

import com.gikabyte.cms.consentcollection.model.enums.ConsentState;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("table_consents")
public class ConsentEntity {

    @Id
    private UUID consentId;

    private UUID principalId;
    private UUID policyVersionId;

    private ConsentState consentState;

    private OffsetDateTime grantedAt;
    private String withdrawnBy;
    private OffsetDateTime withdrawnAt;
    private OffsetDateTime expiryAt;
    
    private String withdrawalReason;
    
    private String createdBy;
    private OffsetDateTime createdAt;

    private String updatedBy;
    private OffsetDateTime updatedAt;
}
