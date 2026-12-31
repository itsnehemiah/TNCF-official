package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PhotoCategory
import com.example.firebase.SharedPhoto
import com.example.firebase.SharedPhotosRepository
import com.example.firebase.compressUriToSharedJpeg
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SharedPhotosFeedState {
    data object Loading : SharedPhotosFeedState
    data class Success(val photos: List<SharedPhoto>) : SharedPhotosFeedState
    data class Error(val message: String) : SharedPhotosFeedState
}

sealed interface PhotoUploadState {
    data object Idle : PhotoUploadState
    data object Processing : PhotoUploadState
    data object Uploading : PhotoUploadState
    data object Success : PhotoUploadState
    data class Error(val message: String) : PhotoUploadState
}

class SharedPhotosViewModel(
    private val repository: SharedPhotosRepository
) : ViewModel() {

    val feedState: StateFlow<SharedPhotosFeedState> = repository.observeSharedPhotos()
        .map<List<SharedPhoto>, SharedPhotosFeedState> { SharedPhotosFeedState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(
                SharedPhotosFeedState.Error(
                    rootError.message ?: "Unable to load community photos right now."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SharedPhotosFeedState.Loading
        )

    private val _uploadState = MutableStateFlow<PhotoUploadState>(PhotoUploadState.Idle)
    val uploadState: StateFlow<PhotoUploadState> = _uploadState.asStateFlow()

    fun uploadPhoto(
        context: Context,
        uri: Uri,
        title: String,
        caption: String,
        category: PhotoCategory,
        uploaderName: String
    ) {
        if (_uploadState.value is PhotoUploadState.Processing || _uploadState.value is PhotoUploadState.Uploading) {
            return
        }
        viewModelScope.launch {
            _uploadState.value = PhotoUploadState.Processing
            val compressed = compressUriToSharedJpeg(context, uri)
            val jpegBytes = compressed.getOrElse { error ->
                _uploadState.value = PhotoUploadState.Error(
                    error.message ?: "Could not prepare that photo."
                )
                return@launch
            }
            _uploadState.value = PhotoUploadState.Uploading
            val result = repository.uploadSharedPhoto(
                title = title,
                caption = caption,
                category = category,
                uploaderName = uploaderName,
                jpegBytes = jpegBytes
            )
            _uploadState.value = result.fold(
                onSuccess = { PhotoUploadState.Success },
                onFailure = { error ->
                    PhotoUploadState.Error(
                        error.message ?: "Could not share photo. Please check your connection and try again."
                    )
                }
            )
        }
    }

    fun deletePhoto(photoId: String, onResult: (Result<Unit>) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deleteSharedPhoto(photoId)
            onResult(result)
        }
    }

    fun resetUploadState() {
        _uploadState.value = PhotoUploadState.Idle
    }
}
