package clinic;

/** The message sent the day before a visit. */
public class Reminder {

    public String textFor(Appointment appointment) {
        return "Dear " + appointment.patient().name() + ", you see " + appointment.doctor().name()
                + " tomorrow at " + appointment.hour() + ":00.";
    }
}
