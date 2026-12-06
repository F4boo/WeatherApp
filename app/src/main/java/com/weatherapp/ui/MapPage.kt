
package com.weatherapp.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.weatherapp.R
import com.weatherapp.viewmodel.MainViewModel

@Composable
fun MapPage(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel
) {
    val context = LocalContext.current

    val hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val camPosState = rememberCameraPositionState()


    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = camPosState,

        properties = MapProperties(
            isMyLocationEnabled = hasLocationPermission
        ),

        uiSettings = MapUiSettings(
            myLocationButtonEnabled = true
        ),

        onMapClick = { coordenadas ->
            viewModel.addCity(coordenadas)
        }
    ) {
        // Marcadores das cidades adicionadas pelo usuário
        viewModel.cities.forEach { city ->
            val location = city.location

            if (location != null) {
                val markerState = remember(city.name) {
                    MarkerState(position = location)
                }

                val weather = viewModel.weather(city.name)

                val image = weather.bitmap
                    ?: ContextCompat.getDrawable(
                        context,
                        R.drawable.loading
                    )!!.toBitmap()

                val icon = BitmapDescriptorFactory.fromBitmap(
                    image.scale(120, 120)
                )

                Marker(
                    state = markerState,
                    title = city.name,
                    snippet = if (weather.bitmap == null) {
                        "Carregando clima..."
                    } else {
                        weather.desc
                    },
                    icon = icon
                )
            }
        }
    }
}

