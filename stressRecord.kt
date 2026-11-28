package com.example.mindspark.stress

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.io.Serial

// One row read from the stress_assessment table.
@Serializable
data class StressRecord(
    @SerialName("assessment_id") val id: String,
    @SerialName("user_id") val userId: String,
    val score: Int,             //stress score from 1 to 10
    val note: String? = "",     //optional note
    @SerialName("date_taken") val dateTaken: String //set by the database
)
@Serializable
data class StressInsert(
    @SerialName("user_id") val userId: String,
    val score: Int,
    val note: String
)