package com.rocketseat.catsimages.data

import com.google.gson.annotations.SerializedName

data class CatImage(
    val id: String,
    @SerializedName("url") val imageUrl: String
)
