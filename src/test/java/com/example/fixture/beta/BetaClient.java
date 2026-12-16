package com.example.fixture.beta;

import com.example.fixture.alpha.internal.AlphaSecret;

/** Fixture: deliberate Rule 1 violation, beta reaches into alpha's internals. */
public class BetaClient {

    private final AlphaSecret secret;

    public BetaClient(AlphaSecret secret) {
        this.secret = secret;
    }

    public String peek() {
        return secret.reveal();
    }
}
