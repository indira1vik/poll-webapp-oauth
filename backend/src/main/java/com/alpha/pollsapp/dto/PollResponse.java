package com.alpha.pollsapp.dto;

import com.alpha.pollsapp.model.Poll;

import java.time.Instant;

public record PollResponse(
        Long id,
        String question,
        Instant closesAt,
        boolean closed,
        Long creatorId
) {
    public static PollResponse from(Poll poll) {
        return new PollResponse(poll.getId(), poll.getQuestion(), poll.getClosesAt(),
                poll.isClosed(Instant.now()), poll.getCreator().getId());
    }
}
