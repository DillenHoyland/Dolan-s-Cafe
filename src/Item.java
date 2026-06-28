import javax.swing.*;
import java.util.ArrayList;
import java.io.Serializable;

public abstract class Item implements Serializable {

    private String name;
    private double price;
    private int stock;
    private boolean isAvailable;




    public Item(){};


    public Item(String name, double price, int stock, boolean isAvailable){
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.isAvailable = isAvailable;

    };

    public Item(String name, double price, boolean isAvailable){
        this.name = name;
        this.price = price;
        this.isAvailable = isAvailable;
    };

    public Item(Item other) {
        this.name = other.name;
        this.price = other.price;
        this.stock = other.stock;
        this.isAvailable = other.isAvailable;
    }

    public abstract Item copy();

    @Override
    public String toString() {
        return name;
    }

    private transient ArrayList<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    private void notifyObservers() {
        for (Observer observer : observers) {
            observer.itemUnavailable(this);
        }
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setStock(int stock) {
        this.stock = stock;
        if (this.stock <= 0) {
            setAvailable(false);
            notifyObservers();
        }
    }

    public int getStock() {
        return stock;
    }




}
