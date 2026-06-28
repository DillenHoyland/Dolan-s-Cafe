import java.util.ArrayList;


public class Cart   {

    private ArrayList <Item> theCart = new ArrayList<Item>();

    public ArrayList<Item> getTheCart() {
        return theCart;
    }

    public void setTheCart(ArrayList<Item> theCart) {
        this.theCart = theCart;
    }

    public void addItem(Item item) {
        theCart.add(item);
    }
}
