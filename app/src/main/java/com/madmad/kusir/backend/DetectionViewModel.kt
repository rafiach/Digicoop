package com.madmad.kusir.backend

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.core.graphics.scale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.nnapi.NnApiDelegate
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder


data class DetectedItem(
    val label: String,
    val confidence: Float
)
data class DetectedSummary(
    val label: String,
    val count: Int
)

class DetectionViewModel : ViewModel() {

    private var interpreter: Interpreter? = null
    private val classNames = listOf(
        "ades", "aqua", "floridina", "milku", "mizone",
        "orange water", "pocari", "teh pucuk",
        "ultrajaya kacang hijau", "ultramilk"
    )

    fun initInterpreter(context: Context) {
        if (interpreter != null) return // biar gak double inisialisasi

        val afd = context.assets.openFd("model.tflite")
        val modelBytes = afd.createInputStream().readBytes()
        val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size)
            .order(ByteOrder.nativeOrder())
            .put(modelBytes)

        val options = Interpreter.Options().apply {
            setNumThreads(4)
            addDelegate(NnApiDelegate())
        }
        interpreter = Interpreter(modelBuffer, options)
    }

    fun closeInterpreter() {
        interpreter?.close()
        interpreter = null
    }

    private var isDetecting = false

    fun detectObjects(bitmap: Bitmap, onResult: (List<DetectedSummary>) -> Unit) {
        if (isDetecting) return
        isDetecting = true

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val detections = processObjectDetection(bitmap)
                val summary = summarizeDetections(detections)
                withContext(Dispatchers.Main) {
                    onResult(summary)
                }
            } catch (e: Exception) {
                Log.e("DetectObjects", "Detection error: ${e.message}", e)
            } finally {
                isDetecting = false
            }
        }
    }


    private fun processObjectDetection(bitmap: Bitmap): List<DetectedItem> {
        val inputSize = 640
        val confThreshold = 0.60f

        val resized = bitmap.scale(inputSize, inputSize)
        val inputBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
            .order(ByteOrder.nativeOrder())
        val pixels = IntArray(inputSize * inputSize)
        resized.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        for (p in pixels) {
            inputBuffer.putFloat(((p shr 16 and 0xFF) / 255f))
            inputBuffer.putFloat(((p shr 8 and 0xFF) / 255f))
            inputBuffer.putFloat(((p and 0xFF) / 255f))
        }

        val outputBuffer = Array(1) { Array(300) { FloatArray(6) } }
        interpreter?.run(inputBuffer, outputBuffer)

        val results = mutableListOf<DetectedItem>()
        for (det in outputBuffer[0]) {
            val conf = det[4]
            val clsId = det[5].toInt()
            if (conf < confThreshold || clsId !in classNames.indices) continue
            results.add(DetectedItem(classNames[clsId], conf))
        }

        return results
    }

    private fun summarizeDetections(detections: List<DetectedItem>): List<DetectedSummary> {
        return detections
            .groupBy { it.label }
            .map { (label, items) ->
                DetectedSummary(
                    label = label,
                    count = items.size
                )
            }
    }
}
