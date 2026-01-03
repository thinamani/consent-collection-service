package com.gikabyte.cms.consentcollection.dto.request;

import lombok.Data;

//import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

@Data
public class ConsentCreateRequest {

    private String externalUserRef;
    private String tenantId;
    private UUID policyVersionId;
    
    // REQUIRED for Data Principal resolution
    private String piiReferenceId;
    
    @NotBlank
    private String createdBy;
    
    // Flexible, Jackson-friendly
   // private Map<String, Object> identityDocs;
}
