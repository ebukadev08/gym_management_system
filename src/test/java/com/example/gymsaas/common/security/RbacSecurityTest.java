package com.example.gymsaas.common.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RbacSecurityTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void no_token_gets_401_with_a_message() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Authentication token is missing"));
    }

    @Test
    void member_can_view_but_cannot_create_classes() throws Exception {
        var member = jwt().authorities(
                new SimpleGrantedAuthority("ROLE_MEMBER"),
                new SimpleGrantedAuthority("CLASS_VIEW"));

        mockMvc.perform(get("/api/test/class-view").with(member))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/test/class-create").with(member))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void manager_can_create_classes() throws Exception {
        var manager = jwt().authorities(
                new SimpleGrantedAuthority("ROLE_MANAGER"),
                new SimpleGrantedAuthority("CLASS_CREATE"));

        mockMvc.perform(post("/api/test/class-create").with(manager))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void member_cannot_list_staff() throws Exception {
        var member = jwt().authorities(
                new SimpleGrantedAuthority("ROLE_MEMBER"),
                new SimpleGrantedAuthority("CLASS_VIEW"));

        mockMvc.perform(get("/api/staff").with(member))
                .andExpect(status().isForbidden());
    }

    @Test
    void unregistered_person_cannot_reach_normal_endpoints() throws Exception {
        var unregistered = jwt().authorities(new SimpleGrantedAuthority("ROLE_UNREGISTERED"));

        mockMvc.perform(get("/api/test/class-view").with(unregistered))
                .andExpect(status().isForbidden());
    }
}