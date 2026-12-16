package com.example.fixture.gamma.internal;

import com.example.fixture.alpha.api.AlphaApi;

/** Fixture: gamma calls alpha through its contract, closing the alpha-gamma cycle for Rule 3. */
public class GammaUsesAlpha {

    private final AlphaApi alpha;

    public GammaUsesAlpha(AlphaApi alpha) {
        this.alpha = alpha;
    }

    public String status() {
        return alpha.status();
    }
}
