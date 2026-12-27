package clinic;

/** Books two visits and prints the plan. */
public final class ClinicApp {

    public static void main(String[] args) {
        Schedule schedule = new Schedule();
        BookingDesk desk = new BookingDesk(schedule);
        Doctor doctor = new Doctor("Dr. Example", 9, 12);
        Appointment first = desk.book(new Patient("Patient One", "000-0001"), doctor, 1);
        desk.book(new Patient("Patient Two", "000-0002"), doctor, 1);
        System.out.println(new Reminder().textFor(first));
        System.out.println(new DayPlan(schedule).print(1));
    }
}
