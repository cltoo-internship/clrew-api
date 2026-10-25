package com.mooncademy.application.config.database

import org.hibernate.boot.model.FunctionContributions
import org.hibernate.dialect.PostgreSQLDialect
import org.hibernate.query.sqm.function.SqmFunctionRegistry
import org.hibernate.type.StandardBasicTypes
import org.hibernate.type.spi.TypeConfiguration

/**
 * QueryDSL/JPQL 에서 PostgreSQL 전용 집계 함수를 쓰기 위한 커스텀 Dialect.
 * (application.yml 의 spring.jpa.properties.hibernate.dialect 에 등록)
 *
 * 사용 예 (QueryDSL):
 *   Expressions.stringTemplate("group_concat_dialect({0})", tag.name)
 *
 * 도메인 전용 jsonb_agg 패턴이 필요하면 여기에 registerPattern 으로 추가한다.
 */
class CustomPostgreSQLDialect : PostgreSQLDialect() {
    override fun initializeFunctionRegistry(functionContributions: FunctionContributions) {
        super.initializeFunctionRegistry(functionContributions)

        val registry: SqmFunctionRegistry = functionContributions.functionRegistry
        val typeConfiguration: TypeConfiguration = functionContributions.typeConfiguration
        val stringType = typeConfiguration.basicTypeRegistry.resolve(StandardBasicTypes.STRING)

        // group_concat 함수를 string_agg(distinct) 로 등록
        registry.registerPattern(
            "group_concat_dialect",
            "string_agg(distinct ?1, ',')",
            stringType,
        )

        // 정렬 가능한 STRING_AGG 함수 (중복 포함)
        registry.registerPattern(
            "string_agg_ordered",
            "string_agg(?1, ',' order by ?2)",
            stringType,
        )

        // 정렬 가능한 STRING_AGG 함수 (DISTINCT)
        registry.registerPattern(
            "string_agg_distinct_ordered",
            "string_agg(distinct ?1, ',' order by ?2)",
            stringType,
        )

        // DISTINCT + ORDER BY (같은 표현식 기준) STRING_AGG 함수
        registry.registerPattern(
            "string_agg_distinct_self_ordered",
            "string_agg(distinct ?1, ',' order by ?1)",
            stringType,
        )
    }
}
