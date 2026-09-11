package np.sumit.url_shortener.service;

import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.exception.ShortcodeNotFoundException;
import np.sumit.url_shortener.repository.UrlRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UrlCacheService {

    private final UrlRepository urlRepository;

    @Cacheable(
            value = "urls",
            key = "#shortCode"
    )
    public Url getUrl(String shortCode) {

        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ShortcodeNotFoundException(
                                "Url for " + shortCode + " Not Found"
                        )
                );
    }
}
