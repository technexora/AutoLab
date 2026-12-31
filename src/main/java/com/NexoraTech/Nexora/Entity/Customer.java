package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "customers")
@Getter
@Setter
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_code", unique = true, nullable = false, length = 50)
    private String customerCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    @JsonIgnore
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Column(length = 1000)
    private String address;

    @Column(nullable = false, length = 50)
    private String status = "Active"; // VIP, Dealer Partner, Active, Inactive

    private LocalDate joinedAt;

    private String preferredBrand;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private Boolean deleted = false;

    @JsonProperty("avatar")
    public String getAvatar() {
        if (name == null || name.isBlank()) {
            return "CU";
        }
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
            if (sb.length() == 2) {
                break;
            }
        }
        return sb.length() > 0 ? sb.toString() : "CU";
    }
}
