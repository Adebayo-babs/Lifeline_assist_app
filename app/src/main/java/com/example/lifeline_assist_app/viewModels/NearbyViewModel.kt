package com.example.lifeline_assist_app.viewModels

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeline_assist_app.LifelineApp
import com.example.lifeline_assist_app.NearbyLocationEntity
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.PlaceTypes
import com.google.android.libraries.places.api.net.FindCurrentPlaceRequest
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NearbyViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as LifelineApp).container.nearbyLocationRepository

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    val locations = repo.getAllLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun fetchNearbyPlaces(context: Context, lat: Double, lng: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val placesClient = Places.createClient(context)
                val latLng = LatLng(lat, lng)

                // Search for hospitals, clinics, pharmacies
                val types = listOf(
                    PlaceTypes.HOSPITAL,
                    PlaceTypes.PHARMACY
                )

                val placeFields = listOf(
                    Place.Field.ID,
                    Place.Field.NAME,
                    Place.Field.ADDRESS,
                    Place.Field.LAT_LNG,
                    Place.Field.PHONE_NUMBER,
                    Place.Field.TYPES
                )

                val request = FindCurrentPlaceRequest.newInstance(placeFields)

                // Use SearchNearbyRequest for Places SDK v4
                val searchRequest = SearchNearbyRequest.builder(
                    CircularBounds.newInstance(latLng, 5000.0), // 5km radius
                    placeFields
                )
                    .setIncludedTypes(listOf("hospital", "pharmacy", "doctor"))
                    .setMaxResultCount(20)
                    .build()

                placesClient.searchNearby(searchRequest)
                    .addOnSuccessListener { response ->
                        val entities = response.places.mapIndexed { _, place ->
                            val placeLatLng = place.location
                            val distanceKm = if (placeLatLng != null) {
                                calculateDistance(lat, lng, placeLatLng.latitude, placeLatLng.longitude)
                            } else 0.0

                            val type = when {
                                place.placeTypes?.contains("hospital") == true -> "HOSPITAL"
                                place.placeTypes?.contains("pharmacy") == true -> "PHARMACY"
                                else -> "CLINIC"
                            }

                            NearbyLocationEntity(
                                placeId   = place.id ?: "${place.name}_${System.currentTimeMillis()}",
                                name      = place.name ?: "Unknown",
                                address   = place.formattedAddress ?: place.address ?: "",
                                latitude  = placeLatLng?.latitude ?: lat,
                                longitude = placeLatLng?.longitude ?: lng,
                                phone     = place.phoneNumber ?: "",
                                type      = type,
                                distanceKm = distanceKm
                            )
                        }.sortedBy { it.distanceKm }

                        viewModelScope.launch {
                            repo.refreshLocations(entities)
                            _isLoading.value = false
                        }
                    }
                    .addOnFailureListener { exception ->
                        _error.value = "Could not load nearby places: ${exception.message}"
                        _isLoading.value = false
                    }

            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return earthRadius * c
    }
}