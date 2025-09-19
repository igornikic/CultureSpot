package com.example.culturespot.ui.map

import android.location.Location
import com.example.culturespot.data.model.Spot
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.example.culturespot.data.model.Review

data class MapUiState(
    val properties: MapProperties = MapProperties(isMyLocationEnabled = false),
    val uiSettings: MapUiSettings = MapUiSettings(myLocationButtonEnabled = true),
    val lastLocation: Location? = null,
    val spots: List<Spot> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null,
    val reviews: List<Review> = emptyList(),
)

data class SpotFilter(
    val authorUsername: String? = null,
    val name: String? = null,
    val searchText: String = "",
    val startDate: Long? = null,
    val endDate: Long? = null,
    val lastInteractionStart: Long? = null,
    val lastInteractionEnd: Long? = null,
    val maxDistanceMeters: Double? = null
)

data class UserWithRank(
    val username: String,
    val points: Long,
    val rank: Int
)