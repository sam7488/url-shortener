package np.sumit.url_shortener.service;

import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.exception.ShortcodeNotFoundException;
import np.sumit.url_shortener.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlCacheServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlCacheService urlCacheService;

    @Test
    void getUrl_shouldGetUrlSuccessfully() {
        String shortCode = "short1";

        Url url = new Url();

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.of(url));

        assertThat(urlCacheService.getUrl(shortCode))
                .isEqualTo(url);

        verify(urlRepository).findByShortCode(shortCode);
    }

    @Test
    void getUrl_shouldThrowUrlNotFoundException() {
        String shortCode = "short1";

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> urlCacheService.getUrl(shortCode))
                .isInstanceOf(ShortcodeNotFoundException.class)
                .hasMessage("Url for " + shortCode + " Not Found");
    }
}
