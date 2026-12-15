package com.example.dogappv20.data

import com.example.dogappv20.model.Cita
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Lazy
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

private const val COLECCION_CITAS = "citas"
private const val COLECCION_CONTADORES = "contadores"
private const val DOC_CONTADOR_CITAS = "citas"
private const val CAMPO_ULTIMO = "ultimo"

/**
 * CRUD de citas en Cloud Firestore. Igual que AuthRepository: usa Lazy para no inicializar
 * Firebase hasta que se necesite, y deja que las excepciones lleguen al ViewModel.
 *
 * Documento "citas/{id}": turno, nombreMascota, raza, propietario, telefono, sintoma, imagenUrl.
 */
class CitaRepository @Inject constructor(private val firestore: Lazy<FirebaseFirestore>) {

    /** HU 2.0: todas las citas ordenadas por turno. */
    suspend fun getCitas(): List<Cita> =
        firestore.get().collection(COLECCION_CITAS)
            .orderBy("turno")
            .get().await()
            .documents.map { it.toCita() }

    /**
     * HU 3.0: guarda la cita con el siguiente turno. El turno sale de un contador en Firestore
     * y se asigna dentro de una transacción para que dos citas nunca compartan número.
     */
    suspend fun saveCita(cita: Cita): Cita {
        val db = firestore.get()
        val citaRef = db.collection(COLECCION_CITAS).document()
        val contadorRef = db.collection(COLECCION_CONTADORES).document(DOC_CONTADOR_CITAS)
        val turno = db.runTransaction { transaction ->
            val ultimo = transaction.get(contadorRef).getLong(CAMPO_ULTIMO) ?: 0L
            val nuevo = ultimo + 1
            transaction.set(contadorRef, hashMapOf<String, Any>(CAMPO_ULTIMO to nuevo))
            transaction.set(citaRef, cita.toMap(nuevo.toInt()))
            nuevo
        }.await()
        return cita.copy(id = citaRef.id, turno = turno.toInt())
    }

    /** HU 5.0: actualiza los datos de una cita existente (el turno no cambia). */
    suspend fun updateCita(cita: Cita) {
        firestore.get().collection(COLECCION_CITAS)
            .document(cita.id)
            .update(cita.toMap(cita.turno))
            .await()
    }

    /** HU 4.0 criterio 6: lee una sola cita de Firestore (null si ya no existe). */
    suspend fun getCita(id: String): Cita? {
        val doc = firestore.get().collection(COLECCION_CITAS).document(id).get().await()
        return if (doc.exists()) doc.toCita() else null
    }

    /** HU 4.0: elimina la cita. */
    suspend fun deleteCita(id: String) {
        firestore.get().collection(COLECCION_CITAS).document(id).delete().await()
    }

    private fun Cita.toMap(turno: Int): HashMap<String, Any> = hashMapOf(
        "turno" to turno,
        "nombreMascota" to nombreMascota,
        "raza" to raza,
        "propietario" to propietario,
        "telefono" to telefono,
        "sintoma" to sintoma,
        "imagenUrl" to imagenUrl
    )

    private fun DocumentSnapshot.toCita() = Cita(
        id = id,
        turno = getLong("turno")?.toInt() ?: 0,
        nombreMascota = getString("nombreMascota").orEmpty(),
        raza = getString("raza").orEmpty(),
        propietario = getString("propietario").orEmpty(),
        telefono = getString("telefono").orEmpty(),
        sintoma = getString("sintoma").orEmpty(),
        imagenUrl = getString("imagenUrl").orEmpty()
    )
}
