package np.sumit.url_shortener.controller;

import np.sumit.url_shortener.config.SecurityConfig;
import np.sumit.url_shortener.dto.request.CreateShortUrlRequest;
import np.sumit.url_shortener.dto.response.ClickDetails;
import np.sumit.url_shortener.dto.response.OwnedUrlClickStatsResponse;
import np.sumit.url_shortener.dto.response.UrlClicksStatsResponse;
import np.sumit.url_shortener.dto.response.UrlResponse;
import np.sumit.url_shortener.security.CustomUserDetailsService;
import np.sumit.url_shortener.service.RateLimitService;
import np.sumit.url_shortener.service.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(UrlController.class)
@Import(SecurityConfig.class)
public class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private CacheManager cacheManager;

    @MockitoBean
    private RateLimitService rateLimitService;

    @MockitoBean
    private UrlService urlService;

    private final String BASE_URL = "/api/urls";

    @Test
    void shouldCreateUrlWithoutUser() throws Exception {

        CreateShortUrlRequest request =
                new CreateShortUrlRequest("https://google.com");

        UrlResponse urlResponse = new UrlResponse(
                request.url(),
                "short1",
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(1)
        );

        when(urlService.createShortUrl(anyString()))
                .thenReturn(urlResponse);

        when(rateLimitService.isAllowed(anyString()))
                .thenReturn(true);

        mockMvc.perform(
                        post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalUrl").value("https://google.com"))
                .andExpect(jsonPath("$.shortCode").value("short1"));

        verify(rateLimitService, times(1))
                .isAllowed(anyString());

        verify(urlService, times(1))
                .createShortUrl(request.url());
    }

    @Test
    void createShortUrl_shouldRejectInvalidUrl() throws Exception {

        CreateShortUrlRequest request =
                new CreateShortUrlRequest("google.com");

        mockMvc.perform(
                        post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.url").value("URL must be a valid URL"));
    }

    @Test
    void redirect_shouldRedirectForValidShortCode() throws Exception {
        String shortCode = "sh34f2";
        String originalUrl = "https://google.com";

        when(urlService.getOriginalUrl(
                eq(shortCode),
                anyString()

        )).thenReturn(originalUrl);

        mockMvc.perform(
                get(BASE_URL + "/" + shortCode)
        ).andExpect(status().isFound())
                .andExpect(header().string("Location", originalUrl));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUrlStats_shouldThrowForbidden() throws Exception {
        mockMvc.perform(
                get( BASE_URL + "/fghkdg/stats")
        ).andExpect(status().isForbidden());
    }

    @Test
    void getUrlStats_shouldThrowUnauthorized() throws Exception {
        mockMvc.perform(
                get(BASE_URL + "/fghkdg/stats")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUrlStats_shouldReturnStats() throws Exception {
        String shortCode = "sh34f2";

        List<UrlClicksStatsResponse> response = List.of(
                new UrlClicksStatsResponse(
                        1L,
                        "user@example.com",
                        LocalDateTime.now(),
                        "127.0.0.1"
                )
        );

        when(urlService.getUrlStats(shortCode))
                .thenReturn(response);

        mockMvc.perform(
                        get(BASE_URL + "/" + shortCode + "/stats")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].user").value("user@example.com"))
                .andExpect(jsonPath("$[0].IP").value("127.0.0.1"));

        verify(urlService).getUrlStats(shortCode);
    }

    @Test
    void getUrlClicksStats_shouldThrowUnauthorized() throws Exception {
        mockMvc.perform(
                get(BASE_URL + "/fajskd/clicks")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getUrlClicksStats_shouldReturnStats() throws Exception {
        String shortCode = "sh34f2";

        OwnedUrlClickStatsResponse response =
                new OwnedUrlClickStatsResponse(
                        1L,
                        List.of(
                                new ClickDetails(
                                        "user@example.com",
                                        LocalDateTime.now()
                                )
                        )
                );

        when(urlService.getUrlClicksStats(shortCode))
                .thenReturn(response);

        MvcResult result = mockMvc.perform(
                        get(BASE_URL + "/" + shortCode + "/clicks")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUrlClicks").value(1))
                .andExpect(jsonPath("$.clickDetailsList[0].user")
                        .value("user@example.com"))
                .andReturn();

        OwnedUrlClickStatsResponse actual =
                objectMapper.readValue(
                        result.getResponse().getContentAsString(),
                        OwnedUrlClickStatsResponse.class
                );

        assertThat(actual.clickDetailsList().getFirst().clickedAt())
                .isEqualTo(response.clickDetailsList().getFirst().clickedAt());


        verify(urlService).getUrlClicksStats(shortCode);
    }

}
