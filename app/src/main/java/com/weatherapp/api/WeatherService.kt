
package com.weatherapp.api

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherService(private val context: Context) {

    private var weatherAPI: WeatherServiceAPI

    private val imageLoader = ImageLoader.Builder(context)
        .allowHardware(false)
        .build()

    init {
        val retrofitAPI = Retrofit.Builder()
            .baseUrl(WeatherServiceAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        weatherAPI = retrofitAPI.create(WeatherServiceAPI::class.java)
    }

    suspend fun getName(lat: Double, lng: Double): String? =
        withContext(Dispatchers.IO) {
            search("$lat,$lng")?.get(0)?.name
        }

    suspend fun getLocation(name: String): com.google.android.gms.maps.model.LatLng? =
        withContext(Dispatchers.IO) {
            val location = search(name)?.get(0)

            if (location != null) {
                com.google.android.gms.maps.model.LatLng(
                    location.lat!!,
                    location.lon!!
                )
            } else {
                null
            }
        }

    suspend fun search(query: String): List<APILocation>? =
        withContext(Dispatchers.IO) {
            val call: Call<List<APILocation>?> = weatherAPI.search(query)
            call.execute().body()
        }

    suspend fun getWeather(name: String): APICurrentWeather? =
        withContext(Dispatchers.IO) {
            val call: Call<APICurrentWeather?> = weatherAPI.weather(name)
            call.execute().body()
        }

    suspend fun getForecast(name: String): APIWeatherForecast? =
        withContext(Dispatchers.IO) {
            val call: Call<APIWeatherForecast?> = weatherAPI.forecast(name)
            call.execute().body()
        }

    suspend fun getBitmap(imgUrl: String): Bitmap? =
        withContext(Dispatchers.IO) {
            val request = ImageRequest.Builder(context)
                .data(imgUrl)
                .allowHardware(false)
                .build()

            val response = imageLoader.execute(request)
            response.drawable?.toBitmap()
        }
}

