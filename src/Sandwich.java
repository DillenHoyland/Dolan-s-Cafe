import java.io.Serializable;
public class Sandwich extends Item implements TakeAway, Serializable {

    private String breadType;
    private boolean isTakeAway;
    private boolean doubleFilling;

    
    public static final String[] BREAD_TYPES  = {"Wholegrain", "Sourdough", "Rye", "Baguette"};
    public static final double[] BREAD_PRICES = {0.0,          0.0,         0.20,  0.20};
    public static final double DOUBLE_FILLING_PRICE = 1.00;


    public Sandwich(String name, double price, int stock, boolean isAvailable, boolean isTakeAway, String breadType, boolean doubleFilling) {
        super(name, price, stock, isAvailable);
        this.breadType = breadType;
        this.isTakeAway = isTakeAway;
        this.doubleFilling = doubleFilling;
    }

 // copy object to be updated and passed to cart
    public Sandwich(Sandwich other) {
        super(other);
        this.breadType = other.breadType;
        this.isTakeAway = other.isTakeAway;
        this.doubleFilling = other.doubleFilling;
    }

    public Item copy() { 
    	return new Sandwich(this); 
    	}
    
    public String getBreadType() {
    	return breadType; 
    	}
    
    
    public void setBreadType(String breadType) { 
    	this.breadType = breadType; 
    	}
    
    
    public boolean isDoubleFilling() { 
    	return doubleFilling;
    	}
    
    
    public void setDoubleFilling(boolean doubleFilling) {
    	this.doubleFilling = doubleFilling;
    	}
    
    
    public boolean isTakeAway() { 
    	return isTakeAway; 
    	}
    
    public void setTakeAway(boolean takeAway) { 
    	isTakeAway = takeAway; 
    	}
   
    public void canTakeAway(){ 
    	this.isTakeAway = true; 
    }
}