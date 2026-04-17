package com.finwallet.tracker.ui.scan

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.ocr.OcrQuality
import com.finwallet.tracker.data.ocr.OcrDraftStore
import com.finwallet.tracker.data.ocr.ReceiptParser
import com.finwallet.tracker.data.ocr.TextRecognitionService
import com.finwallet.tracker.data.ocr.assessOcrQuality
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.ParsedReceipt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Processing : ScanUiState
    data class NeedsReview(
        val parsed: ParsedReceipt,
        val quality: OcrQuality,
        val qualityMessage: String?,
    ) : ScanUiState

    data class Failed(val message: String) : ScanUiState
}

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val textRecognition: TextRecognitionService,
    private val userPreferences: UserPreferences,
    private val draftStore: OcrDraftStore,
) : ViewModel() {

    private val parser = ReceiptParser()

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun reset() {
        _uiState.value = ScanUiState.Idle
    }

    fun publishDraft(parsed: ParsedReceipt) {
        draftStore.publish(parsed)
    }

    fun processBitmap(bitmap: Bitmap, rotationDegrees: Int) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            try {
                val text = textRecognition.recognizeBitmap(bitmap, rotationDegrees)
                finishWithText(text)
            } catch (e: Exception) {
                Timber.e(e, "OCR bitmap failed")
                _uiState.value = ScanUiState.Failed(
                    e.message ?: "Could not read text from the image. Try better lighting or crop.",
                )
            }
        }
    }

    fun processGalleryUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Processing
            try {
                val text = textRecognition.recognizeUri(uri)
                finishWithText(text)
            } catch (e: Exception) {
                Timber.e(e, "OCR uri failed")
                _uiState.value = ScanUiState.Failed(
                    e.message ?: "Could not read the selected image.",
                )
            }
        }
    }

    private suspend fun finishWithText(text: String) {
        val lines = text.lines().filter { it.isNotBlank() }
        val quality = assessOcrQuality(text, lines.size)
        val prefs = userPreferences.settings.first()
        val parsed = parser.parse(text, prefs.preferUsDateFormat)
        val strict = prefs.strictReceiptParsing
        val qualityMessage = when {
            quality == OcrQuality.LOW_TEXT ->
                "Very little text was detected. The photo may be blurry or too dark."
            quality == OcrQuality.FEW_LINES ->
                "Few text lines were found. Try moving closer or increasing contrast."
            strict && parsed.totalMinor == null ->
                "Strict parsing is on and no clear total was found. You can still enter values manually."
            else -> null
        }
        _uiState.value = ScanUiState.NeedsReview(
            parsed = parsed,
            quality = quality,
            qualityMessage = qualityMessage,
        )
    }
}
