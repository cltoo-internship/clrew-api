package com.mooncademy.application.module.community.exception

import com.mooncademy.application.config.response.common.enums.ErrorCode
import com.mooncademy.application.config.response.error.exception.AppException
import org.springframework.http.HttpStatus

sealed class CommunityException(
    statusCode: HttpStatus,
    message: String,
    cause: Throwable? = null,
    errorCode: ErrorCode = ErrorCode.E004,
) : AppException(statusCode, message, cause, errorCode) {

    class CommunityNotFoundException(
        message: String = "커뮤니티를 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.NOT_FOUND, message)

    class CommunityDuplicatedRaceException(
        message: String = "이미 커뮤니티가 있는 대회입니다.",
        cause: Throwable? = null,
    ) : CommunityException(HttpStatus.CONFLICT, message, cause)

    class CommunityPostCategoryNotFoundException(
        message: String = "선택한 말머리를 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CommunityReviewPostNotOpenException(
        message: String = "후기는 대회 당일 00시부터 쓸 수 있습니다.",
    ) : CommunityException(HttpStatus.BAD_REQUEST, message)

    class CommunityReviewPostImageCountException(
        message: String = "대회 참여 인증 사진을 1~3장 올려 주세요.",
    ) : CommunityException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CommunityPostImageInvalidException(
        message: String = "사진은 10MB 이하의 이미지 파일만 올릴 수 있습니다.",
    ) : CommunityException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CommunityPostNotFoundException(
        message: String = "게시글을 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.NOT_FOUND, message)

    class CommunityCommentNotFoundException(
        message: String = "댓글을 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.NOT_FOUND, message)
}
