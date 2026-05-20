package com.ghassen.cryptoai.news;

import com.ghassen.cryptoai.news.dto.FearGreedDto;
import com.ghassen.cryptoai.news.dto.NewsItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NewsController {

    private final NewsItemRepository newsRepository;
    private final FearGreedService fearGreedService;

    @GetMapping("/news")
    public List<NewsItemDto> list(
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "48") int hours) {
        Instant since = Instant.now().minus(Duration.ofHours(hours));
        return newsRepository.findByPublishedAtAfterOrderByPublishedAtDesc(since)
                .stream().limit(limit).map(NewsItemDto::from).toList();
    }

    @GetMapping("/news/all")
    public List<NewsItemDto> listAll(@RequestParam(defaultValue = "100") int limit) {
        return newsRepository.findAllByOrderByPublishedAtDesc(PageRequest.of(0, limit))
                .stream().map(NewsItemDto::from).toList();
    }

    @GetMapping("/fear-greed")
    public FearGreedDto fearGreed(@RequestParam(defaultValue = "7") int limit) {
        return fearGreedService.getCurrentWithHistory(limit);
    }
}
