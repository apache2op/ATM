package prog.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void hashIsNotPlainTextAndVerifiesCorrectPin() {
        String hash = PasswordUtil.hash("1234");
        assertNotEquals("1234", hash);
        assertTrue(PasswordUtil.verify("1234", hash));
        assertFalse(PasswordUtil.verify("9999", hash));
    }

    @Test
    void verifyHandlesMissingOrInvalidHash() {
        assertFalse(PasswordUtil.verify("1234", null));
        assertFalse(PasswordUtil.verify(null, PasswordUtil.hash("1234")));
        assertFalse(PasswordUtil.verify("1234", "not-a-bcrypt-hash"));
    }

    @Test
    void hashUsesRandomSaltSoSamePinHasDifferentHashes() {
        String firstHash = PasswordUtil.hash("1234");
        String secondHash = PasswordUtil.hash("1234");
        assertNotEquals(firstHash, secondHash);
        assertTrue(PasswordUtil.verify("1234", firstHash));
        assertTrue(PasswordUtil.verify("1234", secondHash));
    }
}
