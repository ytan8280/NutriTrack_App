package com.fit2081.yanyi33524378.data.patients

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "patients",
    indices = [Index(value = ["userId"], unique = true)]
)
data class Patient(
    @PrimaryKey val userId: String,
    val phoneNumber: String,
    val name: String? = null,
    val password: String? = null,
    val sex: String,
    val totalScore: Float,
    val discretionaryScore: Float,
    val vegetableScore: Float,
    val fruitScore: Float,
    val fruitServeSize: Float,
    val fruitVariationScore: Float,
    val grainsAndCerealScore: Float,
    val wholeGrainsScore: Float,
    val meatAndAlternativesScore: Float,
    val dairyAndAlternativesScore: Float,
    val sodiumScore: Float,
    val alcoholScore: Float,
    val waterScore: Float,
    val sugarScore: Float,
    val saturatedFatScore: Float,
    val unsaturatedFatScore: Float,
)