package clinic;

/** Books visits for patients. */
public class BookingDesk {

    private final Schedule schedule;

    public BookingDesk(Schedule schedule) {
        this.schedule = schedule;
    }

    /** Books the first free hour of the day. */
    public Appointment book(Patient patient, Doctor doctor, int day) {
        for (int hour = doctor.firstHour(); hour < doctor.lastHour(); hour++) {
            Appointment wanted = new Appointment(patient, doctor, day, hour);
            if (schedule.isFree(wanted)) {
                schedule.add(wanted);
                return wanted;
            }
        }
        throw new IllegalStateException(doctor.name() + " is fully booked.");
    }
}
