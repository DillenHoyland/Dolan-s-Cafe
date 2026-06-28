import javax.swing.*;
import java.util.HashMap;
import java.io.*;

public class Menu implements Observer {

   
    public void itemUnavailable(Item item) {
        System.out.println("Manager to please add " + item.getName() + " to stock. It's out " );
    }

    private HashMap<String, Item> theMenu = new HashMap<>();
    private static Menu uniqueInstance;
    private final String FILE_NAME = "stock.ser";

    private Menu() {
        theMenu.put("Latte", new Coffee("Latte", 1.50, 5, true, 1, 1, "Reg", false));
        theMenu.put("Espresso", new Coffee("Espresso", 1.10, 5, true, 1, 1, "Reg", false));
        theMenu.put("Mocha", new Coffee("Mocha", 1.70, 5, true, 1, 1, "Reg", false));
        theMenu.put("Cappuccino", new Coffee("Cappuccino", 1.50, 5, true, 1, 1, "Reg", false));
        theMenu.put("Cortado", new Coffee("Cortado", 1.20, 5, true, 1, 1, "Reg", false));
        theMenu.put("Americano", new Coffee("Americano", 1.70, 5, true, 1, 1, "Reg", false));

        theMenu.put("BLT", new Sandwich("BLT", 3.30, 3, true, false, "Roll", false));
        theMenu.put("Chicken Salad", new Sandwich("Chicken Salad", 3.50, 3, true, false, "Roll", false));
        theMenu.put("Ploughmans", new Sandwich("Ploughmans", 2.70, 3, true, false, "Roll", false));
        theMenu.put("Egg Mayo", new Sandwich("Egg Mayo", 2.30, 3, true, false, "Roll", false));
        theMenu.put("Chicken & Sweetcorn", new Sandwich("Chicken & Sweetcorn", 3.30, 3, true, false, "Roll", false));
        theMenu.put("Cheese & Ham", new Sandwich("Cheese & Ham", 3.00, 3, true, false, "Roll", false));

        theMenu.put("Tomato", new Soup("Tomato", 3.00, 3, true, "Medium", false, false));
        theMenu.put("Chicken", new Soup("Chicken", 3.50, 3, true, "Medium", false, false));
        theMenu.put("Mushroom", new Soup("Mushroom", 2.80, 3, true, "Medium", false, false));
        theMenu.put("Leek & Potato", new Soup("Leek & Potato", 2.80, 3, true, "Medium", false, false));
        theMenu.put("Lentil", new Soup("Lentil", 2.50, 3, true, "Medium", false, false));
        theMenu.put("Vegetable", new Soup("Vegetable", 2.50, 3, true, "Medium", false, false));

        // load saved stock and override defaults if file exists
        deserialize();

        for (Item item : theMenu.values()) {
            item.addObserver(this);
        }
    }

    public static synchronized Menu getInstance() {
        if (uniqueInstance == null) {
            uniqueInstance = new Menu();
        }
        return uniqueInstance;
    }

    public HashMap<String, Item> getTheMenu() { 
    	return theMenu; 
    	}
    
    public void setTheMenu(HashMap<String, Item> theMenu)  { 
    	this.theMenu = theMenu; 
    	}

    // saves stock to file
    private void serialize() {
        try {
            FileOutputStream fos = new FileOutputStream(FILE_NAME);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(this.theMenu);
            oos.flush();
            oos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // loads stock from file
    private void deserialize() {
        try {
            FileInputStream fis = new FileInputStream(FILE_NAME);
            ObjectInputStream ois = new ObjectInputStream(fis);
            HashMap<String, Item> savedMenu = (HashMap<String, Item>) ois.readObject();
            fis.close();
            ois.close();

            // only restore stock and availability 
            for (String key : theMenu.keySet()) {
                if (savedMenu.containsKey(key)) {
                    theMenu.get(key).setStock(savedMenu.get(key).getStock());
                    theMenu.get(key).setAvailable(savedMenu.get(key).isAvailable());
                }
            }
        } catch (FileNotFoundException e) {
         
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

   
    public void decrementStock(String itemName) {
        Item item = theMenu.get(itemName);
        if (item != null) {
            item.setStock(item.getStock() - 1);
            serialize();
        }
    }

   
    public void incrementStock(String itemName) {
        Item item = theMenu.get(itemName);
        if (item != null) {
            item.setStock(item.getStock() + 1);
            item.setAvailable(true);
            serialize();
        }
    }

    
    public double[] calculateCoffeePrice(String name, int shots, String milk, int sugar) {
        Item item = theMenu.get(name);
        if (item == null) return new double[]{0.0, 0.0};

        double base = item.getPrice();

        if (shots == 2) base += 0.60;
        if (shots == 3) base += 1.00;

        if (milk.equals("Oat")) base += 0.30;
        if (milk.equals("Soya")) base += 0.30;
        if (milk.equals("Whole")) base += 0.10;

        VATStrategy vat;
        if (milk.equals("Oat") || milk.equals("Soya") || sugar > 0) {
            vat = new StandardVAT();
        } else {
            vat = new ReducedVAT();
        }

        double vatAmount = vat.applyVAT(base) - base;
        return new double[]{base, vatAmount};
    }

    
    public double[] calculateSandwichPrice(String name, String breadType, boolean doubleFilling) {
        Item item = theMenu.get(name);
        if (item == null) return new double[]{0.0, 0.0};

        double base = item.getPrice();

        if (breadType.equals("Rye") || breadType.equals("Baguette")) base += 0.20;
        if (doubleFilling) base += 1.00;

        VATStrategy vat = new NoVAT();
        double vatAmount = vat.applyVAT(base) - base;
        return new double[]{base, vatAmount};
    }

    
    public double[] calculateSoupPrice(String name, String size) {
        Item item = theMenu.get(name);
        if (item == null) return new double[]{0.0, 0.0};

        double base = item.getPrice();

        if (size.equals("Small")) base -= 0.30;
        if (size.equals("Large")) base += 0.30;

        VATStrategy vat = new ReducedVAT();
        double vatAmount = vat.applyVAT(base) - base;
        return new double[]{base, vatAmount};
    }
    
    public Coffee buildCoffee(String name, int shots, String milk, int sugar, boolean takeaway) {
        Coffee coffee = (Coffee) theMenu.get(name).copy();
        coffee.setShot(shots);
        coffee.setMilk(milk);
        coffee.setSugar(sugar);
        coffee.setTakeAway(takeaway);

        double base = coffee.getPrice();
        if (shots == 2) base += 0.60;
        if (shots == 3) base += 1.00;
        if (milk.equals("Oat")) base += 0.30;
        if (milk.equals("Soya")) base += 0.30;
        if (milk.equals("Whole")) base += 0.10;

        VATStrategy vat;
        if (milk.equals("Oat") || milk.equals("Soya") || sugar > 0) {
            vat = new StandardVAT();
        } else {
            vat = new ReducedVAT();
        }

        coffee.setPrice(vat.applyVAT(base));
        return coffee;
    }

    
    public Sandwich buildSandwich(String name, String breadType, boolean doubleFilling, boolean takeaway) {
        Sandwich sandwich = (Sandwich) theMenu.get(name).copy();
        sandwich.setBreadType(breadType);
        sandwich.setDoubleFilling(doubleFilling);
        sandwich.setTakeAway(takeaway);

        double base = sandwich.getPrice();
        if (breadType.equals("Rye") || breadType.equals("Baguette")) base += 0.20;
        if (doubleFilling) base += 1.00;

        VATStrategy vat = new NoVAT();
        sandwich.setPrice(vat.applyVAT(base));
        return sandwich;
    }

    
    public Soup buildSoup(String name, String size, boolean salt, boolean pepper) {
        Soup soup = (Soup) theMenu.get(name).copy();
        soup.setSize(size);
        soup.setSalt(salt);
        soup.setPepper(pepper);

        double base = soup.getPrice();
        if (size.equals("Small")) base -= 0.30;
        if (size.equals("Large")) base += 0.30;

        VATStrategy vat = new ReducedVAT();
        soup.setPrice(vat.applyVAT(base));
        return soup;
    }
}