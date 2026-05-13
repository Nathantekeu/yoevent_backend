package com.yoevent.event_service.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "session_speaker")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionSpeaker {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private Session session;

    @Column(name = "speaker_id")
    private UUID speakerId;

    @Column(name = "role")
    private String role;

}
