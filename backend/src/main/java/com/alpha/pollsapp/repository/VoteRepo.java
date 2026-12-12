package com.alpha.pollsapp.repository;

import com.alpha.pollsapp.dto.ResultResponse;
import com.alpha.pollsapp.model.Poll;
import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VoteRepo extends JpaRepository<Vote, Long> {
    boolean existsByPollAndUser(Poll poll, User user);

    @Query("""
        select new com.alpha.pollsapp.dto.ResultResponse(o.id, o.text, count(v))
        from PollOption o left join Vote v on v.option = o
        where o.poll = :poll
        group by o.id, o.text
        order by o.id
        """)
    List<ResultResponse> findResultsByPoll(@Param("poll") Poll poll);

    @Query("select v.poll from Vote v where v.user = :user order by v.id desc")
    List<Poll> findPollsVotedBy(@Param("user") User user);
}
