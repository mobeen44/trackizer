package com.example.trackizer.model

import com.google.gson.annotations.SerializedName

data class NotificationModel(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("body") var body: String? = null,
    @SerializedName("time") var time: Long? = null
)
