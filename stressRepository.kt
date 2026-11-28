package com.example.mindspark.stress

import androidx.compose.runtime.mutableStateListOf
import com.example.mindspark.data.CurrentUser
import com.example.mindspark.data.CurrentUser.id
import com.example.mindspark.data.supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

/**
 * Reads and writes stress records in the Supabase table "stress_assessment".
 * The screens read the shared list [records]; it is refreshed after every change.
 */
object StressRepository{
    //Oldest record first, newest record last
    val records = mutableStateListOf<StressRecord>()
    //Retrieve: load all records of the current user
    suspend fun load(){
        val result = supabase.from("stress_assessment").select{
            filter{ eq("user_id",CurrentUser.id)}
            order("date_taken", Order.ASCENDING)
        }.decodeList<StressRecord>()
        records.clear()
        records.addAll(result)
    }

    //Create: save a new record
    suspend fun add(score: Int,note: String =""){
        supabase.from("stress_assessment").update({
            set("score",score)
            set("note",note)
        }){
            filter{eq("assessment_id",id)}
        }
        load()
    }

    //Delete: remove one record
    suspend fun delete(id: String){
        supabase.from("stress_assessment").delete{
            filter {eq("assessment_id",id)}
        }
        load()
    }

    //High-Risk Red Alert: needs at least 2 records and the latest two scores are both 8 or above
    fun isHighRisk(): Boolean{
        val n = records.size
        return n >= 2 && records[n-1].score >= 8 && records[n-2].score >= 8
    }
}

//Turns "2026-11-27T10:15:00+00:00" into "11-27" for the chart labels
fun shortDate(dateTaken: String): String =
    if(dateTaken.length >= 10) dateTaken.substring(5,10) else dateTaken