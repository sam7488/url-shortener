package np.sumit.url_shortener.service;

import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
class UrlCacheServiceCacheTest {

    @Autowired
    private UrlCacheService urlCacheService;

    @MockitoBean
    private UrlRepository urlRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void clearCache() {
        Objects.requireNonNull(
                cacheManager.getCache("urls")
        ).clear();
    }

    @Test
    void getUrl_shouldUseCache() {

        String shortCode = "cache1";

        Url url = new Url();

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.of(url));

        Url firstCall = urlCacheService.getUrl(shortCode);

        Url secondCall = urlCacheService.getUrl(shortCode);

        assertThat(firstCall.getShortCode()).isEqualTo(url.getShortCode());
        assertThat(secondCall.getShortCode()).isEqualTo(url.getShortCode());

        verify(urlRepository, times(1))
                .findByShortCode(shortCode);
    }
}