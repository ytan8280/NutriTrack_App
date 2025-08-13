package com.fit2081.yanyi33524378.data.foodIntake

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.fit2081.yanyi33524378.data.patients.Patient

@Entity(
    tableName = "food_intake",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["userId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )],
    indices = [Index(value = ["patientId"])]
)
data class FoodIntake (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: String,
    val fruits: Boolean,
    val vegetables: Boolean,
    val grains: Boolean,
    val redMeat: Boolean,
    val seafood: Boolean,
    val poultry: Boolean,
    val fish: Boolean,
    val eggs: Boolean,
    val nuts: Boolean,

    val selectedPersona: String,
    val mealTime: String,
    val sleepTime: String,
    val wakeTime: String

)