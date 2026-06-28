import static org.junit.Assert.*;
import org.junit.Test;

public class ReducedVATTest {

    @Test
    public void reducedVATApplied() {
        ReducedVAT vat = new ReducedVAT();
        assertEquals(2.625, vat.applyVAT(2.50), 0.001);
    }

    @Test
    public void reducedVATRejectsNegativeAmount() {
        ReducedVAT vat = new ReducedVAT();
        try {
            vat.applyVAT(-5.00);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            
        }
    }
}