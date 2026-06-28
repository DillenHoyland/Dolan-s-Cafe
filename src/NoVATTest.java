import static org.junit.Assert.*;
import org.junit.Test;

public class NoVATTest {

    @Test
    public void noVATReturnsOriginalAmount() {
        NoVAT vat = new NoVAT();
        assertEquals(2.50, vat.applyVAT(2.50), 0.001);
    }

    @Test
    public void noVATRejectsNegativeAmount() {
        NoVAT vat = new NoVAT();
        try {
            vat.applyVAT(-5.00);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
           
        }
    }
}