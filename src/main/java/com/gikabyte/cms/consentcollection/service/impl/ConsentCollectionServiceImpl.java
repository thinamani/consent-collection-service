package com.gikabyte.cms.consentcollection.service.impl;

import com.gikabyte.cms.consentcollection.client.DataPrincipalClient;
import com.gikabyte.cms.consentcollection.dto.request.ConsentCreateRequest;
import com.gikabyte.cms.consentcollection.dto.request.ConsentWithdrawRequest;
import com.gikabyte.cms.consentcollection.dto.response.ConsentCreateResponse;
import com.gikabyte.cms.consentcollection.dto.response.ConsentWithdrawResponse;
import com.gikabyte.cms.consentcollection.exception.InvalidStateTransitionException;
import com.gikabyte.cms.consentcollection.model.enums.ConsentState;
import com.gikabyte.cms.consentcollection.service.ConsentCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsentCollectionServiceImpl implements ConsentCollectionService {

    private final DatabaseClient databaseClient;
    private final DataPrincipalClient dataPrincipalClient;

    private static final String STATE_GRANTED = "GRANTED";
    private static final String STATE_WITHDRAWN = "WITHDRAWN";

    // ------------------------------------------------------------------
    // CREATE CONSENT
    // ------------------------------------------------------------------
    @Override
    public Mono<ConsentCreateResponse> createConsent(ConsentCreateRequest request) {

        OffsetDateTime now = OffsetDateTime.now();
        String createdBy = request.getCreatedBy();

        return dataPrincipalClient.resolvePrincipal(
                    request.getExternalUserRef(),
                    request.getTenantId(),
                    request.getPiiReferenceId(),
                    createdBy
               )
               .flatMap(principalId -> {

                   UUID consentId = UUID.randomUUID();

                   return insertConsent(
                           consentId,
                           principalId,
                           request.getPolicyVersionId(),
                           now,
                           createdBy
                   )
                   .map(id ->
                       ConsentCreateResponse.builder()
                           .consentId(id)
                           .status(ConsentState.GRANTED.name())
                           .createdAt(now)
                           .createdBy(createdBy)
                           .updatedAt(now)
                           .updatedBy(createdBy)
                           .build()
                   );
               });
    }


    // ------------------------------------------------------------------
    // WITHDRAW CONSENT
    // ------------------------------------------------------------------
    @Override
    public Mono<ConsentWithdrawResponse> withdrawConsent(
            UUID consentId,
            ConsentWithdrawRequest request
    ) {

        OffsetDateTime now = OffsetDateTime.now();

        return databaseClient.sql("""
            UPDATE table_consents
            SET consent_state = :withdrawnState,
                withdrawn_at = :withdrawnAt,
                withdrawn_by = :withdrawnBy,
                withdrawal_reason = :reason,
                updated_by = :updatedBy,
                updated_at = :updatedAt
            WHERE consent_id = :consentId
              AND consent_state = :currentState
        """)
        .bind("withdrawnState", STATE_WITHDRAWN)
        .bind("withdrawnAt", now)
        .bind("withdrawnBy", request.getWithdrawnBy())
        .bind("reason", request.getReason())
        .bind("updatedBy", request.getWithdrawnBy())
        .bind("updatedAt", now)
        .bind("consentId", consentId)
        .bind("currentState", STATE_GRANTED)
        .fetch()
        .rowsUpdated()
        .flatMap(rows -> {
            if (rows == 0) {
                return Mono.error(
                        new InvalidStateTransitionException(
                                "Consent not found or not in GRANTED state"
                        )
                );
            }
            return Mono.just(
                    ConsentWithdrawResponse.builder()
                            .consentId(consentId)
                            .consentState(STATE_WITHDRAWN)
                            .withdrawnAt(now)
                            .build()
            );
        });
    }

    // ------------------------------------------------------------------
    // INSERT CONSENT
    // ------------------------------------------------------------------
    private Mono<UUID> insertConsent(
            UUID consentId,
            UUID principalId,
            UUID policyVersionId,
            OffsetDateTime now,
            String createdBy
    ) {
        return databaseClient.sql("""
            INSERT INTO table_consents
            (consent_id, principal_id, policy_version_id, consent_state,
             granted_at, created_at, updated_at, created_by, updated_by)
            VALUES (:consentId, :principalId, :policyVersionId,
                    :state, :grantedAt, :createdAt, :updatedAt,
                    :createdBy, :updatedBy)
        """)
        .bind("consentId", consentId)
        .bind("principalId", principalId)
        .bind("policyVersionId", policyVersionId)
        .bind("state", ConsentState.GRANTED.name())
        .bind("grantedAt", now)
        .bind("createdAt", now)
        .bind("updatedAt", now)
        .bind("createdBy", createdBy)
        .bind("updatedBy", createdBy)
        .fetch()
        .rowsUpdated()
        .flatMap(rows ->
            rows == 1
                ? Mono.just(consentId)
                : Mono.error(new IllegalStateException("Consent insert failed"))
        );
    }


    // ------------------------------------------------------------------
    // UPDATE CONSENT STATE (SYSTEM – EXPIRE ONLY)
    // ------------------------------------------------------------------
    @Override
    public Mono<Void> updateConsentState(UUID consentId, String newState) {

        return databaseClient.sql("""
            UPDATE table_consents
            SET consent_state = :state,
                updated_at = :updatedAt,
                updated_by = 'SYSTEM'
            WHERE consent_id = :consentId
        """)
        .bind("state", newState)
        .bind("updatedAt", OffsetDateTime.now())
        .bind("consentId", consentId)
        .fetch()
        .rowsUpdated()
        .flatMap(rows ->
            rows == 0
                ? Mono.error(new IllegalStateException("Consent not found"))
                : Mono.empty()
        );
    }

    // ------------------------------------------------------------------
    // DELETE CONSENT
    // ------------------------------------------------------------------
    @Override
    public Mono<Void> deleteConsent(UUID consentId) {
        return databaseClient.sql("""
            DELETE FROM table_consents
            WHERE consent_id = :consentId
        """)
        .bind("consentId", consentId)
        .fetch()
        .rowsUpdated()
        .then();
    }

    // ------------------------------------------------------------------
    // FIND EXISTING CONSENT (IDEMPOTENCY)
    // ------------------------------------------------------------------
    private Mono<UUID> findExistingConsentId(
            UUID principalId,
            UUID policyVersionId
    ) {
        return databaseClient.sql("""
            SELECT consent_id
            FROM table_consents
            WHERE principal_id = :principalId
              AND policy_version_id = :policyVersionId
        """)
        .bind("principalId", principalId)
        .bind("policyVersionId", policyVersionId)
        .map(row -> row.get("consent_id", UUID.class))
        .one();
    }
}
