package np.sumit.url_shortener.service;

import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.dto.response.ClickDetails;
import np.sumit.url_shortener.dto.response.OwnedUrlClickStatsResponse;
import np.sumit.url_shortener.dto.response.UrlResponse;
import np.sumit.url_shortener.dto.response.UrlClicksStatsResponse;
import np.sumit.url_shortener.entity.Url;
import np.sumit.url_shortener.entity.UrlClick;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.ExpiredCodeException;
import np.sumit.url_shortener.exception.ShortcodeNotFoundException;
import np.sumit.url_shortener.mapper.UrlMapper;
import np.sumit.url_shortener.repository.UrlClickRepository;
import np.sumit.url_shortener.repository.UrlRepository;
import np.sumit.url_shortener.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.InvalidUrlException;

import java.net.URI;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlCacheService urlCacheService;
    private final UrlClickService urlClickService;

    private final CurrentUserService currentUserService;

    private final UrlRepository urlRepository;
    private final UrlClickRepository urlClickRepository;

    private final UrlMapper urlMapper;

    public UrlResponse createShortUrl(String originalUrl) {

        validateUrl(originalUrl);

        String shortCode;

        do {
            shortCode = generateShortCode();
        } while(urlRepository.existsByShortCode(shortCode));

        Url url = urlMapper.toEntity(originalUrl, shortCode);

        Optional<User> currentUser = currentUserService.getOptionalCurrentUser();

        currentUser.ifPresent(url::setUser);

        urlRepository.save(url);

        return urlMapper.toResponse(url);
    }

    private void validateUrl(String url) {
        try {
            URI uri = URI.create(url);

            if (uri.getScheme() == null ||
                    (!uri.getScheme().equalsIgnoreCase("http")
                            && !uri.getScheme().equalsIgnoreCase("https"))) {
                throw new InvalidUrlException("URL must use HTTP or HTTPS");
            }

            if (uri.getHost() == null) {
                throw new InvalidUrlException("Invalid URL");
            }
        }
        catch (IllegalArgumentException e) {
            throw new InvalidUrlException("Invalid URL");
        }
    }

    private final SecureRandom random = new SecureRandom();

    private String generateShortCode() {
        String characters =
                "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        int length = 7;

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(characters.charAt(
                    random.nextInt(characters.length()))
            );
        }

        return result.toString();
    }

    @Transactional
    public String getOriginalUrl(String shortCode, String ipAddress) {

        Url url = urlCacheService.getUrl(shortCode);

        if (url.getExpiresAt() != null
                && url.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new ExpiredCodeException(
                    "Url for " + shortCode + " is expired"
            );
        }

        urlClickService.recordClick(url, ipAddress, currentUserService.getOptionalCurrentUser().orElse(null));

        return url.getOriginalUrl();
    }

    public List<UrlClicksStatsResponse> getUrlStats(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ShortcodeNotFoundException(
                                "Url for " + shortCode + " Not Found"
                        )
                );

        List<UrlClick> urlClicks = urlClickRepository.findByUrlOrderByClickedAtDesc(url);

        return IntStream.range(0, urlClicks.size())
                .mapToObj(
                    count -> {
                        UrlClick urlClick = urlClicks.get(count);

                        String userEmail = urlClick.getUser() != null
                                ? urlClick.getUser().getEmail()
                                : "Anonymous";

                        return new UrlClicksStatsResponse(
                                (long) count + 1,
                                userEmail,
                                urlClick.getClickedAt(),
                                urlClick.getIpAddress()
                        );
                    }
                ).toList();
    }

    public OwnedUrlClickStatsResponse getUrlClicksStats(String shortCode) {

        User currentUser = currentUserService.getCurrentUser();

        Url url = urlCacheService.getUrl(shortCode);

        if(url.getUser() == null
                || !url.getUser().getId().equals(currentUser.getId())
        ) {
            throw new ShortcodeNotFoundException(
                    shortCode + " Not Found"
            );
        }

        List<UrlClick> urlClicks = urlClickRepository.findByUrlOrderByClickedAtDesc(url);

        List<ClickDetails> clickDetailsList =
                urlClicks.stream()
                        .map(click ->
                            new ClickDetails(
                                    click.getUser() != null ? click.getUser().getEmail() : null,
                                    click.getClickedAt()
                            )
                        ).toList();

        return new OwnedUrlClickStatsResponse(
                (long) urlClicks.size(),
                clickDetailsList
        );

    }

    public List<UrlResponse> getMyUrls() {
        User currentUser = currentUserService.getCurrentUser();

        List<Url> urls = urlRepository.findAllByUser(currentUser);

        return urls
                .stream()
                .map(urlMapper::toResponse)
                .toList();
    }
}
