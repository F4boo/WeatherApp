
package com.weatherapp.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import com.weatherapp.api.WeatherService
import com.weatherapp.api.toWeather
import com.weatherapp.api.toForecast
import com.weatherapp.db.fb.FBDatabase
import com.weatherapp.db.fb.FBCity
import com.weatherapp.db.fb.FBUser
import com.weatherapp.db.fb.toFBCity
import com.weatherapp.model.City
import com.weatherapp.model.User
import com.weatherapp.model.Weather
import com.weatherapp.model.Forecast
import com.weatherapp.monitor.ForecastMonitor
import com.weatherapp.ui.nav.Route

class MainViewModel(
    private val db: FBDatabase,
    private val service: WeatherService,
    private val monitor: ForecastMonitor
) : ViewModel(), FBDatabase.Listener {

    private val _cities = mutableStateMapOf<String, City>()

    val cities: List<City>
        get() = _cities.values.toList().sortedBy { it.name }

    private val _weather = mutableStateMapOf<String, Weather>()

    private val _forecast = mutableStateMapOf<String, List<Forecast>>()

    private val _user = mutableStateOf<User?>(null)

    val user: User?
        get() = _user.value

    // Cidade selecionada
    private val _city = mutableStateOf<String?>(null)

    var city: String?
        get() = _city.value
        set(value) {
            _city.value = value
        }

    init {
        db.setListener(this)
    }

    fun remove(city: City) {
        db.remove(city.toFBCity())
    }

    fun update(city: City) {
        db.update(city.toFBCity())
    }

    fun addCity(name: String) {
        service.getLocation(name) { lat, lng ->
            if (lat != null && lng != null) {
                val city = City(
                    name = name,
                    location = LatLng(lat, lng)
                )
                db.add(city.toFBCity())
            }
        }
    }

    fun addCity(location: LatLng) {
        service.getName(location.latitude, location.longitude) { name ->
            if (name != null) {
                val city = City(
                    name = name,
                    location = location
                )
                db.add(city.toFBCity())
            }
        }
    }

    fun weather(name: String): Weather {
        return _weather.getOrPut(name) {
            loadWeather(name)
            Weather.LOADING
        }
    }

    private fun loadWeather(name: String) {
        service.getWeather(name) { apiWeather ->
            apiWeather?.let {
                _weather[name] = it.toWeather()
                loadBitmap(name)
            }
        }
    }

    private fun loadBitmap(name: String) {
        val weather = _weather[name] ?: return

        service.getBitmap(weather.imgUrl) { bitmap ->
            if (bitmap != null) {
                _weather[name] = weather.copy(bitmap = bitmap)
            }
        }
    }

    fun forecast(name: String): List<Forecast> {
        return _forecast.getOrPut(name) {
            loadForecast(name)
            emptyList()
        }
    }

    private fun loadForecast(name: String) {
        service.getForecast(name) { apiForecast ->
            apiForecast?.toForecast()?.let {
                _forecast[name] = it
            }
        }
    }

    override fun onUserLoaded(user: FBUser) {
        _user.value = user.toUser()
    }

    override fun onUserSignOut() {
        monitor.cancelAll()
    }

    override fun onCityAdded(city: FBCity) {
        val convertedCity = city.toCity()
        _cities[convertedCity.name] = convertedCity
        monitor.updateCity(convertedCity)
    }

    override fun onCityUpdated(city: FBCity) {
        val convertedCity = city.toCity()
        _cities.remove(convertedCity.name)
        _cities[convertedCity.name] = convertedCity
        monitor.updateCity(convertedCity)
    }

    override fun onCityRemoved(city: FBCity) {
        _cities.remove(city.name)
        monitor.cancelCity(city.toCity())
    }

    private var _page = mutableStateOf<Route>(Route.Home)

    var page: Route
        get() = _page.value
        set(tmp) {
            _page.value = tmp
        }
}

