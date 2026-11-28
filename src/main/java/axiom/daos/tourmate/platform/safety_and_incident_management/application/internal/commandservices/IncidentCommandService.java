package axiom.daos.tourmate.platform.safety_and_incident_management.application.internal.commandservices;

import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.aggregates.Incident;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.IncidentSeverity;
import axiom.daos.tourmate.platform.safety_and_incident_management.domain.model.valueobjects.IncidentStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@NullMarked
@Service
public class IncidentCommandService {

    private final IncidentRepository incidentRepository;

    public IncidentCommandService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional
            @Nullable Date reportedAt,
            @Nullable IncidentStatus status,
            @Nullable IncidentSeverity severity,
            @Nullable String resolutionNote,
            @Nullable String reporterRole
    ) {
            Incident incident = new Incident(
                    activeTourId,
                    reportedByUserId,
                    latitude,
                    longitude,
                    reportedAt != null ? reportedAt : new Date(),
                    resolutionNote,
            );

    }

    @Transactional
            @Nullable String resolutionNote,
    ) {
            existingIncident.updateInformation(
                    resolutionNote,
            );
    }

    @Transactional
        if (!incidentRepository.existsById(id)) {
        }
        incidentRepository.deleteById(id);
    }
}