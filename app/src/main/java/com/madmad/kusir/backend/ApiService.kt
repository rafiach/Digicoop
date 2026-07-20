package com.madmad.kusir.backend

import android.os.Parcel
import android.os.Parcelable
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.POST
import retrofit2.http.Query

data class DetectionResult(
    val detected: List<Detection>,
    val summary: List<Summary>
)

data class Detection(
    val label: String,
    val confidence: Float,
    val bbox: List<Int>
)

data class Summary(
    val nama: String,
    val jumlah: Int
)

data class Produk(
    val idbarang: Int,
    val namabarang: String,
    val stokbarang: Int,
    val hargajualecer: Int
)

data class AudioResult(
    val summary: List<Summary>
)

data class ProdukDeteksi(
    val idbarang: Int,
    val nama: String,
    val jumlah: Int,
    val harga: Int,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString().toString(),
        parcel.readInt(),
        parcel.readInt(),
    ) {
    }
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(idbarang)
        parcel.writeString(nama)
        parcel.writeInt(jumlah)
        parcel.writeInt(harga)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<ProdukDeteksi> {
        override fun createFromParcel(parcel: Parcel): ProdukDeteksi {
            return ProdukDeteksi(parcel)
        }

        override fun newArray(size: Int): Array<ProdukDeteksi?> {
            return arrayOfNulls(size)
        }
    }
}

data class TransaksiRequest(
    val idbarang: List<Int?>,
    val jumlah: List<Int>,
    val totalharga: Int,
    val waktu: String
)

data class TransaksiResponse(
    val message: String,
    val invoice: String
)


interface ApiService {
    @Multipart
    @POST("api/detect/")
    suspend fun uploadimage(
        @Part image: MultipartBody.Part
    ): retrofit2.Response<DetectionResult>

    @Multipart
    @POST("api/imgbbox/")
    suspend fun uploadimagebbox(
        @Part image: MultipartBody.Part
    ): retrofit2.Response<ResponseBody>

    @Multipart
    @POST("api/audio/")
    suspend fun uploadaudio(
        @Part audio: MultipartBody.Part
    ): retrofit2.Response<AudioResult>

    @GET("api/produk/")
    suspend fun searchProduk(@Query("search") keyword: String): List<Produk>

    @POST("api/transaksi/")
    suspend fun buatTransaksi(@Body data: TransaksiRequest): retrofit2.Response<TransaksiResponse>

}

suspend fun kirimTransaksi(request: TransaksiRequest): TransaksiResponse? {
    return try {
        val response = RetrofitClient.instance.buatTransaksi(request)
        if (response.isSuccessful) {
            val hasil = response.body()
            Log.d("Transaksi", "Berhasil: ${hasil?.invoice}")
            hasil
        } else {
            Log.e("Transaksi", "Gagal: ${response.code()}")
            val errorBody = response.errorBody()?.string()
            Log.e("Transaksi", "Error body: $errorBody")
            null
        }
    } catch (e: Exception) {
        Log.e("Transaksi", "Exception: ${e.message}")
        null
    }
}


class SharedProdukVM : ViewModel() {
    private val _produkList = mutableStateListOf<ProdukDeteksi>()
    val produkList: List<ProdukDeteksi> get() = _produkList

    fun setProdukList(list: List<ProdukDeteksi>) {
        _produkList.clear()
        _produkList.addAll(list)
    }
}

class  SharedDetection : ViewModel(){
    var detectionResult by mutableStateOf<List<Detection>>(emptyList())
        private set

    var summaryResult by mutableStateOf<List<Summary>>(emptyList())
        private set

    fun setResults(detection: List<Detection>, summary: List<Summary>) {
        detectionResult = detection
        summaryResult = summary
    }
}

object AppTimer {
    var startTime: Long = 0L
}




