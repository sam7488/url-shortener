package np.sumit.url_shortener.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateShortUrlRequest (
        @NotBlank(message = "URL cannot be blank")
        @URL(message = "URL must be a valid URL")
        String url
) {}
