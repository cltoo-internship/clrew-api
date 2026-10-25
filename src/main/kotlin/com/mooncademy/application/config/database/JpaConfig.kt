package com.mooncademy.application.config.database

import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

/**
 * JPA Auditing 활성화 (@CreatedDate / @LastModifiedDate).
 * createdBy/updatedBy 가 필요해지면 AuditorAware<String> 빈을 추가하고 @EnableJpaAuditing(auditorAwareRef = ...) 로 연결한다.
 */
@Configuration
@EnableJpaAuditing
class JpaConfig
