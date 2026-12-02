package com.example.banking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AccountServiceTest {

    @Test
    void testInitialBalance() {
        AccountService account = new AccountService("ACC-1", 100.0, 50.0);
        assertEquals(100.0, account.getBalance());
        assertTrue(account.isActive());
    }
}
