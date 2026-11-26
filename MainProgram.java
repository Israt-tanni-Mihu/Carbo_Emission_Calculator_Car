import java.util.Scanner;

class MainProgram {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Ensure static lists are initialized
        CarbonEmissionCalculator.engineTypes.add(new EngineType("1st Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("2nd Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("3rd Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("4th Category"));
        CarbonEmissionCalculator.engineTypes.add(new EngineType("5th Category"));

        CarbonEmissionCalculator.fuelTypes.add(new FuelType("Petrol", 2.31));
        CarbonEmissionCalculator.fuelTypes.add(new FuelType("Diesel", 2.68));

        while (true) {
            System.out.println("\n--- Carbon Emission Calculator ---");
            System.out.println("1. User Panel");
            System.out.println("2. Admin Panel");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            try {
                if (!scanner.hasNextInt()) {
                    System.out.println("Invalid input! Please enter a number.");
                    scanner.next(); // Clear invalid input
                    continue;
                }

                int choice = scanner.nextInt();

                if (choice == 1) {
                    CarbonEmissionCalculator.userPanel(scanner);
                } else if (choice == 2) {
                    CarbonEmissionCalculator.adminPanel(scanner);
                } else if (choice == 3) {
                    System.out.println("Exiting the program. Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid choice! Please try again.");
                }
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
                e.printStackTrace(); // Optional for debugging
            }
        }

        scanner.close();
    }
}
