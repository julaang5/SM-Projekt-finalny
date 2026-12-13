package pl.pb.pogodynka.data

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

// Odpowiedź API prognozy (Open-Meteo /v1/forecast)

data class ForecastResponse(
    val current: CurrentWeather,
    val daily: DailyWeather
)

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Double,
    @SerializedName("apparent_temperature") val apparentTemperature: Double,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double
)

data class DailyWeather(
    val time: List<String>,
    @SerializedName("weather_code") val weatherCode: List<Int>,
    @SerializedName("temperature_2m_max") val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min") val temperatureMin: List<Double>
) {
    /** Zamienia tablice kolumnowe z API na listę dni. */
    fun toDays(): List<DayForecast> {
        val count = minOf(time.size, weatherCode.size, temperatureMax.size, temperatureMin.size)
        return (0 until count).map { i ->
            DayForecast(
                date = LocalDate.parse(time[i]),
                weatherCode = weatherCode[i],
                max = temperatureMax[i],
                min = temperatureMin[i]
            )
        }
    }
}

data class DayForecast(
    val date: LocalDate,
    val weatherCode: Int,
    val max: Double,
    val min: Double
)

// Odpowiedź API geokodowania (Open-Meteo /v1/search)

data class GeocodingResponse(
    val results: List<Place>?
)

data class Place(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
) {
    val subtitle: String
        get() = listOfNotNull(admin1, country).joinToString(", ")
}
