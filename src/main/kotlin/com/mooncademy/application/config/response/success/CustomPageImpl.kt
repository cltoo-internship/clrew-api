package com.mooncademy.application.config.response.success

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import java.util.function.Function
import kotlin.math.ceil

/**
 * QueryDSL 로 content 와 count 를 따로 조회한 뒤 Page 로 감쌀 때 쓰는 구현체.
 * (PageImpl 과 달리 total 을 그대로 신뢰하고, 직렬화 시 불필요한 pageable 중첩을 피하기 위해 둔다)
 */
class CustomPageImpl<T>(
    content: List<T>,
    private val pageable: Pageable,
    private val total: Long,
) : Page<T> {

    private val content: List<T> = ArrayList(content)

    override fun getContent(): List<T> = content

    override fun getPageable(): Pageable = pageable

    override fun getTotalPages(): Int =
        if (pageable.pageSize == 0) 1 else ceil(total / pageable.pageSize.toDouble()).toInt()

    override fun getTotalElements(): Long = total

    override fun hasNext(): Boolean = pageable.offset + pageable.pageSize < total

    override fun isLast(): Boolean = !hasNext()

    override fun getNumberOfElements(): Int = content.size

    override fun getSize(): Int = pageable.pageSize

    override fun getNumber(): Int = pageable.pageNumber

    override fun hasPrevious(): Boolean = pageable.pageNumber > 0

    override fun isFirst(): Boolean = !hasPrevious()

    override fun getSort(): Sort = pageable.sort

    override fun isEmpty(): Boolean = content.isEmpty()

    override fun iterator(): MutableIterator<T> = content.toMutableList().iterator()

    override fun hasContent(): Boolean = content.isNotEmpty()

    override fun nextPageable(): Pageable = if (hasNext()) pageable.next() else Pageable.unpaged()

    override fun previousPageable(): Pageable = if (hasPrevious()) pageable.previousOrFirst() else Pageable.unpaged()

    override fun <U : Any?> map(converter: Function<in T, out U>): Page<U> =
        CustomPageImpl(content.map { converter.apply(it) }, pageable, total)
}
