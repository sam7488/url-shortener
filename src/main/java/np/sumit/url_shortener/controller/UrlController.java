package np.sumit.url_shortener.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import np.sumit.url_shortener.dto.request.CreateShortUrlRequest;
import np.sumit.url_shortener.dto.response.OwnedUrlClickStatsResponse;
import np.sumit.url_shortener.dto.response.UrlResponse;
import np.sumit.url_shortener.dto.response.UrlClicksStatsResponse;
import np.sumit.url_shortener.exception.RateLimitExceededException;
import np.sumit.url_shortener.service.RateLimitService;
import np.sumit.url_shortener.service.UrlService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;
    private final RateLimitService rateLimitService;

    @PostMapping
    public ResponseEntity<UrlResponse> createShortUrl(
            @RequestBody @Valid CreateShortUrlRequest request,
            HttpServletRequest httpRequest
    ) {

        String ipAddress = httpRequest.getRemoteAddr();

        if (!rateLimitService.isAllowed(ipAddress)) {
            throw new RateLimitExceededException(
                    "Too many requests. Please try again later."
            );
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(urlService.createShortUrl(request.url()));
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest httpRequest
    ) {

        String originalUrl = urlService.getOriginalUrl(
                shortCode,
                httpRequest.getRemoteAddr()
        );

        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping("/{shortCode}/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UrlClicksStatsResponse>> getUrlStats(@PathVariable String shortCode) {
        return ResponseEntity
                .ok(urlService.getUrlStats(shortCode));
    }

    @GetMapping("/{shortCode}/clicks")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OwnedUrlClickStatsResponse> getUrlClicksStats(@PathVariable String shortCode) {
        return ResponseEntity
                .ok(urlService.getUrlClicksStats(shortCode));
    }

    @GetMapping("/my")
    public ResponseEntity<List<UrlResponse>> getMyUrls() {
        return ResponseEntity
                .ok(urlService.getMyUrls());
    }
}
