package library;

import java.util.HashMap;
import java.util.Map;

/** Money each member owes, in cents. */
public final class FineAccounts {

    private final Map<String, Long> balances = new HashMap<>();

    public void charge(Member member, long cents) {
        if (cents > 0) {
            balances.merge(member.id(), cents, Long::sum);
        }
    }

    public void pay(Member member, long cents) {
        if (cents <= 0 || cents > balanceOf(member)) {
            throw new LibraryException("Payment must be between 1 and the balance");
        }
        balances.merge(member.id(), -cents, Long::sum);
    }

    public long balanceOf(Member member) {
        return balances.getOrDefault(member.id(), 0L);
    }

    public boolean isClear(Member member) {
        return balanceOf(member) == 0;
    }
}
