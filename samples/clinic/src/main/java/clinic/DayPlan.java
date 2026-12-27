package clinic;

/** The list a doctor sees in the morning. */
public class DayPlan {

    private final Schedule schedule;

    public DayPlan(Schedule schedule) {
        this.schedule = schedule;
    }

    public String print(int day) {
        StringBuilder text = new StringBuilder("Day " + day + "\n");
        for (Appointment appointment : schedule.onDay(day)) {
            text.append(appointment.hour()).append(":00 ").append(appointment.patient().name()).append('\n');
        }
        return text.toString();
    }
}
