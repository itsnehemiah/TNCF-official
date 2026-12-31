package com.example.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.annotation.Keep
import com.example.R
import com.example.data.PhotoCategory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

private const val COLLECTION_SHARED_PHOTOS = "sharedPhotos"
private const val VISIBILITY_PUBLIC = "PUBLIC"
private const val MIME_JPEG = "image/jpeg"
private const val MAX_BASE64_LENGTH = 450_000
private const val SHARED_PHOTOS_LIMIT = 50L

@Keep
@IgnoreExtraProperties
data class SharedPhoto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val uploaderName: String = "TNCF Member",
    val title: String = "",
    val caption: String = "",
    val category: String = PhotoCategory.FELLOWSHIP.name,
    val visibility: String = VISIBILITY_PUBLIC,
    val mimeType: String = MIME_JPEG,
    val imageBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val photoCategory: PhotoCategory
        get() = PhotoCategory.entries
            .firstOrNull { it != PhotoCategory.ALL && it.name == category }
            ?: PhotoCategory.FELLOWSHIP

    fun decodeImageBytes(): ByteArray? {
        if (imageBase64.isBlank()) return null
        return runCatching { Base64.decode(imageBase64, Base64.DEFAULT) }.getOrNull()
    }
}

class SharedPhotosRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before accessing shared photos.")
        }
        return uid
    }

    fun observeSharedPhotos(): Flow<List<SharedPhoto>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_SHARED_PHOTOS)
                .whereEqualTo("visibility", VISIBILITY_PUBLIC)
                .limit(SHARED_PHOTOS_LIMIT)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SharedPhoto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_SHARED_PHOTOS)
                    }
                    throw error
                }
        )
    }

    suspend fun uploadSharedPhoto(
        title: String,
        caption: String,
        category: PhotoCategory,
        uploaderName: String,
        jpegBytes: ByteArray
    ): Result<Unit> {
        var docPath = COLLECTION_SHARED_PHOTOS
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanCaption = caption.trim()
            val cleanUploader = uploaderName.trim().ifBlank { "TNCF Member" }.take(60)
            val validCategory = if (category == PhotoCategory.ALL) PhotoCategory.FELLOWSHIP else category

            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 80) {
                "Please enter a short title (1–80 characters)."
            }
            require(cleanCaption.length <= 240) {
                "Caption must be 240 characters or shorter."
            }
            val encoded = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            require(encoded.length in 100..500_000) {
                "Selected photo is too large. Please try another image."
            }

            val docRef = db.collection(COLLECTION_SHARED_PHOTOS).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "uploaderName" to cleanUploader,
                "title" to cleanTitle,
                "caption" to cleanCaption,
                "category" to validCategory.name,
                "visibility" to VISIBILITY_PUBLIC,
                "mimeType" to MIME_JPEG,
                "imageBase64" to encoded,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSharedPhoto(photoId: String): Result<Unit> {
        var docPath = "$COLLECTION_SHARED_PHOTOS/$photoId"
        return try {
            requireUserId()
            require(photoId.isNotBlank()) { "Photo ID cannot be blank." }
            val docRef = db.collection(COLLECTION_SHARED_PHOTOS).document(photoId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}

suspend fun compressUriToSharedJpeg(
    context: Context,
    uri: Uri
): Result<ByteArray> = withContext(Dispatchers.IO) {
    try {
        val resolver = context.applicationContext.contentResolver

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: return@withContext Result.failure(IllegalArgumentException("Could not open selected photo."))

        val rawW = boundsOptions.outWidth
        val rawH = boundsOptions.outHeight
        if (rawW <= 0 || rawH <= 0) {
            return@withContext Result.failure(IllegalArgumentException("Unsupported image format."))
        }

        val maxTargetDecode = 1280
        var sampleSize = 1
        while (max(rawW / sampleSize, rawH / sampleSize) > maxTargetDecode * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return@withContext Result.failure(IllegalArgumentException("Could not read image."))

        val rotationDegrees = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        val oriented = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated != decoded) decoded.recycle()
            rotated
        } else {
            decoded
        }

        try {
            val maxDimensions = listOf(960, 800, 640, 512)
            val qualities = listOf(78, 66, 54, 42)
            for (maxDim in maxDimensions) {
                val scaled = scaleBitmapDown(oriented, maxDim)
                try {
                    for (quality in qualities) {
                        val out = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                        val bytes = out.toByteArray()
                        val b64Length = ((bytes.size + 2) / 3) * 4
                        if (b64Length in 100..MAX_BASE64_LENGTH) {
                            return@withContext Result.success(bytes)
                        }
                    }
                } finally {
                    if (scaled != oriented) scaled.recycle()
                }
            }
            Result.failure(IllegalStateException("Photo is too large to share. Please choose a smaller image."))
        } finally {
            oriented.recycle()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

private fun scaleBitmapDown(source: Bitmap, maxEdge: Int): Bitmap {
    val longest = max(source.width, source.height)
    if (longest <= maxEdge) return source
    val ratio = maxEdge.toFloat() / longest.toFloat()
    val newW = (source.width * ratio).roundToInt().coerceAtLeast(1)
    val newH = (source.height * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, newW, newH, true)
}
