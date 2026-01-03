package com.gikabyte.cms.consentcollection.service;

import com.gikabyte.cms.consentcollection.dto.request.ConsentCreateRequest;
import com.gikabyte.cms.consentcollection.dto.request.ConsentWithdrawRequest;
import com.gikabyte.cms.consentcollection.dto.response.ConsentCreateResponse;
import com.gikabyte.cms.consentcollection.dto.response.ConsentWithdrawResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ConsentCollectionService {

    Mono<ConsentCreateResponse> createConsent(ConsentCreateRequest request);

    Mono<Void> updateConsentState(UUID consentId, String newState);

    Mono<Void> deleteConsent(UUID consentId);

    // ⭐ NEW — Withdrawal
    Mono<ConsentWithdrawResponse> withdrawConsent(UUID consentId, ConsentWithdrawRequest request);
}
