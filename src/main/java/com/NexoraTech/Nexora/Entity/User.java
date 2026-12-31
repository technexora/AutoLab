package com.NexoraTech.Nexora.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String status;

    private String companyTitle;

    @Column(length = 1000)
    private String address;

    @Column(length = 500)
    private String photoUrl;

    @Column(nullable = false)
    private String password;
}
