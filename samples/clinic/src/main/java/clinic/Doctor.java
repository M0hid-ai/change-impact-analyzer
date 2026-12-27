package clinic;

/** Someone who treats patients during fixed hours. */
public record Doctor(String name, int firstHour, int lastHour) {

    public boolean worksAt(int hour) {
        return hour >= firstHour && hour < lastHour;
    }
}
