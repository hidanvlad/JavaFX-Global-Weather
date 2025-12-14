import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class WeatherGUI extends Application {

    private TextField txtCity;
    private Label lblCity, lblTemp, lblWind, lblDesc;
    private ImageView weatherIcon;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Global Weather");

        // --- UI COMPONENTS ---

        // 1. Search Bar
        txtCity = new TextField();
        txtCity.setPromptText("Search city...");
        txtCity.getStyleClass().add("search-box");
        txtCity.setMaxWidth(200);

        Button btnFetch = new Button("Search");
        btnFetch.getStyleClass().add("search-button");

        // 2. Weather Info
        lblCity = new Label("Weather App");
        lblCity.getStyleClass().add("city-label");

        weatherIcon = new ImageView();
        weatherIcon.setFitHeight(80);
        weatherIcon.setFitWidth(80);

        lblTemp = new Label("--°C");
        lblTemp.getStyleClass().add("temp-label");

        lblDesc = new Label("Enter a city to start");
        lblDesc.getStyleClass().add("details-label");

        lblWind = new Label("Wind: --");
        lblWind.getStyleClass().add("details-label");

        //--- LAYOUT ---

        // The "Card" Container
        VBox card = new VBox(10, txtCity, btnFetch, lblCity, weatherIcon, lblTemp, lblDesc, lblWind);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("weather-card"); // Apply the glass CSS
        card.setMaxSize(320, 450); // Limit card size

        //The Root (Background)
        StackPane root = new StackPane(card); // Centers the card on the screen

        // --- ACTIONS ---
        btnFetch.setOnAction(e -> fetchWeather(txtCity.getText().trim()));
        txtCity.setOnAction(e -> fetchWeather(txtCity.getText().trim()));

        // --- SCENE ---
        Scene scene = new Scene(root, 500, 600); // Bigger window to show background

        // Load CSS Safely
        try {
            scene.getStylesheets().add(getClass().getResource("weather.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS file not found! Check the file name.");
        }

        primaryStage.setScene(scene);
        primaryStage.show();

        // Load saved city
        String savedCity = Config.loadLastCity();
        if (savedCity != null && !savedCity.isEmpty()) {
            txtCity.setText(savedCity);
            fetchWeather(savedCity);
        }
    }

    private void fetchWeather(String cityName) {
        if (cityName.isEmpty()) return;
        lblDesc.setText("Checking satellite...");

        new Thread(() -> {
            double[] coords = WeatherService.getCoordinates(cityName);

            Platform.runLater(() -> {
                if (coords != null) {
                    String json = WeatherService.getWeatherData(coords[0], coords[1]);

                    String temp = WeatherService.parseValue(json, "temperature");
                    String wind = WeatherService.parseValue(json, "windspeed");
                    int code = WeatherService.getWeatherCode(json);
                    String desc = WeatherService.getWeatherDescription(code);

                    lblCity.setText(cityName.toUpperCase());
                    // Remove decimals for cleaner look (e.g., 15.4 -> 15)
                    lblTemp.setText(temp.split("\\.")[0] + "°");
                    lblDesc.setText(desc);
                    lblWind.setText("Wind: " + wind + " km/h");

                    String iconUrl = WeatherService.getWeatherIconUrl(code);
                    weatherIcon.setImage(new Image(iconUrl, true));

                    Config.saveCity(cityName);

                } else {
                    lblCity.setText("Not Found");
                    lblDesc.setText("Could not find city.");
                    weatherIcon.setImage(null);
                }
            });
        }).start();
    }
}