package com.alpha.pollsapp.service;

import com.alpha.pollsapp.exception.ForbiddenException;
import com.alpha.pollsapp.exception.NotFoundException;
import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.PollOption;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.repository.PollOptionRepo;
import com.alpha.pollsapp.repository.PollRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PollService {
    private static final int MIN_OPTIONS = 2;
    private static final int MAX_OPTIONS = 6;

    private final PollRepo pollRepo;
    private final PollOptionRepo pollOptionRepo;

    public PollService(PollRepo pollRepo, PollOptionRepo pollOptionRepo) {
        this.pollRepo = pollRepo;
        this.pollOptionRepo = pollOptionRepo;
    }

    @Transactional
    public Poll createPoll(User creator, String question, Instant closesAt, List<String> optionTexts) {
        if (optionTexts == null || optionTexts.size() < MIN_OPTIONS || optionTexts.size() > MAX_OPTIONS) {
            String msg = "A poll needs " + MIN_OPTIONS + " to " + MAX_OPTIONS + " options";
            throw new IllegalArgumentException(msg);
        }
        Poll poll = pollRepo.save(new Poll(creator, question, closesAt));
        for (String text : optionTexts) {
            pollOptionRepo.save(new PollOption(poll, text));
        }
        return poll;
    }

    @Transactional(readOnly = true)
    public Poll getPoll(Long pollId) {
        return pollRepo.findById(pollId)
                .orElseThrow(() -> new NotFoundException("Poll not found: " + pollId));
    }

    @Transactional(readOnly = true)
    public List<Poll> getMyPolls(User user) {
        return pollRepo.findByCreator(user);
    }

    @Transactional(readOnly = true)
    public List<Poll> getAllPolls() {
        return pollRepo.findAllByOrderByIdDesc();
    }

    @Transactional
    public Poll updatePoll(User user, Long pollId, String question, List<String> newOptions) {
        Poll poll = getPoll(pollId);
        if (!poll.getCreator().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the creator can modify this poll");
        }
        int existing = pollOptionRepo.findByPollOrderById(poll).size();
        if (existing + newOptions.size() > MAX_OPTIONS) {
            throw new IllegalArgumentException("A poll can have at most " + MAX_OPTIONS + " options");
        }
        poll.setQuestion(question);
        for (String text : newOptions) {
            pollOptionRepo.save(new PollOption(poll, text));
        }
        return poll;
    }

    @Transactional
    public void deletePoll(User user, Long pollId) {
        Poll poll = getPoll(pollId);
        if (!poll.getCreator().getId().equals(user.getId())) {
            throw new ForbiddenException("Only the creator can modify this poll");
        }
        pollRepo.delete(poll);
    }
}
