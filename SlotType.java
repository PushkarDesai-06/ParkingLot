public enum SlotType {
    SMALL(10), // Example hourly rates
    MEDIUM(20),
    LARGE(30);

    private final double hourlyRate;

    SlotType(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }
}
