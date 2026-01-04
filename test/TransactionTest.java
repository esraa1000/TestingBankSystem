import main.Account;
import main.AccountState;
import main.Client;
import main.TransactionProcessor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class TransactionTest {

    @Test
    void testDepositValid(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertTrue(acc.deposit(1000));
        assertEquals(2000, acc.getBalance(), 1e-9);
    }

    @Test
    void testDepositNegativeAmount(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertFalse(acc.deposit(-1000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testDepositClosedState(){
        Account acc= new Account(1000,AccountState.CLOSED);
        assertFalse(acc.deposit(1000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testDepositSuspendedState(){
        Account acc= new Account(1000,AccountState.SUSPENDED);
        assertFalse(acc.deposit(1000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdrawValid(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertTrue(acc.withdraw(1000));
        assertEquals(0, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdrawNegativeAmount(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertFalse(acc.withdraw(-1000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdrawHigherThanBalance(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertFalse(acc.withdraw(2000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdrawClosedState(){
        Account acc= new Account(1000,AccountState.CLOSED);
        assertFalse(acc.withdraw(1000));
    }

    @Test
    void testWithdrawSuspendedState(){
        Account acc= new Account(1000,AccountState.SUSPENDED);
        assertFalse(acc.withdraw(1000));
        assertEquals(1000, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdraw_blockLowCredit(){
        Account acc= new Account(200,AccountState.VERIFIED);
        Client c= new Client(580);
        TransactionProcessor tp= new TransactionProcessor(acc,c);
        assertFalse(tp.processWithdrawal(acc,100.0));
        assertEquals(200, acc.getBalance(), 1e-9);
    }

    @Test
    void testWithdraw_allowHighCredit(){
        Account acc= new Account(200,AccountState.VERIFIED);
        Client c= new Client(700);
        TransactionProcessor tp= new TransactionProcessor(acc,c);
        assertTrue(tp.processWithdrawal(acc,100));
        assertEquals(100, acc.getBalance(), 1e-9);
    }

    @Test
    void testDeposit_blockLowCredit(){
        Account acc= new Account(200,AccountState.VERIFIED);
        Client c= new Client(580);
        TransactionProcessor tp= new TransactionProcessor(acc,c);
        assertFalse(tp.processDeposit(acc,100));
        assertEquals(200, acc.getBalance(), 1e-9);
    }
    @Test
    void testDeposit_allowHighCredit(){
        Account acc= new Account(200,AccountState.VERIFIED);
        Client c= new Client(600);
        TransactionProcessor tp= new TransactionProcessor(acc,c);
        assertTrue(tp.processDeposit(acc,100));
        assertEquals(300, acc.getBalance(), 1e-9);
    }


    //================ State Transition Tests =============================

    @Test
    void verifyFromUnverified(){
        Account acc= new Account(1000,AccountState.UNVERIFIED);
        assertTrue(acc.verify());
        assertEquals(AccountState.VERIFIED, acc.getState());
    }

    @Test
    void verifyFromVerified(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertFalse(acc.verify());
        assertEquals(AccountState.VERIFIED, acc.getState());
    }

    @Test
    void violateFromVerified(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertTrue(acc.violate());
        assertEquals(AccountState.SUSPENDED, acc.getState());
    }

    @Test
    void violateFromSuspended(){
        Account acc= new Account(1000,AccountState.SUSPENDED);
        assertFalse(acc.violate());
        assertEquals(AccountState.SUSPENDED, acc.getState());
    }

    @Test
    void appealFromSuspended(){
        Account acc= new Account(1000,AccountState.SUSPENDED);
        assertTrue(acc.appeal());
        assertEquals(AccountState.VERIFIED, acc.getState());
    }

    @Test
    void appealFromVerified(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertFalse(acc.appeal());
        assertEquals(AccountState.VERIFIED, acc.getState());
    }

    @Test
    void closeFromClosed(){
        Account acc= new Account(1000,AccountState.CLOSED);
        assertFalse(acc.close());
        assertEquals(AccountState.CLOSED, acc.getState());
    }

    @Test
    void closedFromVerified(){
        Account acc= new Account(1000,AccountState.VERIFIED);
        assertTrue(acc.close());
        assertEquals(AccountState.CLOSED, acc.getState());
    }

}
