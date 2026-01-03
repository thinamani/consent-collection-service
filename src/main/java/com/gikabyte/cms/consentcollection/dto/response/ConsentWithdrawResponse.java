package com.gikabyte.cms.consentcollection.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConsentWithdrawResponse {

    private UUID consentId;
    private String consentState;
    private OffsetDateTime withdrawnAt;

    // getters & setters
}
