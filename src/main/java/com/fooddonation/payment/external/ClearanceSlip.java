package com.fooddonation.payment.external;

/** What the simulated check clearing service returns. */
public record ClearanceSlip(String slipId, boolean cleared, String note) {
}
