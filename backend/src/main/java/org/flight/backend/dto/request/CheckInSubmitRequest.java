package org.flight.backend.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CheckInSubmitRequest(
        @NotBlank String lastName,
        @NotEmpty(message = "Select at least one passenger to check in") List<Long> passengerIds,
        @AssertTrue(message = "Please confirm the dangerous goods declaration")
        boolean acceptDangerousGoodsDeclaration,
        @AssertTrue(message = "Please confirm that the passport and visa details are valid for travel")
        boolean confirmTravelDocuments
) {
}
