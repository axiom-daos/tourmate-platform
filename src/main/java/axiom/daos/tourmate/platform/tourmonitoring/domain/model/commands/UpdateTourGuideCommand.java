package axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands;

import java.util.List;

public record UpdateTourGuideCommand(
        Long tourGuideId,
        Long userId,
        Long agencyId,
        List<String> languages,
        String phoneNumber
) {
}
