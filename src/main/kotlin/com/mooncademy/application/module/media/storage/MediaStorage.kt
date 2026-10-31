package com.mooncademy.application.module.media.storage

import java.io.InputStream

/**
 * 미디어 파일 저장소. MediaBo 는 이 인터페이스만 보고, 저장소 종류(S3, 로컬 디스크 등)는 구현체가 정한다.
 * DB 에는 URL 이 아니라 storageKey 만 저장해 저장소·버킷·CDN 을 바꿔도 데이터를 고치지 않게 한다.
 * 구현체는 저장소 SDK 예외를 MediaException.MediaStorageFailedException 으로 바꿔 던진다.
 */
interface MediaStorage {
    fun upload(storageKey: String, contentType: String, contentLength: Long, content: InputStream)

    fun createAccessUrl(storageKey: String): String

    fun delete(storageKey: String)
}
