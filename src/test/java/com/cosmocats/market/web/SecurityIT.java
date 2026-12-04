package com.cosmocats.market.web;

import com.cosmocats.market.config.security.SecurityConfiguration;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({ProductMapper.class, SecurityConfiguration.class})
@DisplayName("Security & Method-Level Authorization Tests")
class SecurityIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("should return 401 Unauthorized when requesting protected API without authentication")
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("should return 200 OK when requesting API with authenticated user")
    void shouldReturn200WhenAuthenticated() throws Exception {
        when(productService.getAllProducts(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/products")
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("should return 403 Forbidden when deleting product without COSMO_ADMIN role")
    void shouldReturn403WhenDeletingWithoutAdminRole() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1")
                        .with(jwt().authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("should return 204 No Content when deleting product with COSMO_ADMIN role")
    void shouldReturn204WhenDeletingWithAdminRole() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/v1/products/1")
                        .with(jwt().authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_COSMO_ADMIN"))))
                .andExpect(status().isNoContent());
    }
}
