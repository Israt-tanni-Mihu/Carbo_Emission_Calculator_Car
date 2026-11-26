public class EngineAge {
    private int years;
    private int months;

    // Method to set age with validation
    public void setAge(int years, int months) throws Exception {
        if (months < 0 || months > 11) {
            throw new Exception("Months should be between 0 and 11.");
        }
        this.years = years;
        this.months = months;
    }

    // Method to get age as a decimal value
    public double getAgeInYears() {
        return years + (months / 12.0);
    }
}

    
