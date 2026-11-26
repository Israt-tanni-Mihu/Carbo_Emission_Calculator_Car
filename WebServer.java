import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class WebServer {

    public static void main(String[] args) throws IOException {
        // MainProgram-এর মতো একই শুরুর ডেটা
        CarbonEmissionCalculator.engineTypes.add(new EngineType("1st Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("2nd Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("3rd Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("4th Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("5th Category"));
        CarbonEmissionCalculator.fuelTypes.add(new FuelType("Petrol", 2.31));
        CarbonEmissionCalculator.fuelTypes.add(new FuelType("Diesel", 2.68));

        // হোস্টিং সাইট PORT দিলে সেটা নেবে, না দিলে 8080
        String portEnv = System.getenv("PORT");
        int port = (portEnv != null) ? Integer.parseInt(portEnv) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // HTML আর CSS ফাইল দেখানোর অংশ
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            Path file = Paths.get("web", path.substring(1)).normalize();
            byte[] body;
            int status;
            String type = "text/html; charset=UTF-8";

            if (file.startsWith("web") && Files.exists(file)) {
                body = Files.readAllBytes(file);
                status = 200;
                if (path.endsWith(".css")) {
                    type = "text/css; charset=UTF-8";
                }
            } else {
                body = "404 - Page not found".getBytes();
                status = 404;
            }
            send(exchange, status, type, body);
        });

        // Calculate বাটনের অংশ
        server.createContext("/calculate", exchange -> {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "text/plain", "Use the form".getBytes());
                return;
            }

            String data = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> form = parseForm(data);

            String html;
            try {
                String name = form.get("name");
                int engineChoice = Integer.parseInt(form.get("engine"));
                int fuelChoice = Integer.parseInt(form.get("fuel"));
                int years = Integer.parseInt(form.get("years"));
                int months = Integer.parseInt(form.get("months"));
                double distance = Double.parseDouble(form.get("distance"));

                if (engineChoice < 1 || engineChoice > CarbonEmissionCalculator.engineTypes.size()) {
                    throw new Exception("Invalid engine type selected!");
                }
                if (fuelChoice < 1 || fuelChoice > CarbonEmissionCalculator.fuelTypes.size()) {
                    throw new Exception("Invalid fuel type selected!");
                }

                EngineAge age = new EngineAge();
                age.setAge(years, months);
                if (age.getAgeInYears() <= 0) {
                    throw new Exception("Engine age must be more than 0.");
                }

                VehicleComponent fuel = CarbonEmissionCalculator.fuelTypes.get(fuelChoice - 1);
                double kmPerLitre = 12.0;
                double litres = distance / kmPerLitre;
                double ageFactor = 1 + 0.02 * age.getAgeInYears();
                double emission = litres * fuel.calculateEmissionFactor() * ageFactor;

                CarbonEmissionCalculator.userCalculations.put(name, "Emission: " + emission + " kg CO2");

                String message;
                if (emission <= 10) {
                    message = "Emission rate is too low! Congratulations on your excellent choice.";
                } else if (emission <= 15) {
                    message = "Emission rate is medium. Consider limiting your travel distance.";
                } else {
                    message = "Emission rate is high! Avoid using this configuration.";
                }

                html = page("Hello, " + escape(name) + "!",
                        "<p class=\"result\">" + String.format("%.2f", emission) + " kg CO₂</p>"
                                + "<p class=\"subtitle\">" + message + "</p>");
            } catch (Exception e) {
                html = page("Something went wrong", "<p class=\"subtitle\">" + escape(e.getMessage()) + "</p>");
            }

            send(exchange, 200, "text/html; charset=UTF-8", html.getBytes(StandardCharsets.UTF_8));
        });

        server.start();
        System.out.println("Server running on port " + port);
    }

    // রেজাল্ট পেজ বানায়, একই style.css ব্যবহার করে
    static String page(String title, String content) {
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
                + "<title>Result</title><link rel=\"stylesheet\" href=\"/style.css\"></head><body>"
                + "<div class=\"card\"><h1>" + title + "</h1>" + content
                + "<a href=\"/\"><button type=\"button\">Calculate again</button></a>"
                + "</div></body></html>";
    }

    static Map<String, String> parseForm(String data) {
        Map<String, String> map = new HashMap<>();
        for (String pair : data.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }
}