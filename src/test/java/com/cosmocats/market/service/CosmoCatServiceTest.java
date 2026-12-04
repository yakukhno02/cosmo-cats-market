package com.cosmocats.market.service;

import com.cosmocats.market.config.FeatureToggleProperties;
import com.cosmocats.market.featuretoggle.FeatureToggleService;
import com.cosmocats.market.featuretoggle.FeatureToggles;
import com.cosmocats.market.featuretoggle.aspect.FeatureToggleAspect;
import com.cosmocats.market.featuretoggle.exception.FeatureToggleNotEnabledException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("CosmoCatService & FeatureToggle Unit Tests")
class CosmoCatServiceTest {

    private FeatureToggleProperties properties;
    private FeatureToggleService featureToggleService;
    private CosmoCatService cosmoCatService;

    @BeforeEach
    void setUp() {
        properties = new FeatureToggleProperties();
        Map<String, Boolean> toggles = new HashMap<>();
        toggles.put(FeatureToggles.COSMO_CATS.getFeatureName(), true);
        toggles.put(FeatureToggles.KITTY_PRODUCTS.getFeatureName(), false);
        properties.setToggles(toggles);

        featureToggleService = new FeatureToggleService(properties);
        FeatureToggleAspect aspect = new FeatureToggleAspect(featureToggleService);

        AspectJProxyFactory factory = new AspectJProxyFactory(new CosmoCatService());
        factory.addAspect(aspect);
        cosmoCatService = factory.getProxy();
    }

    @Test
    @DisplayName("should return cosmo cats when COSMO_CATS toggle is enabled")
    void shouldReturnCosmoCatsWhenFeatureEnabled() {
        List<String> cats = cosmoCatService.getCosmoCats();

        assertThat(cats).containsExactly("Astro Whiskers", "Nebula Purr", "Quantum Mitten");
    }

    @Test
    @DisplayName("should throw FeatureToggleNotEnabledException when COSMO_CATS toggle is disabled")
    void shouldThrowExceptionWhenFeatureDisabled() {
        featureToggleService.disable(FeatureToggles.COSMO_CATS.getFeatureName());

        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOf(FeatureToggleNotEnabledException.class)
                .hasMessage("Feature toggle cosmo-cats is not enabled");
    }

    @Test
    @DisplayName("should enable, disable, and check feature toggles via FeatureToggleService")
    void shouldManageFeatureTogglesInService() {
        String kittyProducts = FeatureToggles.KITTY_PRODUCTS.getFeatureName();

        assertThat(featureToggleService.check(kittyProducts)).isFalse();
        assertThat(featureToggleService.check("unknown-feature")).isFalse();

        featureToggleService.enable(kittyProducts);
        assertThat(featureToggleService.check(kittyProducts)).isTrue();

        featureToggleService.disable(kittyProducts);
        assertThat(featureToggleService.check(kittyProducts)).isFalse();
    }

    @Test
    @DisplayName("should check properties safely including null map")
    void shouldCheckPropertiesSafely() {
        assertThat(properties.check(FeatureToggles.COSMO_CATS.getFeatureName())).isTrue();
        assertThat(properties.check("missing")).isFalse();

        properties.setToggles(null);
        assertThat(properties.check(FeatureToggles.COSMO_CATS.getFeatureName())).isFalse();
    }
}
