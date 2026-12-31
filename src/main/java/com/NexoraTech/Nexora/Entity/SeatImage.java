package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "seat_images")
@Getter
@Setter
public class SeatImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    @JsonIgnore
    private seat seat;

    @Column(name = "image_type", nullable = false, length = 30)
    private String imageType; // GALLERY, INSTALLED, STITCHING

    @Column(name = "image_url", columnDefinition = "TEXT", nullable = false)
    private String imageUrl;

    public SeatImage() {
    }

    public SeatImage(seat seat, String imageType, String imageUrl) {
        this.seat = seat;
        this.imageType = imageType;
        this.imageUrl = imageUrl;
    }
}
