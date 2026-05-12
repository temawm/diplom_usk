package com.diplom.food_visor.util

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MetricsLogger(private val context: Context) {

    private val logFile: File by lazy {
        val dir = context.getExternalFilesDir("metrics") ?: context.filesDir
        dir.mkdirs()
        File(dir, "scan_metrics.csv").also { file ->
            if (!file.exists()) {
                file.writeText("timestamp,date,scanDurationMs,ocrConfidence,ingredientCount,unknownCount,recognitionRate,highRiskCount,allergenCount\n")
            }
        }
    }

    fun logScan(
        timestamp: Long,
        scanDurationMs: Long,
        ocrConfidence: Int,
        ingredientCount: Int,
        unknownCount: Int,
        highRiskCount: Int,
        allergenCount: Int
    ) {
        try {
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
            val recognitionRate = if (ingredientCount > 0)
                "%.2f".format((ingredientCount - unknownCount).toFloat() / ingredientCount)
            else "0.00"
            val line = "$timestamp,$date,$scanDurationMs,$ocrConfidence,$ingredientCount,$unknownCount,$recognitionRate,$highRiskCount,$allergenCount\n"
            logFile.appendText(line)
            Log.i(TAG, "Scan metrics: conf=$ocrConfidence% dur=${scanDurationMs}ms recognized=${ingredientCount - unknownCount}/$ingredientCount rate=$recognitionRate")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write metrics", e)
        }
    }

    fun getLogPath(): String = logFile.absolutePath

    companion object {
        private const val TAG = "MetricsLogger"
    }
}
