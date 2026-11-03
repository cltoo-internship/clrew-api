package com.mooncademy.application.module.community.validator

import com.mooncademy.application.module.community.entity.CommunityPostCategory
import com.mooncademy.application.module.community.exception.CommunityException
import com.mooncademy.application.module.community.repository.CommunityRepository
import com.mooncademy.application.module.media.validator.ValidMediaFileValidator
import com.mooncademy.application.util.DateTimeUtils
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDate

@Component
class CommunityPostValidator(
    private val communityRepository: CommunityRepository,
) {
    /** 후기(afterRaceOnly) 말머리는 대회 당일 00시부터 쓸 수 있고 대회 참여 인증 사진이 1~3장 있어야 한다 */
    fun validateReviewPost(communityId: Long, communityPostCategory: CommunityPostCategory, imageCount: Int) {
        if (!communityPostCategory.afterRaceOnly) return

        val raceDate = communityRepository.findActiveRaceStartAtByCommunityId(communityId).toLocalDate()
        if (LocalDate.now(DateTimeUtils.SEOUL_ZONE).isBefore(raceDate)) {
            throw CommunityException.CommunityReviewPostNotOpenException()
        }

        if (imageCount !in REVIEW_POST_IMAGE_MIN_COUNT..REVIEW_POST_IMAGE_MAX_COUNT) {
            throw CommunityException.CommunityReviewPostImageCountException()
        }
    }

    fun validateImages(images: List<MultipartFile>) {
        val hasInvalidImage = images.any {
            it.isEmpty ||
                it.size > ValidMediaFileValidator.MAX_MEDIA_SIZE_BYTES ||
                it.contentType?.startsWith("image/") != true
        }
        if (hasInvalidImage) {
            throw CommunityException.CommunityPostImageInvalidException()
        }
    }

    companion object {
        const val REVIEW_POST_IMAGE_MIN_COUNT = 1
        const val REVIEW_POST_IMAGE_MAX_COUNT = 3
    }
}
