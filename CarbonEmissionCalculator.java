import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;


class CarbonEmissionCalculator {
    // Lists to store available engine and fuel types
    static ArrayList<VehicleComponent> engineTypes = new ArrayList<>();
    static ArrayList<VehicleComponent> fuelTypes = new ArrayList<>();
    static HashMap<String, String> userCalculations = new HashMap<>(); // Tracks user calculations
    static String adminPassword = "miraz1490"; // Default admin password

    // User panel to calculate carbon emissions
    public static void userPanel(Scanner scanner) {
        System.out.println("\n--- User Panel ---");

        System.out.print("Enter your name: ");
        scanner.nextLine(); // Clear buffer
        String userName = scanner.nextLine();

        System.out.println("Available Engine Types:");
        for (int i = 0; i < engineTypes.size(); i++) {
            System.out.println((i + 1) + ". " + engineTypes.get(i).getName());
        }

        System.out.print("Select engine type (1-" + engineTypes.size() + "): ");
        int engineChoice = scanner.nextInt();
        if (engineChoice < 1 || engineChoice > engineTypes.size()) {
            System.out.println("Invalid engine type selected!");
            return;
        }
        EngineAge engineAge = new EngineAge();
        System.out.print("Enter engine/car age (in years): ");
        int years = scanner.nextInt();
        System.out.print("Enter additional months (0-11): ");
        int months = scanner.nextInt();
        try {
            engineAge.setAge(years, months);
        } catch (Exception e) {
            System.out.println("Invalid age input: " + e.getMessage());
            return;
        }

        System.out.println("Available Fuel Types:");
        for (int i = 0; i < fuelTypes.size(); i++) {
            System.out.printf("%d. %s (Carbon Emission Factor: %.2f)\n", i + 1, fuelTypes.get(i).getName(),
                    ((FuelType) fuelTypes.get(i)).calculateEmissionFactor());
        }

        System.out.print("Select fuel type (1-" + fuelTypes.size() + "): ");
        int fuelChoice = scanner.nextInt();
        if (fuelChoice < 1 || fuelChoice > fuelTypes.size()) {
            System.out.println("Invalid fuel type selected!");
            return;
        }

        System.out.print("Enter distance traveled (in km): ");
        double distance = scanner.nextDouble();

        VehicleComponent fuel = fuelTypes.get(fuelChoice - 1);
        double emissionFactor = fuel.calculateEmissionFactor();
        double emission = distance * emissionFactor / (engineAge.getAgeInYears() * 0.5);
        System.out.printf("Your estimated carbon emission is: %.2f kg CO2\n", emission);

        userCalculations.put(userName, "Emission: " + emission + " kg CO2");

        if (emission <= 10) {
            System.out.println("Emission rate is too low! Congratulations on your excellent choice.");
        } else if (emission > 10 && emission <= 15) {
            System.out.println("Emission rate is medium. Consider limiting your travel distance.");
        } else if (emission > 15) {
            System.out.println("Emission rate is high! Avoid using this configuration.");
        }
    }

    public static void adminPanel(Scanner scanner) {
        System.out.println("\n--- Admin Panel ---");
        System.out.print("Enter admin password: ");
        String password = scanner.next();
        if (!password.equals(adminPassword)) {
            System.out.println("Invalid password! Access denied.");
            return;
        }
        while (true) {
            System.out.println("\n1. Add Engine Type");
            System.out.println("2. Add Fuel Type");
            System.out.println("3. View All Data");
            System.out.println("4. View User List");
            System.out.println("5. Change Admin Password");
            System.out.println("6. Logout");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            if (choice == 1) {
                System.out.print("Enter new engine type: ");
                scanner.nextLine(); // Clear buffer
                String newEngineType = scanner.nextLine();
                engineTypes.add(new EngineType(newEngineType));
                System.out.println("Engine type added successfully!");
            } else if (choice == 2) {
                System.out.print("Enter new fuel type: ");
                scanner.nextLine(); // Clear buffer
                String newFuelType = scanner.nextLine();
                System.out.print("Enter emission factor for " + newFuelType + ": ");
                double newEmissionFactor = scanner.nextDouble();
                fuelTypes.add(new FuelType(newFuelType, newEmissionFactor));
                System.out.println("Fuel type added successfully!");
            } else if (choice == 3) {
                System.out.println("\n--- Current Data ---");
                System.out.println("Engine Types:");
                for (VehicleComponent engine : engineTypes) {
                    System.out.println("- " + engine.getName());
                }
                System.out.println("Fuel Types:");
                for (VehicleComponent fuel : fuelTypes) {
                    System.out.printf("- %s (Carbon Emission Factor: %.2f)\n", fuel.getName(),
                            ((FuelType) fuel).calculateEmissionFactor());
                }
                System.out.println("User Calculations:");
                for (String user : userCalculations.keySet()) {
                    System.out.println("- User: " + user + ", " + userCalculations.get(user));
                }
            } else if (choice == 4) {
                System.out.println("\n--- User List ---");
                for (String user : userCalculations.keySet()) {
                    System.out.println("- User: " + user + ", " + userCalculations.get(user));
                }
            } else if (choice == 5) {
                System.out.print("Enter new admin password: ");
                String newPassword = scanner.next();
                adminPassword = newPassword;
                System.out.println("Admin password changed successfully!");
            } else if (choice == 6) {
                System.out.println("Logging out...");
                break;
            } else {
                System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}
