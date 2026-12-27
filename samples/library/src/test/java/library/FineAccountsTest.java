package library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FineAccountsTest {

    private final FineAccounts accounts = new FineAccounts();

    @Test
    void addsCharges() {
        accounts.charge(Fixtures.student(), 100);
        accounts.charge(Fixtures.student(), 50);
        assertEquals(150, accounts.balanceOf(Fixtures.student()));
        assertFalse(accounts.isClear(Fixtures.student()));
    }

    @Test
    void paymentClearsBalance() {
        accounts.charge(Fixtures.student(), 100);
        accounts.pay(Fixtures.student(), 100);
        assertTrue(accounts.isClear(Fixtures.student()));
    }

    @Test
    void rejectsOverpayment() {
        assertThrows(LibraryException.class, () -> accounts.pay(Fixtures.student(), 1));
    }
}
