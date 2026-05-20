package com.ghassen.cryptoai.news;

import com.ghassen.cryptoai.domain.NewsItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface NewsItemRepository extends JpaRepository<NewsItem, Long> {
    boolean existsByUrl(String url);

    List<NewsItem> findByPublishedAtAfterOrderByPublishedAtDesc(Instant since);

    List<NewsItem> findAllByOrderByPublishedAtDesc(Pageable pageable);

    Optional<NewsItem> findTopByOrderByPublishedAtDesc();
}
