/*
* Author: Lee Pei Qi
* Counsellor menu: loads high-risk students from Supabase*/
package com.example.mindspark.counsellor

import androidx.compose.runtime.mutableStateListOf
import com.example.mindspark.data.supabase
import com.example.mindspark.stress.StressRecord
import com.example.mindspark.stress.dayLabel
import com.example.mindspark.stress.formatDate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val PROFILE_TABLE = "users"

@Serializable
data class StudentProfile(
    @SerialName("user_id") val userId: String,
    val name: String,
    @SerialName("student_id") val studentCode: String? = null
)

//A student who is currently high risk, with everything the monitor page needs.
data class FlaggedStudent(
    val userId: String,
    val name: String,
    val studentCode: String?,       //null when the users table has no student_id
    val records: List<StressRecord>,    //latest (up to 7) records, oldest first
    val consecutiveHigh: Int    //how many of the newest assessments in a row are >=8
){
    private val latest get() = records.last()

    val displayId: String get() = studentCode ?: userId.take(4)
    val date: String get() = formatDate(latest.dateTaken)
    val riskLabel: String get() = "HIGH RISK (80%+)"
    val summary: String
        get() = "Continuous Stress Score: ${latest.score}/10 across $consecutiveHigh assessments"
    val scores: List<Int> get() = records.map {it.score}
    val dayLabels: List<String> get() = records.map {dayLabel(it.dateTaken)}
    val latestNote: String get() = latest.note ?: "No note recorded."
}

/**
 * Reads every student's stress records from "stress_assessment" and keep the students
 * who are high risk, using the same rule as the student side (StressRepository.isHighRisk):
 * at least 2 records and the latest two scores are both 8 or above.
 */
object CounsellorRiskRepository{
    val flaggedStudents = mutableStateListOf<FlaggedStudent>()

    suspend fun load(){
        //Oldest first, so the last item of each student's list is the newest
        val all = supabase.from("stress_assessment").select{
            order("date_taken",Order.ASCENDING)
        }.decodeList<StressRecord>()

        val highRiskGroups = all.groupBy {it.userId}.filterValues{ recs ->
            recs.size >= 2 && recs.takeLast(2).all{it.score >= 8}
        }

        //Look up names. If this fails (wrong table name, no permission) we still show the students.
        val profiles: Map<String,StudentProfile> = if (highRiskGroups.isEmpty()) emptyMap()
        else try{
            supabase.from(PROFILE_TABLE).select{
                filter{ isIn("user_id",highRiskGroups.keys.toList())}
            }.decodeList<StudentProfile>().associateBy{it.userId}
        }catch(e: Exception){
            emptyMap()
        }

        val result = highRiskGroups.map { (userId, recs) ->
            val profile = profiles[userId]
            FlaggedStudent(
                userId = userId,
                name = profile?.name ?: "Student ${userId.take(4)}",
                studentCode = profile?.studentCode,
                records = recs.takeLast(7),
                consecutiveHigh = recs.reversed().takeWhile {it.score >= 8}.size
            )
        }.sortedByDescending { it.records.last().dateTaken } //newest alert first

        flaggedStudents.clear()
        flaggedStudents.addAll(result)
    }
}