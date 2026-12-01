package com.linkflow.linkflow;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    // Create a shortened URL
    @PostMapping("/api/urls")
    public ResponseEntity<CreateUrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            Authentication authentication) {

        AppUser currentUser = (AppUser) authentication.getPrincipal();

        Url savedUrl = urlService.createShortUrl(
                request.getOriginalUrl(),
                request.getExpiresAt(),
                currentUser
        );

        String shortUrl = "http://localhost:8080/"
                + savedUrl.getShortCode();

        CreateUrlResponse response = new CreateUrlResponse(
                savedUrl.getOriginalUrl(),
                savedUrl.getShortCode(),
                shortUrl
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Redirect visitors to the original URL
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginalUrl(
            @PathVariable String shortCode) {

        Url url = urlService.getUrlAndIncrementClick(shortCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"
                ));

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }

    // Get analytics for the authenticated user's URL
    @GetMapping("/api/urls/{shortCode}/analytics")
    public ResponseEntity<UrlAnalyticsResponse> getUrlAnalytics(
            @PathVariable String shortCode,
            Authentication authentication) {

        AppUser currentUser = (AppUser) authentication.getPrincipal();

        UrlAnalyticsResponse analytics = urlService
                .getUrlAnalytics(shortCode, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Short URL not found"
                ));

        return ResponseEntity.ok(analytics);
    }

    // Get all URLs belonging to the authenticated user
    @GetMapping("/api/urls/my")
    public ResponseEntity<List<MyUrlResponse>> getMyUrls(
            Authentication authentication) {

        AppUser currentUser = (AppUser) authentication.getPrincipal();

        List<Url> urls = urlService.getAllUrlsByOwner(currentUser.getId());

        List<MyUrlResponse> response = urls.stream()
                .map(url -> new MyUrlResponse(
                        url.getShortCode(),
                        url.getOriginalUrl(),
                        "http://localhost:8080/" + url.getShortCode(),
                        url.getClickCount(),
                        url.getCreatedAt(),
                        url.getExpiresAt(),
                        url.getLastClickedAt()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }
}
