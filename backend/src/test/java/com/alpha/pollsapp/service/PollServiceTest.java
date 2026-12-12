package com.alpha.pollsapp.service;

import com.alpha.pollsapp.exception.ForbiddenException;
import com.alpha.pollsapp.exception.NotFoundException;
import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.PollOption;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.repository.PollOptionRepo;
import com.alpha.pollsapp.repository.PollRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PollServiceTest {
    @Mock
    PollRepo pollRepo;
    @Mock
    PollOptionRepo pollOptionRepo;
    @InjectMocks
    PollService pollService;

    private User userWithId(Long id) {
        User u = new User("github", String.valueOf(id), "User" + id, "u" + id + "@example.com");
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private final User creator = userWithId(1L);

    @Test
    void createPoll_savesPollAndOneOptionPerText() {
        when(pollRepo.save(any(Poll.class))).thenAnswer(inv -> inv.getArgument(0));

        Poll result = pollService.createPoll(creator, "Best language?", null, List.of("Java", "Kotlin"));

        assertThat(result.getQuestion()).isEqualTo("Best language?");
        assertThat(result.getCreator()).isSameAs(creator);
        verify(pollOptionRepo, times(2)).save(any(PollOption.class));
    }

    @Test
    void createPoll_rejectsFewerThanTwoOptions() {
        assertThatThrownBy(() -> pollService.createPoll(creator, "Q?", null, List.of("Only one")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("2 to 6");

        verifyNoInteractions(pollRepo, pollOptionRepo);
    }

    @Test
    void createPoll_rejectsMoreThanSixOptions() {
        List<String> seven = List.of("1", "2", "3", "4", "5", "6", "7");

        assertThatThrownBy(() -> pollService.createPoll(creator, "Q?", null, seven))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(pollRepo, pollOptionRepo);
    }

    @Test
    void getPoll_throwsNotFoundWhenMissing() {
        when(pollRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pollService.getPoll(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updatePoll_forbiddenForNonCreator() {
        Poll poll = new Poll(creator, "Old question", null);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        User stranger = userWithId(2L);

        assertThatThrownBy(() -> pollService.updatePoll(stranger, 1L, "Hacked", List.of("X")))
                .isInstanceOf(ForbiddenException.class);

        assertThat(poll.getQuestion()).isEqualTo("Old question");
        verify(pollOptionRepo, never()).save(any(PollOption.class));
    }

    @Test
    void updatePoll_changesQuestionAndAddsNewOptions() {
        Poll poll = new Poll(creator, "Old question", null);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findByPollOrderById(poll))
                .thenReturn(List.of(new PollOption(poll, "A"), new PollOption(poll, "B")));

        Poll result = pollService.updatePoll(creator, 1L, "New question", List.of("C"));

        assertThat(result.getQuestion()).isEqualTo("New question");
        verify(pollOptionRepo, times(1)).save(any(PollOption.class));
    }

    @Test
    void updatePoll_rejectsWhenTotalOptionsWouldExceedSix() {
        Poll poll = new Poll(creator, "Q", null);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        when(pollOptionRepo.findByPollOrderById(poll))
                .thenReturn(Collections.nCopies(5, new PollOption(poll, "x")));

        assertThatThrownBy(() -> pollService.updatePoll(creator, 1L, "Q", List.of("6th", "7th")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at most 6");

        verify(pollOptionRepo, never()).save(any(PollOption.class));
    }

    @Test
    void deletePoll_deletesWhenCallerIsCreator() {
        Poll poll = new Poll(creator, "Q", null);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));

        pollService.deletePoll(creator, 1L);

        verify(pollRepo).delete(poll);
    }

    @Test
    void deletePoll_forbiddenForNonCreator() {
        Poll poll = new Poll(creator, "Q", null);
        when(pollRepo.findById(1L)).thenReturn(Optional.of(poll));
        User stranger = userWithId(2L);

        assertThatThrownBy(() -> pollService.deletePoll(stranger, 1L))
                .isInstanceOf(ForbiddenException.class);

        verify(pollRepo, never()).delete(any(Poll.class));
    }

    @Test
    void getMyPolls_returnsPollsOfThatCreator() {
        Poll p1 = new Poll(creator, "Q1", null);
        Poll p2 = new Poll(creator, "Q2", null);
        when(pollRepo.findByCreator(creator)).thenReturn(List.of(p1, p2));

        List<Poll> result = pollService.getMyPolls(creator);

        assertThat(result).containsExactly(p1, p2);
    }

    @Test
    void getAllPolls_returnsEmptyListWhenNoPolls() {
        when(pollRepo.findAllByOrderByIdDesc()).thenReturn(List.of());

        assertThat(pollService.getAllPolls()).isEmpty();
    }

}
