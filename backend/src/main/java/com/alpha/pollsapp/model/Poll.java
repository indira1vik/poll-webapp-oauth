package com.alpha.pollsapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "polls")
@Getter
public class Poll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id")
    private User creator;

    @Setter
    @Column(nullable = false)
    private String question;

    @Setter
    @Column(name = "closes_at")
    private Instant closesAt;

    protected Poll() {
    }
    public Poll(User creator, String question, Instant closesAt) {
        this.creator = creator;
        this.question = question;
        this.closesAt = closesAt;
    }

    public boolean isClosed(Instant now) {
        return closesAt != null && !now.isBefore(closesAt);
    }
}
