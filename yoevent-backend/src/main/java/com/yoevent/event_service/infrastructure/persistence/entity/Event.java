package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;


@Entity
@Table(name = "event")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(name = "organizer_id")
    private UUID organizerId;

    @ManyToOne
    @JoinColumn(name = "event_type_id")
    private EventType eventType;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private EventCategory eventCategory;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "format")
    private String format;

    @Column(name = "status")
    private String status;

    @Column(name = "visibility")
    private String visibility;

    @Column(name = "cover_image")
    private String coverImage;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(name = "max_exhibitors")
    private Integer maxExhibitors;

    @Column(name = "is_paid")
    private Boolean isPaid;

    @Column(name = "currency")
    private String currency;

    @Column(name = "slug")
    private String slug;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "themes")
    private String themes;

    @Column(name = "motto")
    private String motto;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private java.util.List<EventSection> sections;
}