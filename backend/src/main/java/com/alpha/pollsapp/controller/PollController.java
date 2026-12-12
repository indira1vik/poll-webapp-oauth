package com.alpha.pollsapp.controller;

import com.alpha.pollsapp.dto.*;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.service.PollService;
import com.alpha.pollsapp.service.UserService;
import com.alpha.pollsapp.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
public class PollController {
    private final PollService pollService;
    private final VoteService voteService;
    private final UserService userService;

    public PollController(PollService pollService, VoteService voteService, UserService userService) {
        this.pollService = pollService;
        this.voteService = voteService;
        this.userService = userService;
    }

    private User currentUser(OAuth2AuthenticationToken auth) {
        return userService.findOrCreate(auth.getAuthorizedClientRegistrationId(), auth.getPrincipal());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PollResponse create(OAuth2AuthenticationToken auth, @Valid @RequestBody CreatePollRequest req) {
        return PollResponse.from(
                pollService.createPoll(currentUser(auth), req.question(), req.closesAt(), req.options()));
    }

    @GetMapping("/{id}")
    public PollResponse get(@PathVariable Long id) {
        return PollResponse.from(pollService.getPoll(id));
    }

    @GetMapping
    public List<PollResponse> all() {
        return pollService.getAllPolls().stream().map(PollResponse::from).toList();
    }

    @PutMapping("/{id}")
    public PollResponse update(OAuth2AuthenticationToken auth, @PathVariable Long id, @Valid @RequestBody UpdatePollRequest req) {
        return PollResponse.from(pollService.updatePoll(currentUser(auth), id, req.question(), req.newOptions()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(OAuth2AuthenticationToken auth, @PathVariable Long id) {
        pollService.deletePoll(currentUser(auth), id);
    }

    @PostMapping("/{id}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public void vote(OAuth2AuthenticationToken auth, @PathVariable Long id, @Valid @RequestBody VoteRequest req) {
        voteService.castVote(currentUser(auth), id, req.optionId());
    }

    @GetMapping("/{id}/results")
    public List<ResultResponse> results(@PathVariable Long id) {
        return voteService.getResults(id);
    }

    @GetMapping("/mine")
    public List<PollResponse> mine(OAuth2AuthenticationToken auth) {
        return pollService.getMyPolls(currentUser(auth)).stream().map(PollResponse::from).toList();
    }

    @GetMapping("/voted")
    public List<PollResponse> voted(OAuth2AuthenticationToken auth) {
        return voteService.getPollsIVotedOn(currentUser(auth)).stream().map(PollResponse::from).toList();
    }


}
