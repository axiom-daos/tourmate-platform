package axiom.daos.tourmate.platform.agency_management.domain.model.aggregates;

import axiom.daos.tourmate.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

@Getter
public class Agency extends AbstractDomainAggregateRoot<Agency> {

    private final Long id;
    private final Long ownerId;
    private final String businessName;
    private final String description;
    private final String phone;
    private final String contactEmail;
    private final String website;
    private final String address;

    private Agency(
            Long id,
            Long ownerId,
            String businessName,
            String description,
            String phone,
            String contactEmail,
            String website,
            String address
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.businessName = businessName;
        this.description = description;
        this.phone = phone;
        this.contactEmail = contactEmail;
        this.website = website;
        this.address = address;
    }

    public static Agency reconstitute(
            Long id,
            Long ownerId,
            String businessName,
            String description,
            String phone,
            String contactEmail,
            String website,
            String address
    ) {
        return new Agency(id, ownerId, businessName, description, phone, contactEmail, website, address);
    }
}
