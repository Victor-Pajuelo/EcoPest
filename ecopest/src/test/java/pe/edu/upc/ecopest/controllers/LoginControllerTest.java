package pe.edu.upc.ecopest.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import pe.edu.upc.ecopest.exceptions.GlobalExceptionHandler;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoginControllerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthenticationManager authenticationManager = authentication -> {
            throw new BadCredentialsException("Bad credentials");
        };
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new LoginController(authenticationManager, null))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void rejectsBlankLoginFields() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":" ","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("username: The username is required")))
                .andExpect(jsonPath("$.message").value(containsString("password: The password is required")))
                .andExpect(jsonPath("$.path").value("/login"));
    }

    @Test
    void returnsUnauthorizedForInvalidCredentials() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"adriano","password":"password123"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void authenticatesExistingShortPasswordsInsteadOfRejectingTheirLength() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"test@example.invalid","password":"legacy"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void returnsStructuredBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or invalid request body"))
                .andExpect(jsonPath("$.path").value("/login"));
    }

    @Test
    void returnsTokenAndAuthenticatedUsernameWithoutCredentials() {
        var tokens = org.mockito.Mockito.mock(pe.edu.upc.ecopest.security.JwtTokenService.class);
        var user = org.springframework.security.core.userdetails.User.withUsername("canonical")
                .password("unused").roles("TESTER").build();
        org.mockito.Mockito.when(tokens.generateToken(user)).thenReturn("test-token");
        var controller = new LoginController(request -> {
            org.junit.jupiter.api.Assertions.assertEquals("alias", request.getPrincipal());
            org.junit.jupiter.api.Assertions.assertEquals("test-password", request.getCredentials());
            return org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                    .authenticated(user, null, user.getAuthorities());
        }, tokens);
        var request = new pe.edu.upc.ecopest.dtos.LoginRequestDTO();
        request.setUsername("alias");
        request.setPassword("test-password");
        var response = controller.login(request);
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertEquals("test-token", response.getBody().getToken());
        org.junit.jupiter.api.Assertions.assertEquals("canonical", response.getBody().getUsername());
    }

    @Test
    void disabledAccountUsesGenericUnauthorizedResponse() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new LoginController(request -> {
            throw new org.springframework.security.authentication.DisabledException("Account disabled");
        }, null)).setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(post("/login").contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"demo","password":"test-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }
}
