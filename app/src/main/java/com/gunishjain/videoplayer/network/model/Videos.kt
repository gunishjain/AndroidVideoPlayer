package com.gunishjain.videoplayer.network.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class Videos(
    val page: Int,
    @SerialName("per_page") val perPage: Int,
    @SerialName("total_results") val totalResults: Int,
    val url: String,
    val videos: List<Video>
)

@Serializable
data class Video(
    val id: Int,
    val width: Int,
    val height: Int,
    val url: String,
    val image: String,
    val duration: Int,
    val user: User,
    @SerialName("video_files") val videoFiles: List<VideoFile>,
    @SerialName("video_pictures") val videoPictures: List<VideoPicture>
)

@Serializable
data class User(
    val id: Int,
    val name: String,
    val url: String
)

@Serializable
data class VideoFile(
    val id: Int,
    val quality: String,
    @SerialName("file_type") val fileType: String,
    val width: Int? = null,
    val height: Int? = null,
    val link: String
)

@Serializable
data class VideoPicture(
    val id: Int,
    val picture: String,
    val nr: Int
)

