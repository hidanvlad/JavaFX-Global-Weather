import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class WeatherService {

    private static final HttpClient client = HttpClient.newHttpClient();

    // 1.Get Coordinates for a City Name
    public static double[] getCoordinates(String cityName) {
        try {
            String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
            String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + encodedCity + "&count=1&language=en&format=json";

            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            String json = response.body();
            if (!json.contains("\"results\"")) return null;

            String latStr = parseValue(json, "latitude");
            String lonStr = parseValue(json, "longitude");

            return new double[]{ Double.parseDouble(latStr), Double.parseDouble(lonStr) };
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 2.Get Weather using Coordinates
    public static String getWeatherData(double lat, double lon) {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current_weather=true";
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    // 3.Extract Weather Code
    public static int getWeatherCode(String json) {
        String codeStr = parseValue(json, "weathercode");
        try {
            return Integer.parseInt(codeStr);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // 4.Convert Code to Text/Emoji
    public static String getWeatherDescription(int code) {
        if (code == 0) return "Clear Sky ☀️";
        if (code >= 1 && code <= 3) return "Partly Cloudy ⛅";
        if (code >= 45 && code <= 48) return "Foggy 🌫️";
        if (code >= 51 && code <= 67) return "Rain 🌧️";
        if (code >= 71 && code <= 77) return "Snow ❄️";
        if (code >= 80 && code <= 82) return "Heavy Rain 🌦️";
        if (code >= 95 && code <= 99) return "Thunderstorm ⛈️";
        return "Unknown";
    }

    // 5.The "Strict" Parser (Skips the units section)
    public static String parseValue(String json, String key) {
        String splitKey = "\"current_weather\":";
        int dataBlockStart = json.indexOf(splitKey);

        if (dataBlockStart != -1 && !key.equals("latitude") && !key.equals("longitude")) {
            json = json.substring(dataBlockStart);
        }

        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return "N/A";

        startIndex += searchKey.length();
        int endIndex = json.indexOf(",", startIndex);
        if (endIndex == -1) endIndex = json.indexOf("}", startIndex);

        return json.substring(startIndex, endIndex).replace("\"", "").trim();
    }

    // NEW: Maps the WMO code to an image URL
    public static String getWeatherIconUrl(int code) {
        // We use OpenWeatherMap's official icons because they are high-quality and free
        String iconCode = "01d"; // Default to sun

        // Map WMO codes to OpenWeatherMap icon names
        switch (code) {
            case 0: iconCode = "01d"; break; // Clear sky
            case 1: case 2: case 3: iconCode = "03d"; break; // Partly cloudy
            case 45: case 48: iconCode = "50d"; break; // Fog
            case 51: case 53: case 55: iconCode = "09d"; break; // Drizzle
            case 56: case 57: iconCode = "09d"; break; // Freezing Drizzle
            case 61: case 63: case 65: iconCode = "10d"; break; // Rain
            case 66: case 67: iconCode = "13d"; break; // Freezing Rain
            case 71: case 73: case 75: case 77: iconCode = "13d"; break; // Snow
            case 80: case 81: case 82: iconCode = "09d"; break; // Rain showers
            case 85: case 86: iconCode = "13d"; break; // Snow showers
            case 95: case 96: case 99: iconCode = "11d"; break; // Thunderstorm
        }

        // Return the full URL to the image (@2x makes it high resolution)
        return "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
    }
}