package com.gikabyte.cms.consentcollection.client;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DataPrincipalClient {

    private final WebClient dataPrincipalWebClient;

    public Mono<UUID> resolvePrincipal(
            String externalUserRef,
            String tenantId,
            String piiReferenceId,
            String createdBy
    ) {
        if (piiReferenceId == null || piiReferenceId.isBlank()) {
            return Mono.error(
                    new IllegalArgumentException("piiReferenceId is mandatory for consent creation")
            );
        }

        return dataPrincipalWebClient
                .post()
                .uri("/api/v1/principals")
                .bodyValue(Map.of(
                        "externalUserRef", externalUserRef,
                        "tenantId", tenantId,
                        "piiReferenceId", piiReferenceId,
                        "createdBy", createdBy
                ))
                .retrieve()
                .bodyToMono(PrincipalResolveResponse.class)
                .map(PrincipalResolveResponse::getPrincipalId);
    }

    @Data
    static class PrincipalResolveResponse {
        private UUID principalId;
    }
}
