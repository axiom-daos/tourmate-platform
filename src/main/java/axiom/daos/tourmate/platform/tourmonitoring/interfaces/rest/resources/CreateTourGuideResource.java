package axiom.daos.tourmate.platform.tourmonitoring.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateTourGuideResource(
        @NotNull Long userId,
        @NotNull Long agencyId,
        @NotEmpty List<String> languages,
        @NotBlank String phoneNumber
) {
}
