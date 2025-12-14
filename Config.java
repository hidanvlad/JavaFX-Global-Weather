import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Config {

    private static final String FILE_NAME = "config.txt";

    //Save the city name to a file
    public static void saveCity(String cityName) {
        try {
            Files.writeString(Paths.get(FILE_NAME), cityName);
        } catch (IOException e) {
            System.out.println("Could not save config!");
        }
    }

    //Load the city name from the file (returns null if no file exists)
    public static String loadLastCity() {
        Path path = Paths.get(FILE_NAME);
        if (Files.exists(path)) {
            try {
                return Files.readString(path).trim();
            } catch (IOException e) {
                return null;
            }
        }
        return null;
    }
}