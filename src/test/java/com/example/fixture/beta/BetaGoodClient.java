package com.example.fixture.beta;

import com.example.fixture.alpha.api.AlphaApi;

/** Fixture: beta uses alpha's contract, which Rule 1 allows. */
public class BetaGoodClient {

    private final AlphaApi alpha;

    public BetaGoodClient(AlphaApi alpha) {
        this.alpha = alpha;
    }

    public String status() {
        return alpha.status();
    }
}
