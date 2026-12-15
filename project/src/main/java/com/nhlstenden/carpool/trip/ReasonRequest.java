package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.domain.CancellationReason;
import jakarta.validation.constraints.NotNull;

public record ReasonRequest(@NotNull CancellationReason reason)
{
}
