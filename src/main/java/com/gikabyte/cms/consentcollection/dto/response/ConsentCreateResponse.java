package com.gikabyte.cms.consentcollection.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
public class ConsentCreateResponse {

    private UUID consentId;
    private String status;
    private OffsetDateTime createdAt;
    private String createdBy;

    // newly added fields
    private OffsetDateTime updatedAt;
    private String updatedBy;
}
