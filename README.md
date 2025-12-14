# Global Weather App 🌤️

A lightweight, modern desktop weather application built with **Java** and **JavaFX**. This tool fetches real-time meteorological data using the **Open-Meteo API** and features a custom-built JSON parser and asynchronous data handling.


## 📋 Overview

The Global Weather App allows users to search for any city worldwide and instantly retrieve current weather conditions. Unlike typical beginner projects, this application implements a **custom JSON parsing logic** and handles network requests asynchronously to ensure a freeze-free user experience.

## ✨ Key Features

* **Live Data Fetching:** Integrates with the [Open-Meteo API](https://open-meteo.com/) for accurate, real-time weather data.
* **Asynchronous Concurrency:** Uses `Java Threads` and `Platform.runLater()` to perform network operations in the background, keeping the GUI responsive.
* **Custom JSON Parser:** Implements a manual string-parsing algorithm to extract data from JSON responses without relying on heavy external libraries (like Jackson or Gson).
* **Persistent Config:** Automatically saves the last searched city to a local config file, restoring the user's session on the next launch.
* **Dynamic UI:**
    * Fetches high-quality weather icons dynamically based on WMO codes.
    * Features a "Glassmorphism" style design using advanced CSS styling.

## 🛠️ Technical Implementation

* **Networking:** `java.net.http.HttpClient` for sending async HTTP requests.
* **GUI Architecture:** JavaFX (`Stage`, `Scene`, `VBox`, `StackPane`).
* **Data Handling:** Manual String manipulation for JSON extraction (demonstrating core algorithmic logic).
* **Styling:** External `weather.css` file using linear gradients and box shadows.


## 🚀 How to Run

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/hidanvlad/JavaFX-Global-Weather.git](https://github.com/hidanvlad/JavaFX-Global-Weather.git)
    ```
2.  **Run via IntelliJ/Eclipse:**
    * Navigate to `src/Launcher.java`.
    * Right-click -> **Run 'Launcher.main()'**.

## 📝 License

This project is open source and available for educational purposes.
