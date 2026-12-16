
package com.weatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.weatherapp.api.WeatherService
import com.weatherapp.model.City
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class CityDialogViewModel(
    private val service: WeatherService
) : ViewModel() {

    private val _query = MutableStateFlow("")

    val query = _query.asStateFlow()

    private val _suggestions =
        MutableStateFlow<List<City>>(emptyList())

    val suggestions = _suggestions.asStateFlow()

    init {
        viewModelScope.launch {
            _query
                .debounce(400.milliseconds)
                .distinctUntilChanged()
                .mapLatest { value ->
                    if (value.length < 3) {
                        emptyList()
                    } else {
                        searchCities(value)
                    }
                }
                .collect { result ->
                    _suggestions.value = result
                }
        }
    }

    private suspend fun searchCities(query: String): List<City> {
        val locations = service.search(query) ?: return emptyList()

        return locations.mapNotNull { location ->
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
        }
    }

    fun changeQuery(value: String) {
        _query.value = value
    }

    fun reset() {
        _query.value = ""
        _suggestions.value = emptyList()
    }
}
