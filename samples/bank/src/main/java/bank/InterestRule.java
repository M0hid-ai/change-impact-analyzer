package bank;

/** Decides how much interest an account earns. */
public interface InterestRule {

    /** Interest for one year, in cents. */
    long yearlyInterest(long balance);
}
