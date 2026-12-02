
package com.weatherapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import com.weatherapp.api.WeatherService
import com.weatherapp.model.City

class CityDialogViewModel(
    private val service: WeatherService
) : ViewModel() {

    var query by mutableStateOf("")
        private set

    var suggestions by mutableStateOf<List<City>>(emptyList())
        private set

    fun onQueryChanged(value: String) {
        query = value

        if (value.length < 3) {
            suggestions = emptyList()
            return
        }

        service.cancelAll()

        service.search(query) { list ->
            suggestions = list?.mapNotNull { location ->
                val name = location.name
                val lat = location.lat
                val lon = location.lon

                if (name != null && lat != null && lon != null) {
                    City(
                        name = name,
                        location = LatLng(lat, lon)
                    )
                } else {
                    null
                }
            } ?: emptyList()
        }
    }

    fun clearQuery() {
        query = ""
        suggestions = emptyList()
    }
}
