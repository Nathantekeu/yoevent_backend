package com.yoevent.event_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sponsorship_package")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SponsorshipPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "package_id")
    private UUID packageId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "benefits")
    private String benefits;

    @Column(name = "max_sponsors")
    private Integer maxSponsors;

}
