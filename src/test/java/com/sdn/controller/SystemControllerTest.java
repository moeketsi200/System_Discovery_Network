package com.sdn.controller;

import com.sdn.entity.SystemProfile;
import com.sdn.entity.User;
import com.sdn.service.SystemProfileService;
import com.sdn.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SystemController.class)
public class SystemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SystemProfileService systemProfileService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "developer", roles = {"DEVELOPER"})
    public void testGetAllSystems() throws Exception {
        User owner = User.builder().username("developer").build();
        SystemProfile sys = SystemProfile.builder()
                .id(1L)
                .name("PaymentGateway")
                .category("Payment")
                .endpointUrl("http://localhost:8081")
                .status("ACTIVE")
                .owner(owner)
                .build();

        when(systemProfileService.getAllSystems()).thenReturn(Collections.singletonList(sys));

        mockMvc.perform(get("/api/systems")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("PaymentGateway"));
    }
}
