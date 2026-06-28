import java.io.Serializable;
public class Coffee extends Item implements TakeAway, Serializable {

    private int shot;
    private int sugar;
    private String milk;
    private boolean isTakeAway;

    
    public static final String[] MILK_TYPES  = {"Regular", "Soya", "Oat", "Whole"};
    public static final double[] MILK_PRICES = {0.0,       0.30,   0.30,  0.10};

    public static final int MIN_SHOTS = 1;
    public static final int MAX_SHOTS = 3;
    public static final double[] SHOT_PRICES = {0.0, 0.0, 0.60, 1.00};
   
    
    public Coffee(String name, double price, int stock, boolean isAvailable, int shot, int sugar, String milk, boolean isTakeAway) {
        super(name, price, stock, isAvailable);
        this.milk = milk;
        this.shot = shot;
        this.sugar = sugar;
        this.isTakeAway = isTakeAway;
    }

    // copy object to be updated and passed to cart
    public Coffee(Coffee other) {
        super(other);
        this.shot = other.shot;
        this.sugar = other.sugar;
        this.milk = other.milk;
        this.isTakeAway = other.isTakeAway;
    }

    public Item copy() { 
    	return new Coffee(this); }

    public String toString() {
        return String.format("%s | Shots: %d | Sugar: %d | Milk: %s | Price: £%.2f | TakeAway: %s",
                getName(), shot, sugar, milk, getPrice(), isTakeAway);
    }

    public String getMilk() {
    	return milk; 
    	}
    
    public void setMilk(String milk) {
    	this.milk = milk; 
    	}
    
    public int getSugar() { 
    	return sugar;
    	}
   
    public void setSugar(int sugar) {
    	this.sugar = sugar; 
    	}
   
    public int getShot() {
    	return shot; 
    	}
    public void setShot(int shot) { 
    	this.shot = shot; 
    	}
    public boolean getIsTakeAway() {
    	return isTakeAway; 
    	}
    public void setTakeAway(boolean takeAway) { 
    	isTakeAway = takeAway; 
    	}
    public void canTakeAway() {
    	this.isTakeAway = true; 
    	}
}