package com.mooncademy.application.module.media.repository

import com.mooncademy.application.module.media.entity.Media
import org.springframework.stereotype.Component

@Component
class MediaRepository(
    private val mediaJpaRepository: MediaJpaRepository,
) {
    fun findActiveMedias(ids: List<Long>): List<Media> = mediaJpaRepository.findAllByIdInAndDeletedAtIsNull(ids)

    fun saveMedia(media: Media): Media = mediaJpaRepository.saveAndFlush(media)
}
