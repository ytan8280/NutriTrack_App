package com.fit2081.yanyi33524378.data.nutriCoachTip

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.fit2081.yanyi33524378.data.patients.Patient

@Entity(
    tableName = "nutri_coach_tips",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["userId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["patientId"])]
)
data class NutriCoachTip (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: String,
    val savedTipText: String
)