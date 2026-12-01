package axiom.daos.tourmate.platform.tourmonitoring.domain.model.commands;

import java.util.List;

public record CreateTourGuideCommand(
        Long userId,
        Long agencyId,
        List<String> languages,
        String phoneNumber
) {
}
