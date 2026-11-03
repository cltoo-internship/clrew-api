package com.mooncademy.application.config.storage

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

@Configuration
@EnableConfigurationProperties(MediaS3Properties::class)
class S3Config(
    mediaS3Properties: MediaS3Properties,
) {
    private val region = Region.of(mediaS3Properties.region)
    private val endpoint = mediaS3Properties.endpoint?.let(URI::create)

    private val s3Configuration = S3Configuration.builder().pathStyleAccessEnabled(endpoint != null).build()

    private val credentialsProvider: AwsCredentialsProvider = with(mediaS3Properties) {
        if (accessKey != null && secretKey != null) {
            StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
        } else {
            DefaultCredentialsProvider.builder().build()
        }
    }

    @Bean
    fun s3Client(): S3Client =
        S3Client.builder()
            .httpClient(UrlConnectionHttpClient.create())
            .region(region)
            .credentialsProvider(credentialsProvider)
            .serviceConfiguration(s3Configuration)
            .apply { if (endpoint != null) endpointOverride(endpoint) }
            .build()

    @Bean
    fun s3Presigner(): S3Presigner =
        S3Presigner.builder()
            .region(region)
            .credentialsProvider(credentialsProvider)
            .serviceConfiguration(s3Configuration)
            .apply { if (endpoint != null) endpointOverride(endpoint) }
            .build()
}
