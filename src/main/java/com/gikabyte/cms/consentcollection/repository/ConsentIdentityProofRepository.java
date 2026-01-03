package com.gikabyte.cms.consentcollection.repository;


import com.gikabyte.cms.consentcollection.model.entity.ConsentIdentityProofEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface ConsentIdentityProofRepository
        extends ReactiveCrudRepository<ConsentIdentityProofEntity, UUID> {
}
