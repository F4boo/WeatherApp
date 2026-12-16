
package com.weatherapp.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import com.weatherapp.api.WeatherService
import com.weatherapp.api.toWeather
import com.weatherapp.api.toForecast
import com.weatherapp.model.City
import com.weatherapp.model.User
import com.weatherapp.model.Weather
import com.weatherapp.model.Forecast
import com.weatherapp.monitor.ForecastMonitor
import com.weatherapp.repo.Repository
import com.weatherapp.ui.nav.Route

class MainViewModel(
    private val repo: Repository,
    private val service: WeatherService,
    private val monitor: ForecastMonitor
) : ViewModel(), Repository.Listener {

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
        repo.setListener(this)
    }

    fun remove(city: City) {
        repo.remove(city)
    }

    fun update(city: City) {
        repo.update(city)
    }

    fun addCity(name: String) {
        service.getLocation(name) { lat, lng ->
            if (lat != null && lng != null) {
                val city = City(
                    name = name,
                    location = LatLng(lat, lng)
                )
                repo.add(city)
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
                repo.add(city)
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

    override fun onUserLoaded(user: User) {
        _user.value = user
    }

    override fun onUserSignOut() {
        monitor.cancelAll()
    }

    override fun onCityAdded(city: City) {
        _cities[city.name] = city
        monitor.updateCity(city)
    }

    override fun onCityUpdated(city: City) {
        _cities.remove(city.name)
        _cities[city.name] = city
        monitor.updateCity(city)
    }

    override fun onCityRemoved(city: City) {
        _cities.remove(city.name)
        monitor.cancelCity(city)
    }

    private var _page = mutableStateOf<Route>(Route.Home)

    var page: Route
        get() = _page.value
        set(tmp) {
            _page.value = tmp
        }
}

