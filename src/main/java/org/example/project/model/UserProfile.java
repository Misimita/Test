package org.example.project.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
public class UserProfile {

    @Id
    private Integer id;

    private String fullName;
    private String phone;
    private String email;
    private String address;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
}