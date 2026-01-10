package com.gunishjain.videoplayer.network.api

import com.gunishjain.videoplayer.network.model.Videos
import retrofit2.Response
import retrofit2.http.GET

interface GetVideosInterface {

    @GET("https://api.pexels.com/videos/popular")
    suspend fun getPopularVideos(): Response<Videos>
}