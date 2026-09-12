package np.sumit.url_shortener.service;

import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.UrlClick;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.repository.UrlClickRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UrlClickServiceTest {

    @Mock
    private UrlClickRepository urlClickRepository;

    @InjectMocks
    private UrlClickService urlClickService;

    @Test
    void shouldRecordClicks() {

        Url url = new Url();
        String ipAddress = "123:43:34";
        User user = new User();

        UrlClick click = new UrlClick();

        when(urlClickRepository.save(any(UrlClick.class)))
                .thenReturn(click);

        urlClickService.recordClick(url, ipAddress, user);

        verify(urlClickRepository).save(any(UrlClick.class));
    }
}
