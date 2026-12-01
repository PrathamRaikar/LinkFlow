package com.linkflow.linkflow;

import java.util.UUID;
import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Transactional
    public Url createShortUrl(
            String originalUrl,
            LocalDateTime expiresAt,
            AppUser owner) {

        String shortCode;

        do {
            shortCode = UUID.randomUUID()
                            .toString()
                            .substring(0, 8);

        } while (urlRepository.findByShortCode(shortCode).isPresent());

        Url url = new Url();

        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setExpiresAt(expiresAt);
        url.setOwner(owner);

        return urlRepository.save(url);
    }

    public Optional<Url> getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }

    @Transactional
    public Optional<Url> getUrlAndIncrementClick(String shortCode) {

        Optional<Url> optionalUrl =
                urlRepository.findByShortCode(shortCode);

        if (optionalUrl.isEmpty()) {
            return Optional.empty();
        }

        Url url = optionalUrl.get();

        if (url.getExpiresAt() != null &&
                LocalDateTime.now().isAfter(url.getExpiresAt())) {
            return Optional.empty();
        }

        urlRepository.incrementClickCount(shortCode);

        return urlRepository.findByShortCode(shortCode);
    }

    public Optional<UrlAnalyticsResponse> getUrlAnalytics(
            String shortCode,
            Long ownerId) {

        Optional<Url> optionalUrl =
                urlRepository.findByShortCodeAndOwnerId(
                        shortCode,
                        ownerId
                );

        if (optionalUrl.isPresent()) {

            Url url = optionalUrl.get();

            UrlAnalyticsResponse response = new UrlAnalyticsResponse(
                    url.getShortCode(),
                    url.getOriginalUrl(),
                    url.getClickCount(),
                    url.getCreatedAt(),
                    url.getLastClickedAt()
            );

            return Optional.of(response);
        }

        return Optional.empty();
    }

    // Retrieve all URLs belonging to a specific user
    public List<Url> getAllUrlsByOwner(Long ownerId) {

        return urlRepository.findAllByOwnerId(ownerId);
    }
}
