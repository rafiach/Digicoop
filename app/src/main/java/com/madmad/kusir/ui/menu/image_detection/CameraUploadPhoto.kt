package com.madmad.kusir.ui.menu.image_detection

import android.content.Context
import com.madmad.kusir.backend.DetectionResult
import com.madmad.kusir.backend.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

suspend fun UploadPhoto(file: File): DetectionResult? {
    val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
    val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

    val response = RetrofitClient.instance.uploadimage(body)
    return if (response.isSuccessful){
        response.body()
//        Log.d("UploadPhoto", "response.isSuccessful = ${response.isSuccessful}")
//        Log.d("UploadPhoto", "response.body = ${response.body()}")
    }else{
        null
//        Log.d("UploadPhoto", "response.errorBody = ${response.errorBody()?.string()}")
    }
}

suspend fun UploadPhotobbox(file: File, context: Context): File? {
    val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
    val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

    val response = RetrofitClient.instance.uploadimagebbox(body)
    return if (response.isSuccessful) {
        response.body()?.bytes()?.let { bytes ->
            val resultFile = File.createTempFile("result_", ".jpg", context.cacheDir)
            resultFile.outputStream().use { it.write(bytes) }
            resultFile
        }
    } else null
}
