package com.mooncademy.application.module.media.storage

import com.mooncademy.application.config.storage.MediaS3Properties
import com.mooncademy.application.module.media.exception.MediaException
import org.springframework.stereotype.Component
import software.amazon.awssdk.core.exception.SdkException
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.io.InputStream

@Component
class S3MediaStorage(
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner,
    private val mediaS3Properties: MediaS3Properties,
) : MediaStorage {

    override fun upload(storageKey: String, contentType: String, contentLength: Long, content: InputStream) {
        val request = PutObjectRequest.builder()
            .bucket(mediaS3Properties.bucket)
            .key(storageKey)
            .contentType(contentType)
            .contentLength(contentLength)
            .build()

        try {
            s3Client.putObject(request, RequestBody.fromInputStream(content, contentLength))
        } catch (e: SdkException) {
            throw MediaException.MediaStorageFailedException(cause = e)
        }
    }

    override fun createAccessUrl(storageKey: String): String {
        val getObjectRequest = GetObjectRequest.builder().bucket(mediaS3Properties.bucket).key(storageKey).build()
        val presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(mediaS3Properties.accessUrlExpiration)
            .getObjectRequest(getObjectRequest)
            .build()

        val url = try {
            s3Presigner.presignGetObject(presignRequest).url()
        } catch (e: SdkException) {
            throw MediaException.MediaStorageFailedException(cause = e)
        }

        return mediaS3Properties.publicEndpoint
            ?.let { "$it${url.file}" }
            ?: url.toString()
    }

    override fun delete(storageKey: String) {
        val request = DeleteObjectRequest.builder().bucket(mediaS3Properties.bucket).key(storageKey).build()

        try {
            s3Client.deleteObject(request)
        } catch (e: SdkException) {
            throw MediaException.MediaStorageFailedException(cause = e)
        }
    }
}
