package com.alpha.pollsapp.repository;

import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollRepo extends JpaRepository<Poll, Long> {
    List<Poll> findByCreator(User creator);
    List<Poll> findAllByOrderByIdDesc();
}
