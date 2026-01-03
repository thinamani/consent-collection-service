package com.gikabyte.cms.consentcollection.mapper;

import com.gikabyte.cms.consentcollection.model.entity.ConsentEntity;
import com.gikabyte.cms.consentcollection.model.enums.ConsentState;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ConsentMapper {

    public static ConsentEntity toConsentEntity(
            UUID consentId,
            UUID principalId,
            UUID policyVersionId
    ) {
        return ConsentEntity.builder()
                .consentId(consentId)
                .principalId(principalId)
                .policyVersionId(policyVersionId)
                .consentState(ConsentState.GRANTED)
                .grantedAt(OffsetDateTime.now())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }
}
