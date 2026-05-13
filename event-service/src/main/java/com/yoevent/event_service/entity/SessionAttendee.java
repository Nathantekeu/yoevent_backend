package com.yoevent.event_service.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "session_attendee")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionAttendee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private Session session;

    @Column(name = "registration_id")
    private UUID registrationId;

    @Column(name = "checked_in")
    private Boolean checkedIn;

}
