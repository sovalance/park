package com.amusement.park.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(name = "valid_for_days")
    private Integer validForDays;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "includes_food")
    private Boolean includesFood;

    @Column(name = "includes_rides")
    private Boolean includesRides;

    @Column(name = "fast_pass_included")
    private Boolean fastPassIncluded;

    @Column(name = "max_attractions")
    private Integer maxAttractions;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = true;
    }
}