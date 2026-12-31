package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.CharacterId
import com.example.data.RegionId
import com.example.data.db.GameRepository
import com.example.data.db.LoadedGameSnapshot
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudRoadTripSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activeCharacter: String = "DANTE",
    val regionName: String = "Hollow Creek Desert",
    val cash: Long = 185L,
    val timeOfDayHours: Double = 17.8,
    val odometerKm: Double = 0.0,
    val questStage: Long = 0L,
    val dantePayload: String = "",
    val rogerioPayload: String = "",
    val vehiclePayload: String = "",
    val inventoryPayload: String = "",
    val collectedIds: List<String> = emptyList(),
    val triggeredEncounters: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

class CloudSaveRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observePrimarySave(userId: String): Flow<CloudRoadTripSave?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val docRef = db.collection("users").document(uid)
            .collection("road_trips").document(PRIMARY_TRIP_ID)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CloudRoadTripSave::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getPrimarySaveOnce(userId: String): Result<CloudRoadTripSave?> {
        val path = "users/$userId/road_trips/$PRIMARY_TRIP_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val snap = db.collection("users").document(uid)
                .collection("road_trips").document(PRIMARY_TRIP_ID)
                .get().await()
            val obj = if (snap.exists()) {
                snap.toObject(
                    CloudRoadTripSave::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(obj)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveRoadTrip(userId: String, snapshot: LoadedGameSnapshot): Result<Unit> {
        var docPath = "users/$userId/road_trips/$PRIMARY_TRIP_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(uid)
                .collection("road_trips").document(PRIMARY_TRIP_ID)
            docPath = docRef.path

            val regionTitle = RegionId.fromZ(snapshot.vehicle.z).title.take(80)
            val danteJson = GameRepository.serializeCharacter(snapshot.dante).take(4096)
            val rogerioJson = GameRepository.serializeCharacter(snapshot.rogerio).take(4096)
            val vehicleJson = GameRepository.serializeVehicle(snapshot.vehicle).take(8192)
            val inventoryJson = GameRepository.serializeInventory(snapshot.inventory).take(16384)
            val collected = snapshot.collectedIds.take(100)
            val encounters = snapshot.triggeredEncounters.take(50)
            val cashSafe = snapshot.cash.coerceIn(0, 1_000_000)
            val timeSafe = snapshot.timeOfDayHours.toDouble().coerceIn(0.0, 24.0)
            val odoSafe = snapshot.odometerKm.toDouble().coerceIn(0.0, 100_000.0)
            val stageSafe = snapshot.questStage.coerceIn(0, 20)

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "activeCharacter" to snapshot.activeCharacter.name,
                    "regionName" to regionTitle,
                    "cash" to cashSafe,
                    "timeOfDayHours" to timeSafe,
                    "odometerKm" to odoSafe,
                    "questStage" to stageSafe,
                    "dantePayload" to danteJson,
                    "rogerioPayload" to rogerioJson,
                    "vehiclePayload" to vehicleJson,
                    "inventoryPayload" to inventoryJson,
                    "collectedIds" to collected,
                    "triggeredEncounters" to encounters,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "activeCharacter" to snapshot.activeCharacter.name,
                    "regionName" to regionTitle,
                    "cash" to cashSafe,
                    "timeOfDayHours" to timeSafe,
                    "odometerKm" to odoSafe,
                    "questStage" to stageSafe,
                    "dantePayload" to danteJson,
                    "rogerioPayload" to rogerioJson,
                    "vehiclePayload" to vehicleJson,
                    "inventoryPayload" to inventoryJson,
                    "collectedIds" to collected,
                    "triggeredEncounters" to encounters,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRoadTrip(userId: String): Result<Unit> {
        val docPath = "users/$userId/road_trips/$PRIMARY_TRIP_ID"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid)
                .collection("road_trips").document(PRIMARY_TRIP_ID)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val PRIMARY_TRIP_ID = "primary"

        fun toLoadedSnapshot(cloud: CloudRoadTripSave): LoadedGameSnapshot? {
            return runCatching {
                val activeChar = enumValues<CharacterId>().firstOrNull { it.name == cloud.activeCharacter }
                    ?: CharacterId.DANTE
                LoadedGameSnapshot(
                    activeCharacter = activeChar,
                    dante = GameRepository.deserializeCharacter(cloud.dantePayload, CharacterId.DANTE),
                    rogerio = GameRepository.deserializeCharacter(cloud.rogerioPayload, CharacterId.ROGERIO),
                    vehicle = GameRepository.deserializeVehicle(cloud.vehiclePayload),
                    inventory = GameRepository.deserializeInventory(cloud.inventoryPayload),
                    collectedIds = cloud.collectedIds.toSet(),
                    triggeredEncounters = cloud.triggeredEncounters.toSet(),
                    cash = cloud.cash.toInt(),
                    timeOfDayHours = cloud.timeOfDayHours.toFloat(),
                    odometerKm = cloud.odometerKm.toFloat(),
                    questStage = cloud.questStage.toInt()
                )
            }.getOrNull()
        }
    }
}
