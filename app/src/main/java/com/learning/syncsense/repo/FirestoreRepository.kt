package com.learning.syncsense.repo

import android.graphics.Color.parseColor
import androidx.compose.ui.graphics.Color
import com.google.firebase.firestore.FirebaseFirestore
import com.learning.syncsense.data.BodyWeightTrend
import com.learning.syncsense.data.CycleTrendData
import com.learning.syncsense.data.LifestyleImpact
import com.learning.syncsense.data.StabilityPoint
import com.learning.syncsense.data.StabilitySummaryData
import com.learning.syncsense.data.SymptomData
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    fun getSymptomsData(): Flow<List<SymptomData>> = callbackFlow {
        val listener =
            firestore.collection("syncsense").document("insights").collection("symptomdata")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val data = snapshot?.documents?.mapNotNull { doc ->

                        val label = doc.getString("label") ?: return@mapNotNull null
                        val percentage = doc.getLong("percentage")?.toInt() ?: 0
                        val colorHex = doc.getString("color") ?: "#FFFFFF"

                        SymptomData(
                            label = label,
                            percentage = percentage,
                            color = covertStringColor(colorHex)
                        )

                    } ?: emptyList()

                    trySend(data)
                }

        awaitClose { listener.remove() }

    }


    fun getLifestyleImpactData(month: Int): Flow<List<LifestyleImpact>> = callbackFlow {

        val listener =
            firestore.collection("syncsense").document("insights").collection("lifestyleimpactdata")
                .document(month.toString()).addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val data = snapshot?.get("impacts")?.let { impactsList ->

                        (impactsList as? List<Map<String, Any>>)?.mapNotNull { map ->

                            val category = map["category"] as? String ?: return@mapNotNull null
                            val intensity = (map["intensity"] as? Long)?.toInt() ?: 0

                            LifestyleImpact(
                                category = category, intensity = intensity
                            )
                        }

                    } ?: emptyList()

                    trySend(data)
                }

        awaitClose { listener.remove() }
    }

    fun getBodyMetabolicWeightData(range: String): Flow<List<BodyWeightTrend>> = callbackFlow {

        val listener =
            firestore.collection("syncsense").document("insights").collection("bodymetabolicdata")
                .document(range) // "monthly" or "weekly"
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val data = snapshot?.get("data")?.let { list ->

                        (list as? List<Map<String, Any>>)?.mapNotNull { map ->

                            val label = map["label"] as? String ?: return@mapNotNull null
                            val weight = (map["weight"] as? Double)?.toFloat() ?: 0f

                            BodyWeightTrend(label, weight)
                        }

                    } ?: emptyList()

                    trySend(data)
                }

        awaitClose { listener.remove() }
    }

    fun getStabilitySummaryData(): Flow<StabilitySummaryData> = callbackFlow {

        val listener = firestore.collection("syncsense").document("insights")
            .collection("stabilitysummarydata").document("summary")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val score = (snapshot?.get("score") as? Long)?.toInt() ?: 0

                val trend = snapshot?.get("trend")?.let { list ->
                    (list as? List<Map<String, Any>>)?.mapNotNull { map ->

                        val month = map["month"] as? String ?: return@mapNotNull null
                        val value = (map["value"] as? Double)?.toFloat()
                            ?: (map["value"] as? Long)?.toFloat() ?: 0f

                        StabilityPoint(month, value)
                    }

                } ?: emptyList()

                trySend(
                    StabilitySummaryData(
                        score = score, trend = trend
                    )
                )
            }

        awaitClose { listener.remove() }
    }


    fun getCycleTrendsData(): Flow<List<CycleTrendData>> = callbackFlow {

        val listener =
            firestore.collection("syncsense").document("insights").collection("cycletrendsdata")
                .document("yearly").addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }

                    val data = snapshot?.get("data")?.let { list ->

                        (list as? List<Map<String, Any>>)?.mapNotNull { map ->

                            val month = map["month"] as? String ?: return@mapNotNull null
                            val cycleLength = (map["cycleLength"] as? Long)?.toInt() ?: 0
                            val periodDays = (map["periodDays"] as? Long)?.toInt() ?: 0
                            val fertileDays = (map["fertileDays"] as? Long)?.toInt() ?: 0

                            CycleTrendData(
                                month, cycleLength, periodDays, fertileDays
                            )
                        }

                    } ?: emptyList()

                    trySend(data)
                }

        awaitClose { listener.remove() }
    }

}

fun covertStringColor(color: String): Color {
    return try {
        Color(parseColor(color))
    } catch (e: Exception) {
        Color.Gray
    }
}

