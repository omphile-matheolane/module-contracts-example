package com.example.fixture.alpha.internal;

import com.example.fixture.gamma.api.GammaApi;

/** Fixture: alpha calls gamma through its contract. Legal under Rule 1, half of a Rule 3 cycle. */
public class AlphaUsesGamma {

    private final GammaApi gamma;

    public AlphaUsesGamma(GammaApi gamma) {
        this.gamma = gamma;
    }

    public String ask() {
        return gamma.answer();
    }
}
