package np.sumit.url_shortener.service;

import np.sumit.url_shortener.dto.response.OwnedUrlClickStatsResponse;
import np.sumit.url_shortener.dto.response.UrlClicksStatsResponse;
import np.sumit.url_shortener.dto.response.UrlResponse;
import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.UrlClick;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.ExpiredCodeException;
import np.sumit.url_shortener.exception.ShortcodeNotFoundException;
import np.sumit.url_shortener.mapper.UrlMapper;
import np.sumit.url_shortener.repository.UrlClickRepository;
import np.sumit.url_shortener.repository.UrlRepository;
import np.sumit.url_shortener.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.util.InvalidUrlException;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

    @Mock
    private UrlCacheService urlCacheService;

    @Mock
    private UrlClickService urlClickService;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private UrlClickRepository urlClickRepository;

    @Mock
    private UrlMapper urlMapper;

    @InjectMocks
    private UrlService urlService;

    @Test
    void shouldRejectUrlWithoutHttpOrHttps() {
        InvalidUrlException ex =
                assertThrows(
                    InvalidUrlException.class,
                    () -> urlService.createShortUrl("ftp://example.com")
                );

        assertThat(ex.getMessage()).isEqualTo("Invalid URL");
    }

    @Test
    void shouldRejectUrlWithoutHost() {
        Exception ex =
                assertThrows(
                        InvalidUrlException.class,
                        () -> urlService.createShortUrl("https://")
                );

        assertThat(ex.getMessage()).isEqualTo("Invalid URL");
    }

    @Test
    void createShortUrl_shouldCreateAnonymousUrl_whenUserIsNotLoggedIn() {
        String originalUrl = "https://example.com";
        String shortCode = "abc123";

        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);

        UrlResponse expectedResponse = new UrlResponse(
                shortCode,
                originalUrl,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(1)
        );

        when(urlRepository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(urlMapper.toEntity(eq(originalUrl), anyString()))
                .thenReturn(url);

        when(currentUserService.getOptionalCurrentUser())
                .thenReturn(Optional.empty());

        when(urlRepository.save(url))
                .thenReturn(url);

        when(urlMapper.toResponse(url))
                .thenReturn(expectedResponse);

        UrlResponse result = urlService.createShortUrl(originalUrl);

        assertThat(result).isEqualTo(expectedResponse);

        verify(urlRepository).existsByShortCode(anyString());
        verify(urlMapper).toEntity(eq(originalUrl), anyString());
        verify(urlRepository).save(url);
        verify(urlMapper).toResponse(url);
    }

    @Test
    void createShortUrl_shouldCreateUrlForLoggedInUser_whenUserIsLoggedIn() {
        String originalUrl = "https://example.com";
        String shortCode = "abc123";

        User user = new User();

        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);

        UrlResponse expectedResponse = new UrlResponse(
                shortCode,
                originalUrl,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(1)
        );

        when(urlRepository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(urlMapper.toEntity(eq(originalUrl), anyString()))
                .thenReturn(url);

        when(currentUserService.getOptionalCurrentUser())
                .thenReturn(Optional.of(user));

        when(urlRepository.save(url))
                .thenReturn(url);

        when(urlMapper.toResponse(url))
                .thenReturn(expectedResponse);

        UrlResponse result = urlService.createShortUrl(originalUrl);

        assertThat(result).isEqualTo(expectedResponse);

        verify(urlRepository).existsByShortCode(anyString());
        verify(urlMapper).toEntity(eq(originalUrl), anyString());
        verify(urlRepository).save(url);
        verify(urlMapper).toResponse(url);
    }

    @Test
    void shouldRejectWhenShortCodeIsInvalid() {

        String shortCode = "short2";
        String ipAddress = "24:385:35";

        Url url = new Url();
        url.setOriginalUrl("https://example.com");
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiresAt(LocalDateTime.now().plusDays(1));

        when(urlCacheService.getUrl(shortCode))
                .thenReturn(url);

        String originalUrl = urlService.getOriginalUrl(shortCode, ipAddress);

        assertThat(originalUrl).isEqualTo(url.getOriginalUrl());
    }

    @Test
    void getOriginalUrl_shouldThrowExceptionWhenUrlIsExpired() {
        String shortCode = "sh34f2";
        String ipAddress = "127.0.0.1";

        Url url = new Url();
        url.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(urlCacheService.getUrl(shortCode))
                .thenReturn(url);

        assertThatThrownBy(() ->
                urlService.getOriginalUrl(shortCode, ipAddress)
        )
                .isInstanceOf(ExpiredCodeException.class)
                .hasMessage("Url for " + shortCode + " is expired");

        verifyNoInteractions(urlClickService);
    }

    @Test
    void shouldGetOriginalUrl() {

        String shortCode = "short2";
        String ipAddress = "24:385:35";

        Url url = new Url();
        url.setOriginalUrl("https://example.com");
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiresAt(LocalDateTime.now().plusDays(1));

        when(urlCacheService.getUrl(shortCode))
                .thenReturn(url);

        String originalUrl = urlService.getOriginalUrl(shortCode, ipAddress);

        assertThat(originalUrl).isEqualTo(url.getOriginalUrl());

        verify(urlCacheService).getUrl(shortCode);

    }

    @Test
    void getUrlStats_shouldReturnClickStats() {
        String shortCode = "abc123";
        Url url = new Url();

        User user = new User();
        user.setEmail("test@example.com");

        UrlClick click = new UrlClick();
        click.setUser(user);
        click.setClickedAt(LocalDateTime.now());
        click.setIpAddress("127.0.0.1");

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.of(url));

        when(urlClickRepository.findByUrlOrderByClickedAtDesc(url))
                .thenReturn(List.of(click));

        List<UrlClicksStatsResponse> result =
                urlService.getUrlStats(shortCode);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().click()).isEqualTo(1L);
        assertThat(result.getLast().IP()).isEqualTo(click.getIpAddress());
        assertThat(result.getFirst().user()).isEqualTo(click.getUser().getEmail());
        assertThat(result.getFirst().clickedAt()).isEqualTo(click.getClickedAt());

        verify(urlRepository).findByShortCode(shortCode);
        verify(urlClickRepository)
                .findByUrlOrderByClickedAtDesc(url);
    }

    @Test
    void getUrlClicksStats_shouldReturnStatsForUrlOwner() {
        String shortCode = "abc123";

        User currentUser = new User();
        currentUser.setId(1L);

        Url url = new Url();
        url.setUser(currentUser);

        User clickUser = new User();
        clickUser.setEmail("clicker@example.com");

        UrlClick click = new UrlClick();
        click.setUser(clickUser);
        click.setClickedAt(LocalDateTime.now());

        when(currentUserService.getCurrentUser())
                .thenReturn(currentUser);

        when(urlCacheService.getUrl(shortCode))
                .thenReturn(url);

        when(urlClickRepository.findByUrlOrderByClickedAtDesc(url))
                .thenReturn(List.of(click));

        OwnedUrlClickStatsResponse result =
                urlService.getUrlClicksStats(shortCode);

        assertThat(result.totalUrlClicks()).isEqualTo(1);
        assertThat(result.clickDetailsList()).hasSize(1);
        assertThat(result.clickDetailsList().getFirst().user())
                .isEqualTo("clicker@example.com");

        verify(urlClickRepository)
                .findByUrlOrderByClickedAtDesc(url);
    }

    @Test
    void getUrlClicksStats_shouldThrowExceptionWhenCurrentUserIsNotOwner() {
        User owner = new User();
        owner.setId(1L);

        User currentUser = new User();
        currentUser.setId(2L);

        Url url = new Url();
        url.setUser(owner);

        when(currentUserService.getCurrentUser())
                .thenReturn(currentUser);

        when(urlCacheService.getUrl("abc123"))
                .thenReturn(url);

                assertThatThrownBy(() ->
                        urlService.getUrlClicksStats("abc123")
                )
                        .isInstanceOf(ShortcodeNotFoundException.class)
                        .hasMessage("abc123 Not Found");

        verifyNoInteractions(urlClickRepository);
    }

}
