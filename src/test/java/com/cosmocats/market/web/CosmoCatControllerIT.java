package com.cosmocats.market.web;

import com.cosmocats.market.AbstractIt;
import com.cosmocats.market.featuretoggle.FeatureToggleExtension;
import com.cosmocats.market.featuretoggle.FeatureToggles;
import com.cosmocats.market.featuretoggle.annotation.DisabledFeatureToggle;
import com.cosmocats.market.featuretoggle.annotation.EnabledFeatureToggle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@ExtendWith(FeatureToggleExtension.class)
@DisplayName("CosmoCat Controller Feature Toggle IT")
class CosmoCatControllerIT extends AbstractIt {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @EnabledFeatureToggle(FeatureToggles.COSMO_CATS)
    @DisplayName("should return 200 OK with cosmo cats when feature toggle is enabled")
    void shouldReturn200WhenFeatureEnabled() throws Exception {
        mockMvc.perform(get("/api/v1/cosmo-cats")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Astro Whiskers"));
    }

    @Test
    @DisabledFeatureToggle(FeatureToggles.COSMO_CATS)
    @DisplayName("should return 404 Not Found when feature toggle is disabled")
    void shouldReturn404WhenFeatureDisabled() throws Exception {
        mockMvc.perform(get("/api/v1/cosmo-cats")
                        .with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
