package com.gikabyte.cms.consentcollection.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConsentWithdrawRequest {

    @NotBlank
    private String withdrawnBy;

    private String reason;

    // getters & setters
}
