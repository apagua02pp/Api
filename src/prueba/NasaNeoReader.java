package prueba;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

public class NasaNeoReader {

    public static void main(String[] args) {
        // URL de la API de la NASA (usa DEMO_KEY para pruebas)
        String apiUrl = "https://api.nasa.gov/neo/rest/v1/feed?start_date=2015-09-07&end_date=2015-09-08&api_key=DEMO_KEY";

        try {
            // 1. Crear conexión HTTP
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            // 2. Verificar respuesta
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                throw new RuntimeException("HTTP error code: " + responseCode);
            }

            // 3. Leer respuesta
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            // 4. Parsear JSON
            JSONObject jsonResponse = new JSONObject(response.toString());

            // 5. Obtener el número total de NEOs
            int totalNEOs = jsonResponse.getInt("element_count");
            System.out.println("Objetos Cercanos a la Tierra (NEOs) detectados: " + totalNEOs);
            System.out.println("Periodo: 2015-09-07 a 2015-09-08");
            System.out.println("==============================================");

            // 6. Acceder a "near_earth_objects" (objeto con claves de fecha)
            JSONObject nearEarthObjects = jsonResponse.getJSONObject("near_earth_objects");

            // Recorrer cada fecha (en este caso, "2015-09-07" y "2015-09-08")
            String[] fechas = JSONObject.getNames(nearEarthObjects);
            for (String fecha : fechas) {
                JSONArray asteroides = nearEarthObjects.getJSONArray(fecha);
                System.out.println("\n📆 Fecha: " + fecha + " → " + asteroides.length() + " asteroides");

                for (int i = 0; i < asteroides.length(); i++) {
                    JSONObject asteroide = asteroides.getJSONObject(i);

                    String nombre = asteroide.getString("name");
                    boolean esPotencialmentePeligroso = asteroide.getBoolean("is_potentially_hazardous_asteroid");

                    // Diámetro estimado (en km)
                    JSONObject estimatedDiameter = asteroide.getJSONObject("estimated_diameter");
                    JSONObject diamKm = estimatedDiameter.getJSONObject("kilometers");
                    double diamMin = diamKm.getDouble("estimated_diameter_min");
                    double diamMax = diamKm.getDouble("estimated_diameter_max");

                    // Información de acercamiento
                    JSONArray closeApproachData = asteroide.getJSONArray("close_approach_data");
                    JSONObject primerAcercamiento = closeApproachData.getJSONObject(0);
                    double distanciaKm = primerAcercamiento
                            .getJSONObject("miss_distance")
                            .getDouble("kilometers");
                    double velocidadKmH = primerAcercamiento
                            .getJSONObject("relative_velocity")
                            .getDouble("kilometers_per_hour");

                    
                    System.out.println("\n  Asteroide #" + (i + 1) + ": " + nombre);
                    System.out.printf("    Diámetro estimado: %.3f – %.3f km%n", diamMin, diamMax);
                    System.out.printf("    Distancia de acercamiento: %.0f km%n", distanciaKm);
                    System.out.printf("    Velocidad relativa: %.0f km/h%n", velocidadKmH);
                    System.out.println("    ¿Potencialmente peligroso? " + (esPotencialmentePeligroso ? "SÍ" : "NO"));
                }
            }

            connection.disconnect();

        } catch (Exception e) {
            System.err.println("Error al consumir la API de la NASA:");
            e.printStackTrace();
        }
    }
}
