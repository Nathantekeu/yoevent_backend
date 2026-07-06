package com.yoevent.event_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Filter;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "saved_event", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "event_id"})})
@Filter(name = "tenantFilter", condition = "tenant_id = :tenant_id")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedEvent {

    @Column(name = "tenant_id")
    private UUID tenantId;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
