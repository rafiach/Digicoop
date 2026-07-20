package com.madmad.kusir.ui.menu.audio_recognition

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.compose.runtime.MutableState
import com.madmad.kusir.backend.AudioResult
import com.madmad.kusir.backend.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

// Recording function
@SuppressLint("MissingPermission")
suspend fun recordAudio(dirPath: String, isRecording: MutableState<Boolean>): File? = withContext(
    Dispatchers.IO) {
    val sampleRate = 16000
    val channelConfig = AudioFormat.CHANNEL_IN_MONO
    val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    val recorder = AudioRecord( // fungsi utama recording
        MediaRecorder.AudioSource.MIC,
        sampleRate,
        channelConfig,
        audioFormat,
        bufferSize
    )

    val pcmFile = File(dirPath, "temp_audio.pcm")
    val wavFile = File(dirPath, "audio.wav")

    try {
        val outputStream = FileOutputStream(pcmFile)
        val data = ByteArray(bufferSize)
        recorder.startRecording() //start record

        while (isRecording.value) {
            val read = recorder.read(data, 0, bufferSize)
            if (read > 0) {
                outputStream.write(data, 0, read) //simpan record
            }
        }

        recorder.stop()
        recorder.release()
        outputStream.close()

        // Convert PCM to WAV
        convertPcmToWav(pcmFile, wavFile, sampleRate, 1, 16)
        pcmFile.delete() // optional

        return@withContext wavFile
    } catch (e: IOException) {
        e.printStackTrace()
        return@withContext null
    }
}

// Function to convert PCM to WAV
fun convertPcmToWav(pcmFile: File, wavFile: File, sampleRate: Int, channels: Int, bitsPerSample: Int) {
    val byteRate = sampleRate * channels * bitsPerSample / 8
    val pcmData = pcmFile.readBytes()
    val output = FileOutputStream(wavFile)

    // WAV header
    val header = ByteArray(44)
    val totalDataLen = pcmData.size + 36

    header[0] = 'R'.code.toByte()
    header[1] = 'I'.code.toByte()
    header[2] = 'F'.code.toByte()
    header[3] = 'F'.code.toByte()
    writeInt(header, 4, totalDataLen)
    header[8] = 'W'.code.toByte()
    header[9] = 'A'.code.toByte()
    header[10] = 'V'.code.toByte()
    header[11] = 'E'.code.toByte()
    header[12] = 'f'.code.toByte()
    header[13] = 'm'.code.toByte()
    header[14] = 't'.code.toByte()
    header[15] = ' '.code.toByte()
    writeInt(header, 16, 16)
    writeShort(header, 20, 1)
    writeShort(header, 22, channels.toShort())
    writeInt(header, 24, sampleRate)
    writeInt(header, 28, byteRate)
    writeShort(header, 32, (channels * bitsPerSample / 8).toShort())
    writeShort(header, 34, bitsPerSample.toShort())
    header[36] = 'd'.code.toByte()
    header[37] = 'a'.code.toByte()
    header[38] = 't'.code.toByte()
    header[39] = 'a'.code.toByte()
    writeInt(header, 40, pcmData.size)

    output.write(header)
    output.write(pcmData)
    output.close()
}

fun writeInt(header: ByteArray, offset: Int, value: Int) {
    header[offset] = (value and 0xff).toByte()
    header[offset + 1] = ((value shr 8) and 0xff).toByte()
    header[offset + 2] = ((value shr 16) and 0xff).toByte()
    header[offset + 3] = ((value shr 24) and 0xff).toByte()
}

fun writeShort(header: ByteArray, offset: Int, value: Short) {
    header[offset] = (value.toInt() and 0xff).toByte()
    header[offset + 1] = ((value.toInt() shr 8) and 0xff).toByte()
}

suspend fun UploadAudio(file: File): AudioResult? {
    val requestFile = file.asRequestBody("audio/wav".toMediaTypeOrNull())
    val body = MultipartBody.Part.createFormData("audio", file.name, requestFile)

    val response = RetrofitClient.instance.uploadaudio(body)
    if (response.isSuccessful) {
        val hasil = response.body()
        Log.d("Audio Upload", "Success: ${hasil?.summary}")
    } else {
        Log.e("Audio Upload", "Gagal upload: ${response.code()}")
        val errorBody = response.errorBody()?.string()
        Log.e("Audio Upload", "Error body: $errorBody")
    }
    return response.body()
}