import static org.junit.Assert.*;
import org.junit.Test;

public class StandardVATTest {

    @Test
    public void standardVATApplied() {
        StandardVAT vat = new StandardVAT();
        assertEquals(3.00, vat.applyVAT(2.50), 0.001);
    }

    @Test
    public void standardVATRejectsNegativeAmount() {
        StandardVAT vat = new StandardVAT();
        try {
            vat.applyVAT(-5.00);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            
        }
    }
}