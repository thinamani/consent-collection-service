package com.gikabyte.cms.consentcollection.repository;

import com.gikabyte.cms.consentcollection.model.entity.ConsentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface ConsentRepository
        extends ReactiveCrudRepository<ConsentEntity, UUID> {
}
