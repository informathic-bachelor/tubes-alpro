package finaltask.generator;

public enum CaseStudy {
    STUDENT_MANAGEMENT(1, "Student Management", "IPK * 100", 0, 400),
    LIBRARY(2, "Library", "Publication Year", 1990, 2026),
    PATIENT_QUEUE(3, "Patient Queue", "Queue Number", 1, 10_000),
    TRANSPORT_TICKET(4, "Transport Ticket", "Ticket Price", 50_000, 2_000_000),
    HOTEL_RESERVATION(5, "Hotel Reservation", "Total Price", 200_000, 5_000_000),
    ONLINE_STORE(6, "Online Store", "Product Price", 5_000, 20_000_000);

    private final int code;
    private final String caseName;
    private final String attributeName;
    private final int minValue;
    private final int maxValue;

    CaseStudy(int code, String caseName, String attributeName, int minValue, int maxValue) {
        this.code = code;
        this.caseName = caseName;
        this.attributeName = attributeName;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public int getCode() { return code; }
    public String getCaseName() { return caseName; }
    public String getAttributeName() { return attributeName; }
    public int getMinValue() { return minValue; }
    public int getMaxValue() { return maxValue; }

    public static CaseStudy fromCode(int code) {
        for (CaseStudy study : values()) {
            if (study.code == code) {
                return study;
            }
        }
        throw new IllegalArgumentException("Invalid case study code: " + code);
    }
}
