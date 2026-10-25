package com.mooncademy.application.config.response.common.message

/**
 * 컨트롤러 성공 응답 message 에 쓰는 공통 문구.
 * 도메인별 문구는 도메인 패키지에 XxxMessage object 로 둔다.
 */
object CommonMessage {
    const val SUCCESS = "요청이 성공적으로 처리되었습니다."
    const val CREATE_SUCCESS = "등록되었습니다."
    const val UPDATE_SUCCESS = "수정되었습니다."
    const val DELETE_SUCCESS = "삭제되었습니다."
    const val INVALID_INPUT_NOT_SAVE = "입력 형식을 살펴주세요. 저장을 할 수 없습니다."
    const val DUPLICATE_COLUMN = "중복 데이터입니다."
}
