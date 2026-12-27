package clinic;

import java.util.ArrayList;
import java.util.List;

/** All booked appointments. */
public class Schedule {

    private final List<Appointment> booked = new ArrayList<>();

    public boolean isFree(Appointment wanted) {
        return wanted.doctor().worksAt(wanted.hour())
                && booked.stream().noneMatch(wanted::clashesWith);
    }

    public void add(Appointment appointment) {
        if (!isFree(appointment)) {
            throw new IllegalStateException("That hour is not available.");
        }
        booked.add(appointment);
    }

    public List<Appointment> onDay(int day) {
        return booked.stream().filter(appointment -> appointment.day() == day).toList();
    }
}
