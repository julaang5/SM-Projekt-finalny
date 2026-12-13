package pl.pb.pogodynka.data

/** Opis kodów pogody WMO zwracanych przez Open-Meteo. */
object WeatherCodes {
    fun describe(code: Int): Pair<String, String> = when (code) {
        0 -> "Bezchmurnie" to "☀️"
        1 -> "Przeważnie bezchmurnie" to "🌤️"
        2 -> "Częściowe zachmurzenie" to "⛅"
        3 -> "Pochmurno" to "☁️"
        45, 48 -> "Mgła" to "🌫️"
        51, 53, 55 -> "Mżawka" to "🌦️"
        56, 57 -> "Marznąca mżawka" to "🌧️"
        61, 63, 65 -> "Deszcz" to "🌧️"
        66, 67 -> "Marznący deszcz" to "🌧️"
        71, 73, 75 -> "Śnieg" to "🌨️"
        77 -> "Ziarnisty śnieg" to "🌨️"
        80, 81, 82 -> "Przelotny deszcz" to "🌦️"
        85, 86 -> "Przelotny śnieg" to "🌨️"
        95 -> "Burza" to "⛈️"
        96, 99 -> "Burza z gradem" to "⛈️"
        else -> "Nieznane" to "❓"
    }
}
