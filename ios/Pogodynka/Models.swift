import Foundation

// MARK: - Odpowiedź API prognozy (Open-Meteo /v1/forecast)

struct ForecastResponse: Decodable {
    let current: CurrentWeather
    let daily: DailyWeather
}

struct CurrentWeather: Decodable, Equatable {
    let temperature: Double
    let humidity: Double
    let apparentTemperature: Double
    let weatherCode: Int
    let windSpeed: Double

    enum CodingKeys: String, CodingKey {
        case temperature = "temperature_2m"
        case humidity = "relative_humidity_2m"
        case apparentTemperature = "apparent_temperature"
        case weatherCode = "weather_code"
        case windSpeed = "wind_speed_10m"
    }
}

struct DailyWeather: Decodable {
    let time: [String]
    let weatherCode: [Int]
    let temperatureMax: [Double]
    let temperatureMin: [Double]

    enum CodingKeys: String, CodingKey {
        case time
        case weatherCode = "weather_code"
        case temperatureMax = "temperature_2m_max"
        case temperatureMin = "temperature_2m_min"
    }

    /// Zamienia tablice kolumnowe z API na listę dni.
    func toDays() -> [DayForecast] {
        let parser = DateFormatter()
        parser.dateFormat = "yyyy-MM-dd"
        parser.locale = Locale(identifier: "en_US_POSIX")

        let count = [time.count, weatherCode.count, temperatureMax.count, temperatureMin.count].min() ?? 0
        return (0..<count).compactMap { i in
            guard let date = parser.date(from: time[i]) else { return nil }
            return DayForecast(
                id: time[i],
                date: date,
                weatherCode: weatherCode[i],
                max: temperatureMax[i],
                min: temperatureMin[i]
            )
        }
    }
}

struct DayForecast: Identifiable {
    let id: String
    let date: Date
    let weatherCode: Int
    let max: Double
    let min: Double

    private static let formatter: DateFormatter = {
        let f = DateFormatter()
        f.locale = Locale(identifier: "pl_PL")
        f.dateFormat = "EEEE, d MMM"
        return f
    }()

    var label: String {
        if Calendar.current.isDateInToday(date) { return "Dziś" }
        if Calendar.current.isDateInTomorrow(date) { return "Jutro" }
        return DayForecast.formatter.string(from: date).capitalized
    }
}

// MARK: - Odpowiedź API geokodowania (Open-Meteo /v1/search)

struct GeocodingResponse: Decodable {
    let results: [Place]?
}

struct Place: Decodable, Identifiable, Hashable {
    let id: Int
    let name: String
    let latitude: Double
    let longitude: Double
    let country: String?
    let admin1: String?

    var subtitle: String {
        [admin1, country].compactMap { $0 }.joined(separator: ", ")
    }
}
