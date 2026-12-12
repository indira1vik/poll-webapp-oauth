package com.alpha.pollsapp.service;

import com.alpha.pollsapp.exception.ConflictException;
import com.alpha.pollsapp.exception.NotFoundException;
import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.PollOption;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.model.Vote;
import com.alpha.pollsapp.repository.PollOptionRepo;
import com.alpha.pollsapp.repository.PollRepo;
import com.alpha.pollsapp.repository.VoteRepo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {
    @Mock
    PollRepo pollRepo;
    @Mock
    PollOptionRepo pollOptionRepo;
    @Mock
    VoteRepo voteRepo;
    @InjectMocks VoteService voteService;

    private final User creator = userWithId(1L);
    private final User voter = userWithId(2L);

    private User userWithId(Long id) {
        User u = new User("github", String.valueOf(id), "User" + id, "u" + id + "@example.com");
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private Poll pollWithId(Long id, Instant closesAt) {
        Poll p = new Poll(creator, "Q?", closesAt);
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    private PollOption optionWithId(Long id, Poll poll) {
        PollOption o = new PollOption(poll, "Option " + id);
        ReflectionTestUtils.setField(o, "id", id);
        return o;
    }

    @Test
    void castVote_savesVoteForPollOptionAndUser() {
        Poll poll = pollWithId(1L, null);
        PollOption option = optionWithId(10L, poll);

        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findById(10L)).thenReturn(Optional.of(option));
        when(voteRepo.existsByPollAndUser(poll, voter)).thenReturn(false);

        voteService.castVote(voter, 1L, 10L);

        ArgumentCaptor<Vote> captor = ArgumentCaptor.forClass(Vote.class);
        verify(voteRepo).saveAndFlush(captor.capture());
        Vote saved = captor.getValue();
        assertThat(saved.getPoll()).isSameAs(poll);
        assertThat(saved.getOption()).isSameAs(option);
        assertThat(saved.getUser()).isSameAs(voter);
    }

    @Test
    void castVote_throwsNotFoundWhenPollMissing() {
        when(pollRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voteService.castVote(voter, 99L, 10L))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(voteRepo);
    }

    @Test
    void castVote_rejectsClosedPoll() {
        Poll closed = pollWithId(1L, Instant.now().minus(1, ChronoUnit.HOURS));
        when(pollRepo.findById(1L)).thenReturn(Optional.of(closed));

        assertThatThrownBy(() -> voteService.castVote(voter, 1L, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("closed");

        verifyNoInteractions(voteRepo);
    }

    @Test
    void castVote_rejectsOptionFromAnotherPoll() {
        Poll poll = pollWithId(1L, null);
        Poll otherPoll = pollWithId(2L, null);
        PollOption foreignOption = optionWithId(20L, otherPoll);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findById(20L)).thenReturn(Optional.of(foreignOption));

        assertThatThrownBy(() -> voteService.castVote(voter, 1L, 20L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("does not belong");

        verify(voteRepo, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    void castVote_rejectsSecondVoteByServiceCheck() {
        Poll poll = pollWithId(1L, null);
        PollOption option = optionWithId(10L, poll);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findById(10L)).thenReturn(Optional.of(option));
        when(voteRepo.existsByPollAndUser(poll, voter)).thenReturn(true);

        assertThatThrownBy(() -> voteService.castVote(voter, 1L, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already voted");

        verify(voteRepo, never()).saveAndFlush(any(Vote.class));
    }

    @Test
    void castVote_translatesDbUniqueViolationIntoConflict() {
        Poll poll = pollWithId(1L, null);
        PollOption option = optionWithId(10L, poll);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findById(10L)).thenReturn(Optional.of(option));
        when(voteRepo.existsByPollAndUser(poll, voter)).thenReturn(false);
        when(voteRepo.saveAndFlush(any(Vote.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> voteService.castVote(voter, 1L, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already voted");
    }
}
