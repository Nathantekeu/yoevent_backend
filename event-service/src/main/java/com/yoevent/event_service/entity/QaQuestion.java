package com.yoevent.event_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity
@Table(name = "qa_question")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class QaQuestion {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "question_id")
    private UUID questionId;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private Session session;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "question_text")
    private String questionText;

    @Column(name = "is_anonymous")
    private Boolean isAnonymous;

    @Column(name = "is_answered")
    private Boolean isAnswered;

    @Column(name = "answer_text")
    private String answerText;

    @Column(name = "upvotes")
    private Integer upvotes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

}
