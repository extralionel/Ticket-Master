package io.moji.conference.orders.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** A gateway token (tok_...), never a card number: we never see or store card data. */
public record PayOrderRequest(
    @NotBlank @Size(max = 64) @Pattern(regexp = "tok_[A-Za-z0-9_]+") String cardToken) {
}