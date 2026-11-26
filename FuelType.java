class FuelType extends VehicleComponent {
    private double emissionFactor;

    public FuelType(String name, double emissionFactor) {
        this.name = name;
        this.emissionFactor = emissionFactor;
    }

    @Override
    public double calculateEmissionFactor() {
        return emissionFactor;
    }
}
