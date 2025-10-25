package com.smartcampus.auth.secret;

public interface SecretsProvider {
    String get(String ref);

    default boolean store(String ref, String secret) {
        throw new UnsupportedOperationException("store not supported");
    }
}
