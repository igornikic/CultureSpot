package com.example.culturespot.ui.map

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings

data class MapUiState(
    val properties: MapProperties = MapProperties(isMyLocationEnabled = false),
    val uiSettings: MapUiSettings = MapUiSettings(myLocationButtonEnabled = true)
)

class MapViewModel : ViewModel() {
    val uiState = mutableStateOf(MapUiState())
}
