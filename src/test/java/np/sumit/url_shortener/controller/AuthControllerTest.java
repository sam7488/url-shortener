package np.sumit.url_shortener.controller;

import np.sumit.url_shortener.config.SecurityConfig;
import np.sumit.url_shortener.dto.request.UserLoginRequest;
import np.sumit.url_shortener.dto.request.UserRegisterRequest;
import np.sumit.url_shortener.dto.response.UserLoginResponse;
import np.sumit.url_shortener.dto.response.UserResponse;
import np.sumit.url_shortener.entity.ERole;
import np.sumit.url_shortener.security.CustomUserDetailsService;
import np.sumit.url_shortener.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private CacheManager cacheManager;

    @MockitoBean
    private AuthService authService;

    @Test
    void register_shouldReturnCreated_whenRequestIsValid() throws Exception {
        UserRegisterRequest request =
                new UserRegisterRequest("test@example.com", "password123");

        UserResponse response =
                new UserResponse(
                        1L,
                        "user@gmail.com",
                        ERole.USER
                );

        when(authService.register(any(UserRegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("user@gmail.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).register(any(UserRegisterRequest.class));
    }

    @Test
    void register_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        UserRegisterRequest request =
                new UserRegisterRequest("invalid-email", "123");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Invalid email"))
                .andExpect(jsonPath("$.errors.password").value("Password must be between 6 and 20 characters"));

        verifyNoInteractions(authService);
    }

    @Test
    void login_shouldReturnOk_whenRequestIsValid() throws Exception {
        UserLoginRequest request =
                new UserLoginRequest("test@example.com", "password123");

        UserLoginResponse response =
                new UserLoginResponse("jwt-token");

        when(authService.login(any(UserLoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"));

        verify(authService).login(any(UserLoginRequest.class));
    }

    @Test
    void login_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        UserLoginRequest request =
                new UserLoginRequest("invalid-email", "123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Invalid email"))
                .andExpect(jsonPath("$.errors.password").value("Password must be between 6 and 20 characters"));

        verifyNoInteractions(authService);
    }
}

