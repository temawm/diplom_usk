package com.diplom.food_visor.ui.screen.camera

import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diplom.food_visor.data.ScanStore
import com.diplom.food_visor.domain.model.ScanResult
import com.diplom.food_visor.domain.usecase.AssessRiskUseCase
import com.diplom.food_visor.domain.usecase.ParseCompositionUseCase
import com.diplom.food_visor.domain.usecase.SaveScanHistoryUseCase
import com.diplom.food_visor.ocr.TesseractHelper
import com.diplom.food_visor.util.MetricsLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class CameraViewModel(
    private val parseCompositionUseCase: ParseCompositionUseCase,
    private val assessRiskUseCase: AssessRiskUseCase,
    private val scanStore: ScanStore,
    private val tesseractHelper: TesseractHelper,
    private val saveHistoryUseCase: SaveScanHistoryUseCase,
    private val metricsLogger: MetricsLogger
) : ViewModel() {

    private val _state = MutableStateFlow<CameraUiState>(CameraUiState.Idle)
    val state: StateFlow<CameraUiState> = _state

    val captureExecutor = Executors.newSingleThreadExecutor()

    private var imageCapture: ImageCapture? = null

    fun setImageCapture(capture: ImageCapture) {
        imageCapture = capture
        Log.d(TAG, "ImageCapture set: $capture")
    }

    fun scan(screenWidth: Int = 0, screenHeight: Int = 0) {
        if (_state.value is CameraUiState.Processing) return

        if (!tesseractHelper.ready) {
            Log.w(TAG, "Tesseract not ready yet")
            _state.value = CameraUiState.OcrNotReady
            return
        }

        val capture = imageCapture
        if (capture == null) {
            Log.w(TAG, "imageCapture is null")
            _state.value = CameraUiState.NoCompositionFound
            return
        }

        _state.value = CameraUiState.Processing

        capture.takePicture(captureExecutor, object : ImageCapture.OnImageCapturedCallback() {

            @androidx.camera.core.ExperimentalGetImage
            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                val bitmap = imageProxy.toBitmap()
                val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                imageProxy.close()
                Log.d(TAG, "Captured bitmap: ${bitmap.width}x${bitmap.height}, rotation=$rotationDegrees")

                viewModelScope.launch(Dispatchers.IO) {
                    val startMs = System.currentTimeMillis()
                    val (text, confidence) = tesseractHelper.recognizeRotated(
                        bitmap, rotationDegrees, screenWidth, screenHeight
                    )
                    val ocrDurationMs = System.currentTimeMillis() - startMs
                    Log.d(TAG, "OCR text (${text.length} chars, conf=$confidence, ${ocrDurationMs}ms):\n${text.take(500)}")
                    if (text.isBlank()) {
                        Log.w(TAG, "OCR returned empty text")
                        _state.value = CameraUiState.NoCompositionFound
                        return@launch
                    }
                    processText(text, confidence, ocrDurationMs)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "Capture error: ${exception.message}", exception)
                _state.value = CameraUiState.NoCompositionFound
            }
        })
    }

    private suspend fun processText(text: String, ocrConfidence: Int, ocrDurationMs: Long) {
        val parseStart = System.currentTimeMillis()
        val ingredients = parseCompositionUseCase(text)
        Log.d(TAG, "Parsed ${ingredients.size} ingredients")
        if (ingredients.isEmpty()) {
            Log.w(TAG, "No ingredients parsed from text:\n${text.take(300)}")
            _state.value = CameraUiState.NoCompositionFound
            return
        }
        val assessed = assessRiskUseCase(ingredients)
        val totalDurationMs = ocrDurationMs + (System.currentTimeMillis() - parseStart)
        val result = ScanResult(
            rawText = text,
            compositionSection = "",
            ingredients = assessed,
            ocrConfidence = ocrConfidence,
            scanDurationMs = totalDurationMs
        )
        scanStore.set(result)
        saveHistoryUseCase(result)
        metricsLogger.logScan(
            timestamp = System.currentTimeMillis(),
            scanDurationMs = totalDurationMs,
            ocrConfidence = ocrConfidence,
            ingredientCount = assessed.size,
            unknownCount = assessed.count { it.id == 0L },
            highRiskCount = assessed.count { it.riskLevel == com.diplom.food_visor.domain.model.RiskLevel.HIGH },
            allergenCount = assessed.count { it.isAllergen || it.isBaseAllergen }
        )
        _state.value = CameraUiState.Done
    }

    fun reset() {
        _state.value = CameraUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        captureExecutor.shutdown()
    }

    companion object {
        private const val TAG = "CameraViewModel"
    }
}

sealed class CameraUiState {
    object Idle : CameraUiState()
    object Processing : CameraUiState()
    object NoCompositionFound : CameraUiState()
    object OcrNotReady : CameraUiState()
    object Done : CameraUiState()
}
