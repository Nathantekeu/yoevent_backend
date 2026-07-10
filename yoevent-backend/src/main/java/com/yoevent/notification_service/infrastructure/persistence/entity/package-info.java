@org.hibernate.annotations.FilterDef(
    name = "tenantFilter",
    parameters = {@org.hibernate.annotations.ParamDef(name = "tenant_id", type = java.util.UUID.class)}
)
package com.yoevent.notification_service.infrastructure.persistence.entity;
