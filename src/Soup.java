import java.io.Serializable;
public class Soup extends Item implements Serializable {

    private String size;
    private boolean addSalt;
    private boolean addPepper;

    
    public static final String[] SIZES       = {"Small", "Medium", "Large"};
    public static final double[] SIZE_PRICES = {-0.30,    0.0,      0.30};

    

    public Soup() {}

    public Soup(String name, double price, int stock, boolean isAvailable, String size, boolean addSalt, boolean addPepper) {
        super(name, price, stock, isAvailable);
        this.size = size;
        this.addSalt = addSalt;
        this.addPepper = addPepper;
    }
    
 // copy object to be updated and passed to cart
    public Soup(Soup other) {
        super(other);
        this.size = other.size;
        this.addSalt = other.addSalt;
        this.addPepper = other.addPepper;
    }

    public Item copy() { 
    	return new Soup(this);
    	}
    
    public boolean getPepper() {
    	return addPepper; 
    	}
    
    public void setPepper(boolean pepper) {
    	this.addPepper = pepper;
    	}
    
    public boolean getSalt() {
    	return addSalt;
    	}
    
    public void setSalt(boolean salt) {
    	this.addSalt = salt; 
    	}
    
    public String getSize() {
    	return size; 
    	}
    
    public void setSize(String size) {
    	this.size = size; 
    	}
}