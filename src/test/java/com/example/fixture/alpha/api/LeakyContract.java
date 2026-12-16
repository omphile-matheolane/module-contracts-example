package com.example.fixture.alpha.api;

import com.example.fixture.alpha.internal.AlphaSecret;

/** Fixture: deliberate Rule 2 violation, a contract type that exposes an internal type. */
public record LeakyContract(AlphaSecret secret) {}
