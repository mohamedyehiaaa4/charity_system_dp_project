package com.fooddonation.payment.external;

/** What the simulated check clearing service returns. */
public final class ClearanceSlip {
    private final String slipId;
    private final boolean cleared;
    private final String note;

    public ClearanceSlip(String slipId, boolean cleared, String note) {
        this.slipId = slipId;
        this.cleared = cleared;
        this.note = note;
    }

    public String getSlipId() {
        return slipId;
    }

    public boolean isCleared() {
        return cleared;
    }

    public String getNote() {
        return note;
    }
}
