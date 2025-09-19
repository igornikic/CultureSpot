package com.example.culturespot.ui.map

import android.app.Application
import android.location.Location
import android.net.Uri
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.culturespot.data.model.Review
import com.example.culturespot.data.model.Spot
import com.example.culturespot.data.repository.*
import com.example.culturespot.data.service.NotificationService
import com.google.android.gms.location.*
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState

    private val spotRepo: SpotRepository = SpotRepositoryImpl()
    private val reviewRepo: ReviewRepository = ReviewRepositoryImpl()
    private val userRepo: UserRepository = UserRepositoryImpl()
    private val notificationService = NotificationService(application)

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)
    private var locationCallback: LocationCallback? = null

    private val _leaderboard = MutableStateFlow<List<UserWithRank>>(emptyList())
    val leaderboard: StateFlow<List<UserWithRank>> = _leaderboard

    private val _filter = MutableStateFlow(SpotFilter())
    val filter: StateFlow<SpotFilter> = _filter

    private val lastNotifiedMap = mutableMapOf<String, Long>()
    private val cooldownMillis = 5 * 60 * 1000L

    init {
        viewModelScope.launch {
            spotRepo.observeSpots().collectLatest { spots ->
                _uiState.value = _uiState.value.copy(spots = spots)
            }
        }
    }

    fun enableMyLocationLayer(enabled: Boolean) {
        val old = _uiState.value
        _uiState.value = old.copy(properties = old.properties.copy(isMyLocationEnabled = enabled))
    }

    fun startLocationUpdates() {
        if (locationCallback != null) return
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                _uiState.value = _uiState.value.copy(lastLocation = loc)
                viewModelScope.launch { checkNearby(loc) }
            }
        }
        try {
            fusedClient.requestLocationUpdates(
                LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
                    .setMinUpdateIntervalMillis(2000L)
                    .setMaxUpdateDelayMillis(10000L)
                    .build(),
                locationCallback as LocationCallback,
                Looper.getMainLooper()
            )
        } catch (_: SecurityException) {}
    }

    fun stopLocationUpdates() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        locationCallback = null
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }

    fun addSpot(name: String, description: String, type: String, imageUri: Uri?) {
        viewModelScope.launch {
            val loc = _uiState.value.lastLocation ?: run {
                _uiState.value = _uiState.value.copy(message = "Trenutna lokacija nije dostupna.")
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, message = null)
            try {
                val photoUrl = imageUri?.let { spotRepo.uploadImage(it, "CultureSpots") }
                val user = FirebaseAuth.getInstance().currentUser
                val spot = Spot(
                    id = FirebaseFirestore.getInstance().collection("spots").document().id,
                    name = name,
                    description = description,
                    type = type,
                    photoUrl = photoUrl,
                    location = com.google.firebase.firestore.GeoPoint(loc.latitude, loc.longitude),
                    authorId = user?.uid,
                    authorName = user?.displayName ?: user?.email ?: "Nepoznato",
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                val result = spotRepo.addSpot(spot)
                result.fold(
                    onSuccess = {
                        user?.uid?.let { id -> viewModelScope.launch { userRepo.rewardPoints(id, 10) } }
                        _uiState.value = _uiState.value.copy(isLoading = false, message = "Lokacija dodata.")
                    },
                    onFailure = { ex -> _uiState.value = _uiState.value.copy(isLoading = false, message = "Error: ${ex.message}") }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, message = "Error: ${e.message}")
            }
        }
    }

    fun addReview(spotId: String, rating: Int, comment: String, imageUri: Uri?) {
        val user = FirebaseAuth.getInstance().currentUser ?: run {
            _uiState.value = _uiState.value.copy(message = "Neregistrovan korisnik")
            return
        }
        viewModelScope.launch {
            try {
                val photoUrl = imageUri?.let { reviewRepo.uploadImage(it, "CultureSpots") }
                val review = Review(
                    id = "",
                    spotId = spotId,
                    userId = user.uid,
                    username = user.displayName ?: user.email ?: "Nepoznato",
                    rating = rating,
                    comment = comment,
                    createdAt = Timestamp.now(),
                    photoUrl = photoUrl
                )
                val result = reviewRepo.addReview(review)
                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(message = "Recenzija poslata")
                        userRepo.rewardPoints(user.uid, if (photoUrl != null) 10 else 5, visitedSpotId = "review_$spotId")
                        spotRepo.updateSpotUpdatedAt(spotId)
                        loadReviews(spotId)
                    },
                    onFailure = { ex -> _uiState.value = _uiState.value.copy(message = "Error: ${ex.message}") }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = "Error: ${e.message}")
            }
        }
    }



    fun loadReviews(spotId: String) {
        viewModelScope.launch {
            reviewRepo.observeReviews(spotId).collect { reviews ->
                _uiState.value = _uiState.value.copy(reviews = reviews)
            }
        }
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            val result = userRepo.getLeaderboard()
            result.onSuccess { _leaderboard.value = it }
        }
    }

    fun updateFilter(update: SpotFilter.() -> SpotFilter) {
        _filter.value = _filter.value.update()
    }

    val filteredSpots: StateFlow<List<Spot>> = combine(_uiState, _filter) { uiState, filter ->
        uiState.spots.filter { spot ->
            val authorOk = filter.authorUsername?.let { it.equals(spot.authorName, true) } ?: true
            val nameOk = filter.name?.let { spot.name.contains(it, true) } ?: true
            val searchOk = filter.searchText.lowercase().let { txt ->
                spot.name.lowercase().contains(txt) ||
                        spot.description.lowercase().contains(txt) ||
                        spot.type.lowercase().contains(txt)
            }
            val createdAtMillis = spot.createdAt?.toDate()?.time ?: 0L
            val createdOk = (filter.startDate?.let { createdAtMillis >= it } ?: true) &&
                    (filter.endDate?.let { createdAtMillis < it + 24*60*60*1000 } ?: true)
            val updatedAtMillis = spot.updatedAt?.toDate()?.time ?: 0L
            val interactionOk = (filter.lastInteractionStart?.let { updatedAtMillis >= it } ?: true) &&
                    (filter.lastInteractionEnd?.let { updatedAtMillis < it + 24*60*60*1000 } ?: true)
            val distanceOk = filter.maxDistanceMeters?.let { max ->
                val loc = spot.location
                val userLoc = _uiState.value.lastLocation
                if (loc != null && userLoc != null) {
                    val result = FloatArray(1)
                    Location.distanceBetween(
                        userLoc.latitude, userLoc.longitude,
                        loc.latitude, loc.longitude,
                        result
                    )
                    result[0] <= max
                } else true
            } ?: true
            authorOk && nameOk && searchOk && createdOk && interactionOk && distanceOk
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private suspend fun checkNearby(loc: Location) {
        val db = FirebaseFirestore.getInstance()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val radiusMeters = 100.0
        val now = System.currentTimeMillis()

        val usersSnapshot = db.collection("users").get().await()
        for (doc in usersSnapshot.documents) {
            val uid = doc.id
            if (uid == userId) continue
            val geo = doc.getGeoPoint("location") ?: continue
            val distance = FloatArray(1)
            Location.distanceBetween(loc.latitude, loc.longitude, geo.latitude, geo.longitude, distance)
            val lastNotified = lastNotifiedMap[uid] ?: 0L
            if (distance[0] <= radiusMeters && now - lastNotified >= cooldownMillis) {
                notificationService.showNotification("Korisnik u blizini", "${doc.getString("username") ?: "Nepoznato"} je u krugu od ${radiusMeters.toInt()}m")
                lastNotifiedMap[uid] = now
            }
        }
        // Spots near
        val spotsSnapshot = db.collection("spots").get().await()
        for (doc in spotsSnapshot.documents) {
            val spot = doc.toObject(Spot::class.java) ?: continue
            val locSpot = spot.location ?: continue
            val distance = FloatArray(1)
            Location.distanceBetween(loc.latitude, loc.longitude, locSpot.latitude, locSpot.longitude, distance)
            val lastNotified = lastNotifiedMap[spot.id] ?: 0L
            if (distance[0] <= radiusMeters && now - lastNotified >= cooldownMillis) {
                notificationService.showNotification("Lokacija u blizini", "${spot.name} je u krugu od ${radiusMeters.toInt()}m")
                lastNotifiedMap[spot.id] = now

                // reward user if it is it's first visit
                userRepo.rewardPoints(userId,5, spot.id)
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
