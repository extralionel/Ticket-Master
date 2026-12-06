package io.moji.conference.orders.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record PlaceOrderRequest(@NotNull UUID eventId, @NotBlank String email) {

}
