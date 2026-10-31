package com.mooncademy.application.module.media.validator

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import org.springframework.web.multipart.MultipartFile

class ValidMediaFileValidator : ConstraintValidator<ValidMediaFile, MultipartFile?> {

    override fun isValid(file: MultipartFile?, context: ConstraintValidatorContext): Boolean {
        val violationMessage = when {
            file == null -> return true
            file.isEmpty -> "빈 파일은 업로드할 수 없습니다."
            file.size > MAX_MEDIA_SIZE_BYTES -> "파일은 ${MAX_MEDIA_SIZE_BYTES / BYTES_PER_MB}MB 이하만 업로드할 수 있습니다."
            else -> return true
        }

        context.disableDefaultConstraintViolation()
        context.buildConstraintViolationWithTemplate(violationMessage).addConstraintViolation()
        return false
    }

    companion object {
        private const val BYTES_PER_MB = 1024L * 1024L
        const val MAX_MEDIA_SIZE_BYTES = 10 * BYTES_PER_MB
    }
}
