package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "qr_codes")
@Getter
@Setter
public class QrCodeRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "qr_id", unique = true, nullable = false, length = 100)
    private String qrId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", unique = true, nullable = false)
    @JsonIgnore
    private seat seat;

    @Column(length = 500)
    private String payload;

    @Column(length = 500)
    private String qrImagePath;

    @Column(nullable = false, length = 40)
    private String status = "Active"; // Active, Inactive, Archived

    private Long scanCount = 0L;

    private LocalDateTime generatedAt;

    private LocalDateTime lastScannedAt;

    private Boolean deleted = false;
}
