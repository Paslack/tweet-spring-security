package com.phc.api_spring_security.controller;

import com.phc.api_spring_security.dto.CreateTweetDTO;
import com.phc.api_spring_security.dto.FeedDTO;
import com.phc.api_spring_security.dto.FeedItemDTO;
import com.phc.api_spring_security.repositories.TweetRepository;
import com.phc.api_spring_security.service.TweetService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/tweets")
public class TweetController {

    private final TweetService tweetService;
    private final TweetRepository tweetRepository;

    public TweetController(TweetService tweetService, TweetRepository tweetRepository) {
        this.tweetService = tweetService;
        this.tweetRepository = tweetRepository;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_BASIC')")
    public ResponseEntity<Void> createTweet(@RequestBody CreateTweetDTO createTweetDTO, JwtAuthenticationToken token) {
        tweetService.createTweet(createTweetDTO, token);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('SCOPE_ADMIN','SCOPE_BASIC')")
    public ResponseEntity<Void> deleteTweet(@PathVariable Long id, JwtAuthenticationToken token) throws AccessDeniedException {
        tweetService.deleteTweet(id, token);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/feed")
    public ResponseEntity<FeedDTO> feed(@RequestParam(value = "page", defaultValue = "0") int page, @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        var tweets = tweetRepository.findAll(PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(tweet -> new FeedItemDTO(
                        tweet.getTweetId(),
                        tweet.getContent(),
                        tweet.getUser().getUsername())
                );
        return ResponseEntity.ok().body(new FeedDTO(tweets.getContent(),page, pageSize, tweets.getTotalPages(), tweets.getTotalElements()));
    }
}
