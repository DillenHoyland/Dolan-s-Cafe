import java.util.ArrayList;

public class UpdateCart implements Command {

    private Cart actualCart;
    private Item copiedObject;
    private Menu menu;
    private String itemName;

    public UpdateCart(Cart actualCart, Item copiedObject, Menu menu, String itemName) {
        this.actualCart = actualCart;
        this.copiedObject= copiedObject;
        this.menu = menu;
        this.itemName = itemName;
    }

    public void execute() {
        actualCart.addItem(copiedObject);
        menu.decrementStock(itemName);
    }

    public void undo() {
        ArrayList<Item> theCart = actualCart.getTheCart();
        if (!theCart.isEmpty()) {
            theCart.remove(theCart.size() - 1);
        }
        menu.incrementStock(itemName);
    }
}