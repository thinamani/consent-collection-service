package com.gikabyte.cms.consentcollection.model.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("table_pii_principals")
public class PiiPrincipalEntity {

    @Id
    @Column("pii_id")
    private UUID piiId;   // internal UUID (generated in app)

    @Column("pii_reference_id")
    private String piiReferenceId; // ✅ CHAR(12)

    @Column("full_name")
    private String fullName;

    @Column("date_of_birth")
    private String dateOfBirth;

    @Column("gender")
    private String gender;

    @Column("government_ids")
    private String governmentIds; // encrypted JSON

    @Column("contact_details")
    private String contactDetails; // encrypted JSON

    @Column("address")
    private String address; // encrypted JSON

    @Column("created_at")
    private OffsetDateTime createdAt;

    @Column("updated_at")
    private OffsetDateTime updatedAt;
}
