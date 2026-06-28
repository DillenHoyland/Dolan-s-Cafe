public class NoVAT implements VATStrategy {
    public double applyVAT(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        return amount;
    }
}