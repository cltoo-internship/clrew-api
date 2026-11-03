package com.mooncademy.application.module.media.bo

import com.mooncademy.application.module.media.entity.Media
import com.mooncademy.application.module.media.repository.MediaRepository
import com.mooncademy.application.module.media.storage.MediaStorage
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Component
class MediaBo(
    private val mediaRepository: MediaRepository,
    private val mediaStorage: MediaStorage,
) {
    fun uploadMedia(memberId: Long, file: MultipartFile): Long {
        val storageKey = "media/$memberId/${UUID.randomUUID()}"
        val contentType = file.contentType ?: MediaType.APPLICATION_OCTET_STREAM_VALUE

        file.inputStream.use { mediaStorage.upload(storageKey, contentType, file.size, it) }

        val media = mediaRepository.saveMedia(
            Media(
                memberId = memberId,
                storageKey = storageKey,
                contentType = contentType,
                fileSize = file.size,
            ),
        )

        return media.id!!
    }

    fun createAccessUrl(storageKey: String): String = mediaStorage.createAccessUrl(storageKey)
}
