package com.gikabyte.cms.consentcollection.controller;

import com.gikabyte.cms.consentcollection.dto.request.ConsentCreateRequest;
import com.gikabyte.cms.consentcollection.dto.response.ConsentCreateResponse;
import com.gikabyte.cms.consentcollection.service.ConsentCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

import com.gikabyte.cms.consentcollection.dto.request.ConsentWithdrawRequest;
import com.gikabyte.cms.consentcollection.dto.response.ConsentWithdrawResponse;


@RestController
@RequestMapping("/api/v1/consents")
@RequiredArgsConstructor
public class ConsentCollectionController {

    private final ConsentCollectionService consentCollectionService;
    private final ConsentCollectionService consentService;

    // ------------------------------------------------------
    // CREATE CONSENT
    // ------------------------------------------------------
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ConsentCreateResponse> createConsent(
            @RequestBody ConsentCreateRequest request
    ) {
        return consentCollectionService.createConsent(request);
    }

	 // ------------------------------------------------------
	 // UPDATE CONSENT STATE (ONLY FOR EXPIRE – SYSTEM USE)
	 // ------------------------------------------------------
	 @PutMapping("/{consentId}/status-update")
	 @ResponseStatus(HttpStatus.NO_CONTENT)
	 public Mono<Void> updateConsentStatus(
	         @PathVariable UUID consentId,
	         @RequestBody Map<String, String> request
	 ) {
	     String newState = request.get("state");
	
	     if (!"EXPIRED".equals(newState)) {
	         throw new IllegalArgumentException(
	             "Only EXPIRED is allowed. Use /withdraw API for consent withdrawal."
	         );
	     }
	
	     return consentCollectionService.updateConsentState(consentId, newState);
	 }

    // ------------------------------------------------------
    // UPDATE CONSENT STATE (WITHDRAW / EXPIRE)
    // ------------------------------------------------------
    @PostMapping("/{consentId}/withdraw")
    public Mono<ResponseEntity<ConsentWithdrawResponse>> withdrawConsent(
            @PathVariable UUID consentId,
            @RequestBody ConsentWithdrawRequest request
    ) {
        return consentService
                .withdrawConsent(consentId, request)
                .map(ResponseEntity::ok);
    }


    
    // ------------------------------------------------------
    // DELETE CONSENT (ADMIN / TEST ONLY)
    // ------------------------------------------------------
    @DeleteMapping("/{consentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteConsent(
            @PathVariable UUID consentId
    ) {
        return consentCollectionService.deleteConsent(consentId);
    }
}
