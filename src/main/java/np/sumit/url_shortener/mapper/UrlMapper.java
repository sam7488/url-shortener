package np.sumit.url_shortener.mapper;

import np.sumit.url_shortener.dto.response.UrlResponse;
import np.sumit.url_shortener.entity.Url;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class UrlMapper {

    public Url toEntity(String originalUrl, String short_code) {
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(short_code);
        url.setExpiresAt(LocalDateTime.now().plusDays(365));

        return url;
    }

    public UrlResponse toResponse(Url url) {
        return new UrlResponse(
                url.getOriginalUrl(),
                url.getShortCode(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );
    }
}
