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

    class MemberNotJoinedCommunityException(
        message: String = "커뮤니티에 참여한 뒤 이용할 수 있습니다.",
    ) : CommunityException(HttpStatus.FORBIDDEN, message, errorCode = ErrorCode.E002)

    class CommunityPostCategoryNotFoundException(
        message: String = "선택한 말머리를 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.BAD_REQUEST, message, errorCode = ErrorCode.E005)

    class CommunityPostNotFoundException(
        message: String = "게시글을 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.NOT_FOUND, message)

    class CommunityCommentNotFoundException(
        message: String = "댓글을 찾을 수 없습니다.",
    ) : CommunityException(HttpStatus.NOT_FOUND, message)
}
