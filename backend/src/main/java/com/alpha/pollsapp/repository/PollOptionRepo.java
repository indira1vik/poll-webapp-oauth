package com.alpha.pollsapp.repository;

import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.PollOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollOptionRepo extends JpaRepository<PollOption, Long> {
    List<PollOption> findByPollOrderById(Poll poll);
}
