package com.alpha.pollsapp.model;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "options")
@Getter
public class PollOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "poll_id")
    private Poll poll;

    @Column(nullable = false)
    private String text;

    protected PollOption() {
    }
    public PollOption(Poll poll, String text) {
        this.poll = poll;
        this.text = text;
    }
}
