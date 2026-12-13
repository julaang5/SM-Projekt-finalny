package pl.pb.pogodynka.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import pl.pb.pogodynka.data.CurrentWeather
import pl.pb.pogodynka.data.DayForecast
import pl.pb.pogodynka.data.Place
import pl.pb.pogodynka.data.WeatherApi
import pl.pb.pogodynka.sensors.LocationProvider

data class WeatherUiState(
    val query: String = "",
    val searchResults: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val current: CurrentWeather? = null,
    val days: List<DayForecast> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class WeatherViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(WeatherUiState())
    val state: StateFlow<WeatherUiState> = _state.asStateFlow()

    private val locationProvider = LocationProvider(app)
    private var lastRefresh = 0L

    fun onQueryChange(text: String) = _state.update { it.copy(query = text) }

    fun search() {
        val text = _state.value.query.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            _state.update { it.copy(errorMessage = null) }
            try {
                val results = WeatherApi.geocoding.search(text).results.orEmpty()
                _state.update {
                    it.copy(
                        searchResults = results,
                        errorMessage = if (results.isEmpty()) "Nie znaleziono miasta „$text”." else null
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = "Błąd wyszukiwania: ${e.message}") }
            }
        }
    }

    fun select(place: Place) {
        _state.update { it.copy(searchResults = emptyList(), query = "") }
        load(place)
    }

    fun loadMyLocation() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val location = withTimeout(15_000) { locationProvider.currentLocation() }
                val name = locationProvider.placeName(location)
                fetch(Place(id = -1, name = name, latitude = location.latitude, longitude = location.longitude))
            } catch (e: TimeoutCancellationException) {
                _state.update { it.copy(errorMessage = "Nie udało się ustalić lokalizacji GPS. Spróbuj ponownie lub wyszukaj miasto.") }
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = e.message ?: "Błąd lokalizacji.") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update { it.copy(errorMessage = "Brak zgody na lokalizację – wyszukaj miasto ręcznie.") }
    }

    /** Wywoływane przyciskiem odświeżania oraz potrząśnięciem telefonu (akcelerometr). */
    fun refresh() {
        val now = System.currentTimeMillis()
        if (_state.value.isLoading || now - lastRefresh < 1500) return
        lastRefresh = now
        val place = _state.value.selectedPlace
        if (place != null) load(place) else loadMyLocation()
    }

    private fun load(place: Place) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                fetch(place)
            } catch (e: Exception) {
                _state.update { it.copy(errorMessage = "Nie udało się pobrać pogody: ${e.message}") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun fetch(place: Place) {
        val response = WeatherApi.forecast.forecast(place.latitude, place.longitude)
        lastRefresh = System.currentTimeMillis()
        _state.update {
            it.copy(
                selectedPlace = place,
                current = response.current,
                days = response.daily.toDays()
            )
        }
    }
}
