package com.phc.api_spring_security.service;

import com.phc.api_spring_security.dto.CreateTweetDTO;
import com.phc.api_spring_security.dto.FeedDTO;
import com.phc.api_spring_security.entities.Role;
import com.phc.api_spring_security.entities.Tweet;
import com.phc.api_spring_security.entities.User;
import com.phc.api_spring_security.repositories.TweetRepository;
import com.phc.api_spring_security.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;

    public TweetService(TweetRepository tweetRepository, UserRepository userRepository) {
        this.tweetRepository = tweetRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public void createTweet(CreateTweetDTO createTweetDTO, JwtAuthenticationToken token) {
        Optional<User> user = userRepository.findById(UUID.fromString(token.getName()));
        Tweet tweet = new Tweet();
        tweet.setUser(user.get());
        tweet.setContent(createTweetDTO.content());

        tweetRepository.save(tweet);
    }

    public void deleteTweet(Long id, JwtAuthenticationToken token) throws AccessDeniedException {
        Optional<User> user = userRepository.findById(UUID.fromString(token.getName()));
        Tweet tweet = tweetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tweet with id: " + id));

        var isAdmin = user.get().getRoles()
                .stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(Role.Values.ADMIN.name()));

        if(isAdmin || tweet.getUser().getUserId().equals(UUID.fromString(token.getName()))) {
            tweetRepository.delete(tweet);
        } else {
            throw new AccessDeniedException("You are not allowed to delete this tweet");
        }
    }
}
