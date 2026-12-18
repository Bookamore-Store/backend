package com.bookamore.backend.repository.spec;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OfferSpecificationGeneratorTest {

    @Test
    void searchPatternTreatsLikeWildcardsAsLiterals() {
        assertThat(OfferSpecificationGenerator.toSearchLikePattern("100%"))
                .isEqualTo("%100!%%");
        assertThat(OfferSpecificationGenerator.toSearchLikePattern("a_b"))
                .isEqualTo("%a!_b%");
        assertThat(OfferSpecificationGenerator.toSearchLikePattern("кобзар шевченко"))
                .isEqualTo("%кобзар%шевченко%");
        assertThat(OfferSpecificationGenerator.toSearchLikePattern("wow!"))
                .isEqualTo("%wow!!%");
        assertThat(OfferSpecificationGenerator.toSearchLikePattern("!%"))
                .isEqualTo("%!!!%%");
    }
}
