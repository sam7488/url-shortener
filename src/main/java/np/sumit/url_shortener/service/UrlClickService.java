package np.sumit.url_shortener.service;

import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.UrlClick;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.repository.UrlClickRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UrlClickService {

    private final UrlClickRepository urlClickRepository;

    public void recordClick(Url url, String ipAddress, User user) {

        UrlClick click = new UrlClick();

        click.setUrl(url);
        click.setClickedAt(LocalDateTime.now());
        click.setIpAddress(ipAddress);
        if(user != null) {
            click.setUser(user);
        }

        urlClickRepository.save(click);
    }
}
