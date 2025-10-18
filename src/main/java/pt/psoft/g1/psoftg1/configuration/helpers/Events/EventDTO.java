package pt.psoft.g1.psoftg1.configuration.helpers.Events;

/**
 * Data Transfer Object (DTO) used internally to represent a historical event.
 * <p>
 * This object is independent of any external API format and is used within
 * the application's business logic or controllers.
 * </p>
 */
public class EventDTO {
    private String year;
    private String month;
    private String day;
    private String description;

    public EventDTO() {}

    public EventDTO(String year, String month, String day, String description) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.description = description;
    }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
