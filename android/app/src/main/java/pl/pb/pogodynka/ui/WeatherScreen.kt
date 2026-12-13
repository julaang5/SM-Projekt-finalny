package pl.pb.pogodynka.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.pb.pogodynka.data.CurrentWeather
import pl.pb.pogodynka.data.DayForecast
import pl.pb.pogodynka.data.Place
import pl.pb.pogodynka.data.WeatherCodes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(vm: WeatherViewModel, onMyLocation: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pogodynka") },
                actions = {
                    if (s.isLoading) {
                        CircularProgressIndicator(Modifier.padding(end = 16.dp).size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = vm::refresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Odśwież")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = s.query,
                        onValueChange = vm::onQueryChange,
                        label = { Text("Szukaj miasta…") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(onSearch = { vm.search() }),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = vm::search) { Text("Szukaj") }
                }
            }

            items(s.searchResults, key = { it.id }) { place ->
                Card(onClick = { vm.select(place) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(place.name, style = MaterialTheme.typography.titleMedium)
                        if (place.subtitle.isNotEmpty()) {
                            Text(place.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = onMyLocation, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Użyj mojej lokalizacji (GPS)")
                }
            }

            s.errorMessage?.let { error ->
                item { Text(error, color = MaterialTheme.colorScheme.error) }
            }

            val place = s.selectedPlace
            val current = s.current
            if (place != null && current != null) {
                item { CurrentWeatherCard(place, current) }
                item {
                    OsmMap(
                        place = place,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                item { Text("Prognoza 7 dni", style = MaterialTheme.typography.titleMedium) }
                items(s.days, key = { it.date.toString() }) { DayRow(it) }
            }

            item {
                Text(
                    "📳 Potrząśnij telefonem, aby odświeżyć dane",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CurrentWeatherCard(place: Place, current: CurrentWeather) {
    val (text, emoji) = WeatherCodes.describe(current.weatherCode)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(place.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 48.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "${current.temperature.roundToInt()}°C",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                "Odczuwalna ${current.apparentTemperature.roundToInt()}° · " +
                    "Wilgotność ${current.humidity.roundToInt()}% · " +
                    "Wiatr ${current.windSpeed.roundToInt()} km/h",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val dayFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale("pl", "PL"))

@Composable
private fun DayRow(day: DayForecast) {
    val (_, emoji) = WeatherCodes.describe(day.weatherCode)
    val today = LocalDate.now()
    val label = when (day.date) {
        today -> "Dziś"
        today.plusDays(1) -> "Jutro"
        else -> day.date.format(dayFormatter).replaceFirstChar { it.uppercase() }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji)
        Spacer(Modifier.width(8.dp))
        Text(label, modifier = Modifier.weight(1f))
        Text(
            "${day.min.roundToInt()}° / ${day.max.roundToInt()}°",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
