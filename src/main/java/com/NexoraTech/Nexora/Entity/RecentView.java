package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "recent_views")
@Getter
@Setter
public class RecentView extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    @JsonIgnore
    private seat seat;

    private LocalDateTime viewedAt;

    @JsonProperty("seatId")
    public Long getSeatId() {
        return seat != null ? seat.getId() : null;
    }

    @JsonProperty("seatName")
    public String getSeatName() {
        return seat != null ? seat.getSeatProductName() : null;
    }
}
