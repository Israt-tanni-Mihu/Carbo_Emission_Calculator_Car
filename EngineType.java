class EngineType extends VehicleComponent {
    public EngineType(String name) {
        this.name = name;
    }

    @Override
    public double calculateEmissionFactor() {
        // Fixed emission factor for demonstration purposes
        return 1.5;
    }
}
