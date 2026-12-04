package com.cosmocats.market.web;

import com.cosmocats.market.config.noauth.NoAuthSecurityConfiguration;
import com.cosmocats.market.controller.ProductController;
import com.cosmocats.market.mapper.ProductMapper;
import com.cosmocats.market.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({ProductMapper.class, NoAuthSecurityConfiguration.class})
@ActiveProfiles("no-auth")
@DisplayName("No-Auth Profile Security Tests")
class NoAuthSecurityIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("should permit request without authentication when no-auth profile is active")
    void shouldPermitAllRequestsInNoAuthProfile() throws Exception {
        when(productService.getAllProducts(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk());
    }
}
