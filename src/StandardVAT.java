public class StandardVAT implements VATStrategy {
    public double applyVAT(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        return amount * 1.20;
    }
}