package com.yoevent.event_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity
@Table(name = "event_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class EventSettings {
    @Column(name = "tenant_id")
    private UUID tenantId;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "setting_id")
    private UUID settingId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Column(name = "allow_waitlist")
    private Boolean allowWaitlist;

    @Column(name = "require_approval")
    private Boolean requireApproval;

    @Column(name = "show_attendee_count")
    private Boolean showAttendeeCount;

    @Column(name = "enable_networking")
    private Boolean enableNetworking;

    @Column(name = "enable_live_stream")
    private Boolean enableLiveStream;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields")
    private String customFields;

}
