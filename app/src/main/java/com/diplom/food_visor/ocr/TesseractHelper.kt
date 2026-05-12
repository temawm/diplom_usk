package com.diplom.food_visor.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.util.Log
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File

class TesseractHelper(private val context: Context) {

    private val api = TessBaseAPI()
    @Volatile var ready = false
        private set

    fun initAsync() {
        try {
            copyTrainedDataIfNeeded()
            // OEM_LSTM_ONLY: uses Tesseract 4 neural network — best accuracy for Russian
            ready = api.init(context.filesDir.absolutePath, LANG, TessBaseAPI.OEM_LSTM_ONLY)
            if (ready) {
                Log.i(TAG, "Tesseract initialized (LSTM)")
            } else {
                Log.e(TAG, "Tesseract init returned false")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Tesseract init failed", e)
        }
    }

    fun recognize(bitmap: Bitmap): Pair<String, Int> {
        if (!ready) {
            Log.w(TAG, "recognize() called before init")
            return Pair("", 0)
        }
        return synchronized(api) {
            // First pass: PSM_SINGLE_BLOCK — optimal for clean rectangular label sections
            api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_SINGLE_BLOCK)
            api.setImage(bitmap)
            val text1 = api.getUTF8Text() ?: ""
            val conf1 = api.meanConfidence()
            api.clear()
            Log.d(TAG, "PSM_SINGLE_BLOCK conf=$conf1 len=${text1.length}")

            if (conf1 >= CONFIDENCE_THRESHOLD) {
                Pair(text1, conf1)
            } else {
                // Low confidence — retry with PSM_SPARSE_TEXT (tolerates irregular layouts)
                api.setPageSegMode(TessBaseAPI.PageSegMode.PSM_SPARSE_TEXT)
                api.setImage(bitmap)
                val text2 = api.getUTF8Text() ?: ""
                val conf2 = api.meanConfidence()
                api.clear()
                Log.d(TAG, "PSM_SPARSE_TEXT conf=$conf2 len=${text2.length}")

                // Pick whichever result has more commas — proxy for ingredient list quality
                val commas1 = text1.count { it == ',' }
                val commas2 = text2.count { it == ',' }
                val chosen = if (commas2 > commas1) "SPARSE" else "SINGLE_BLOCK"
                Log.d(TAG, "Chose $chosen (commas: $commas1 vs $commas2)")
                if (commas2 > commas1) Pair(text2, conf2) else Pair(text1, conf1)
            }
        }
    }

    fun recognizeRotated(
        bitmap: Bitmap,
        rotationDegrees: Int,
        screenWidth: Int,
        screenHeight: Int,
        overlayWidthFraction: Float = 0.88f,
        overlayHeightFraction: Float = 0.26f
    ): Pair<String, Int> {
        val rotated = bitmap.rotated(rotationDegrees)
        Log.d(TAG, "Rotated: ${rotated.width}x${rotated.height}, screen: ${screenWidth}x${screenHeight}")

        // FILL_CENTER: scale that makes image cover the full screen
        val fillScale = maxOf(
            screenWidth.toFloat() / rotated.width,
            screenHeight.toFloat() / rotated.height
        )

        val camW = (overlayWidthFraction * screenWidth / fillScale / rotated.width).coerceIn(0.1f, 1f)
        val camH = (overlayHeightFraction * screenHeight / fillScale / rotated.height).coerceIn(0.1f, 1f)
        Log.d(TAG, "Crop: w=${camW.fmt()} h=${camH.fmt()}")

        val cropped = rotated.cropCenter(camW, camH)
        Log.d(TAG, "Cropped: ${cropped.width}x${cropped.height}")

        val processed = cropped.preprocess()
        return recognize(processed)
    }

    fun close() { api.recycle() }

    private fun copyTrainedDataIfNeeded() {
        val tessDir = File(context.filesDir, "tessdata")
        tessDir.mkdirs()
        val dest = File(tessDir, "$LANG.traineddata")
        if (!dest.exists()) {
            Log.i(TAG, "Copying $LANG.traineddata from assets…")
            context.assets.open("tessdata/$LANG.traineddata")
                .use { it.copyTo(dest.outputStream()) }
            Log.i(TAG, "Copy done: ${dest.length()} bytes")
        }
    }

    companion object {
        private const val TAG = "TesseractHelper"
        private const val LANG = "rus"
        private const val CONFIDENCE_THRESHOLD = 55
        private fun Float.fmt() = "%.2f".format(this)
    }
}

// ── Bitmap helpers ────────────────────────────────────────────────────────────

private fun Bitmap.rotated(degrees: Int): Bitmap {
    if (degrees == 0) return this
    val m = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(this, 0, 0, width, height, m, true)
}

private fun Bitmap.cropCenter(wFraction: Float, hFraction: Float): Bitmap {
    val cw = (width * wFraction).toInt().coerceAtMost(width)
    val ch = (height * hFraction).toInt().coerceAtMost(height)
    return Bitmap.createBitmap(this, (width - cw) / 2, (height - ch) / 2, cw, ch)
}

/**
 * 1. Scale so width ≥ MIN_WIDTH (cap at MAX_WIDTH).
 * 2. Auto-invert dark backgrounds (white text on dark label).
 * 3. Grayscale + contrast boost in one ColorMatrix pass.
 */
private fun Bitmap.preprocess(): Bitmap {
    val scale = (MIN_WIDTH.toFloat() / width).coerceIn(1f, 3f)
        .let { if (width > MAX_WIDTH) MAX_WIDTH.toFloat() / width else it }
    val w = (width * scale).toInt()
    val h = (height * scale).toInt()
    val scaled = Bitmap.createScaledBitmap(this, w, h, true)

    // Check average luminance to decide whether to invert
    val pixels = IntArray(w * h)
    scaled.getPixels(pixels, 0, w, 0, 0, w, h)
    val avgLum = pixels.map { c ->
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        0.299 * r + 0.587 * g + 0.114 * b
    }.average()

    val cm = ColorMatrix().apply {
        if (avgLum < DARK_BACKGROUND_THRESHOLD) {
            // Invert then grayscale + contrast
            set(floatArrayOf(
                -1.8f, 0f,    0f,    0f, 255f + 70f,
                 0f,   -1.8f, 0f,    0f, 255f + 70f,
                 0f,    0f,   -1.8f, 0f, 255f + 70f,
                 0f,    0f,    0f,   1f, 0f
            ))
        } else {
            setSaturation(0f)
            postConcat(contrastMatrix)
        }
    }

    val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    Canvas(result).drawBitmap(scaled, 0f, 0f, Paint().apply {
        colorFilter = ColorMatrixColorFilter(cm)
    })
    return result
}

private val contrastMatrix = ColorMatrix(floatArrayOf(
    1.8f, 0f,   0f,   0f, -70f,
    0f,   1.8f, 0f,   0f, -70f,
    0f,   0f,   1.8f, 0f, -70f,
    0f,   0f,   0f,   1f,   0f
))

private const val MIN_WIDTH = 1200
private const val MAX_WIDTH = 2000
private const val DARK_BACKGROUND_THRESHOLD = 110.0
