package axiom.daos.tourmate.platform.agency_management.infrastructure.persistence;

import axiom.daos.tourmate.platform.agency_management.domain.model.aggregates.Agency;
import axiom.daos.tourmate.platform.agency_management.domain.repositories.AgencyRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AgencyRepositoryImpl implements AgencyRepository {

    private final List<Agency> agencies = List.of(
            Agency.reconstitute(
                    1L,
                    2L,
                    "Andes Aventura SAC",
                    "Tours de aventura y trekking en Cusco y Valle Sagrado.",
                    "+51 984 123 456",
                    "contacto@andesaventura.pe",
                    "https://andesaventura.pe",
                    "Av. El Sol 345, Cusco"
            )
    );

    @Override
    public List<Agency> findAll() {
        return agencies;
    }
}
