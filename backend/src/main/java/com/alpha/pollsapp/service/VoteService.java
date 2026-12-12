package com.alpha.pollsapp.service;

import com.alpha.pollsapp.dto.ResultResponse;
import com.alpha.pollsapp.exception.ConflictException;
import com.alpha.pollsapp.exception.NotFoundException;
import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.PollOption;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.model.Vote;
import com.alpha.pollsapp.repository.PollOptionRepo;
import com.alpha.pollsapp.repository.PollRepo;
import com.alpha.pollsapp.repository.VoteRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;

@Service
public class VoteService {
    private final PollRepo pollRepo;
    private final PollOptionRepo pollOptionRepo;
    private final VoteRepo voteRepo;

    public VoteService(PollRepo pollRepo, PollOptionRepo pollOptionRepo, VoteRepo voteRepo) {
        this.pollRepo = pollRepo;
        this.pollOptionRepo = pollOptionRepo;
        this.voteRepo = voteRepo;
    }

    @Transactional
    public void castVote(User user, Long pollId, Long optionId) {
        Poll poll = pollRepo.findById(pollId)
                .orElseThrow(() -> new NotFoundException("Poll not found: " + pollId));

        if (poll.isClosed(Instant.now())) {
            throw new ConflictException("This poll is closed");
        }

        PollOption option = pollOptionRepo.findById(optionId)
                .filter(o -> o.getPoll().getId().equals(pollId))
                .orElseThrow(() -> new IllegalArgumentException("Option does not belong to this poll"));

        if (voteRepo.existsByPollAndUser(poll, user)) {
            throw new ConflictException("You have already voted on this poll");
        }

        try {
            voteRepo.saveAndFlush(new Vote(poll, option, user));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("You have already voted on this poll");
        }
    }

    @Transactional(readOnly = true)
    public List<ResultResponse> getResults(Long pollId) {
        Poll poll = pollRepo.findById(pollId)
                .orElseThrow(() -> new NotFoundException("Poll not found: " + pollId));
        return voteRepo.findResultsByPoll(poll);
    }

    @Transactional(readOnly = true)
    public List<Poll> getPollsIVotedOn(User user) {
        return voteRepo.findPollsVotedBy(user);
    }

}
