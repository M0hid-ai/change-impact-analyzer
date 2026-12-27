package clinic;

/** One hour with a doctor. */
public record Appointment(Patient patient, Doctor doctor, int day, int hour) {

    public boolean clashesWith(Appointment other) {
        return doctor.equals(other.doctor) && day == other.day && hour == other.hour;
    }
}
