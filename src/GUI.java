import java.awt.EventQueue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Font;
import javax.swing.SwingConstants;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultComboBoxModel;
import java.awt.Color;
import javax.swing.SpinnerNumberModel;

public class GUI extends JFrame implements Observer {

    public void itemUnavailable(Item item) {
        checkStockAvailability();

        if (lastSelectedCoffee != null &&
            getSelectedCoffeeName().equals(item.getName())) {
            buttonGroup_1.clearSelection();
            lastSelectedCoffee = null;
            resetPriceLabels();
        }
        if (lastSelectedSandwich != null &&
            getSelectedSandwichName().equals(item.getName())) {
            buttonGroup_2.clearSelection();
            lastSelectedSandwich = null;
            resetPriceLabels();
        }
        if (lastSelectedSoup != null &&
            getSelectedSoupName().equals(item.getName())) {
            buttonGroup_3.clearSelection();
            lastSelectedSoup = null;
            resetPriceLabels();
        }
    }

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private final ButtonGroup buttonGroup   = new ButtonGroup();
    private final ButtonGroup buttonGroup_1 = new ButtonGroup();
    private final ButtonGroup buttonGroup_2 = new ButtonGroup();
    private final ButtonGroup buttonGroup_3 = new ButtonGroup();
    private final JButton btnUndo;

    // coffee extras
    private JSpinner spinner;
    private JSpinner spinner_1;
    private JLabel lblShotPrice;
    private JComboBox comboBox;
    private JLabel lblMilk;

    // sandwhich extras
    private JCheckBox chkDoubleMeat;
    private JComboBox comboBoxBread;

    // soup extras
    private JComboBox comboBoxSize;
    private JCheckBox chkSalt;
    private JCheckBox chkPepper;

    // totals and cart stuff
    private JLabel priceLabel;
    private JLabel subtotalLabel;
    private JLabel vatLabel;
    private JTextArea cartDisplay;
    private JLabel totalLabel;
    private JButton btnPlaceOrder;
    private JButton btnAddToCart;

    
    private JRadioButton rdbtnSitIn;
    private JRadioButton rdbtnTakeaway;

    // coffees
    private JRadioButton rdbtnEspresso;
    private JRadioButton rdbtnLatte;
    private JRadioButton rdbtnCappuccino;
    private JRadioButton rdbtnAmericano;
    private JRadioButton rdbtnMocha;
    private JRadioButton rdbtnFlatWhite;

    // sandwiches
    private JRadioButton rdbtnBLT;
    private JRadioButton rdbtnChickenSalad;
    private JRadioButton rdbtnPloughmans;
    private JRadioButton rdbtnEggMayo;
    private JRadioButton rdbtnPeanutButterBanana;
    private JRadioButton rdbtnCheeseHam;

    // soups
    private JRadioButton rdbtnTomato;
    private JRadioButton rdbtnChickenSoup;
    private JRadioButton rdbtnMushroom;
    private JRadioButton rdbtnLeekPotato;
    private JRadioButton rdbtnLentil;
    private JRadioButton rdbtnVegetable;

    
    private JRadioButton lastSelectedCoffee = null;
    private JRadioButton lastSelectedSandwich = null;
    private JRadioButton lastSelectedSoup = null;

    // fonts - come back to this
    private static final Font FONT_TITLE = new Font("Marker Felt", Font.PLAIN, 24);
    private static final Font FONT_SECTION = new Font("Marker Felt", Font.BOLD, 16);
    private static final Font FONT_DINE  = new Font("Marker Felt", Font.PLAIN, 18);
    private static final Font FONT_ITEM  = new Font("Lucida Grande", Font.BOLD | Font.ITALIC, 10);
    private static final Font FONT_PRICE = new Font("Marker Felt", Font.PLAIN, 14);
    private static final Font FONT_PRICE_BOLD = new Font("Marker Felt", Font.BOLD, 14);

    // 
    Menu menu     = Menu.getInstance();
    Cart theCart  = new Cart();
    CommandManager commandManager = new CommandManager();

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    GUI frame = new GUI();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // label builders
    private String itemLabel(String displayName, String menuKey) {
        Item item = menu.getTheMenu().get(menuKey);
        String price = String.format("\u00a3%.2f", item.getPrice());
        if (!item.isAvailable()) {
            return displayName + " - " + price + " SOLD OUT!";
        }
        return displayName + " - " + price;
    }

    
    private String[] buildBreadLabels() {
        String[] labels = new String[Sandwich.BREAD_TYPES.length];
        for (int i = 0; i < Sandwich.BREAD_TYPES.length; i++) {
            double surcharge = Sandwich.BREAD_PRICES[i];
            if (surcharge > 0) {
                labels[i] = Sandwich.BREAD_TYPES[i] + " +" + (int)(surcharge * 100) + "p";
            } else {
                labels[i] = Sandwich.BREAD_TYPES[i];
            }
        }
        return labels;
    }

    
    private String[] buildSizeLabels() {
        String[] labels = new String[Soup.SIZES.length];
        for (int i = 0; i < Soup.SIZES.length; i++) {
            double surcharge = Soup.SIZE_PRICES[i];
            if (surcharge < 0) {
                labels[i] = Soup.SIZES[i] + " " + (int)(surcharge * 100) + "p";
            } else if (surcharge > 0) {
                labels[i] = Soup.SIZES[i] + " +" + (int)(surcharge * 100) + "p";
            } else {
                labels[i] = Soup.SIZES[i];
            }
        }
        return labels;
    }

    // 
    private String[] buildMilkLabels() {
        String[] labels = new String[Coffee.MILK_TYPES.length];
        for (int i = 0; i < Coffee.MILK_TYPES.length; i++) {
            double surcharge = Coffee.MILK_PRICES[i];
            if (surcharge > 0) {
                labels[i] = Coffee.MILK_TYPES[i] + " +" + (int)(surcharge * 100) + "p";
            } else {
                labels[i] = Coffee.MILK_TYPES[i];
            }
        }
        return labels;
    }

    
    private String getBreadClean() {
        String bread = (String) comboBoxBread.getSelectedItem();
        for (String type : Sandwich.BREAD_TYPES) {
            if (bread.startsWith(type)) return type;
        }
        return bread;
    }

    
    private String getSizeClean() {
        String size = (String) comboBoxSize.getSelectedItem();
        for (String s : Soup.SIZES) {
            if (size.startsWith(s)) return s;
        }
        return size;
    }

   
    private String getMilkClean() {
        String milk = (String) comboBox.getSelectedItem();
        for (String type : Coffee.MILK_TYPES) {
            if (milk.startsWith(type)) return type;
        }
        return milk;
    }

 
    private void updateShotPriceLabel() {
        int shots = (int) spinner_1.getValue();
        double surcharge = Coffee.SHOT_PRICES[shots];
        if (surcharge > 0) {
            if (surcharge >= 1.0) {
                lblShotPrice.setText("+\u00a3" + String.format("%.2f", surcharge));
            } else {
                lblShotPrice.setText("+" + (int)(surcharge * 100) + "p");
            }
        } else {
            lblShotPrice.setText("");
        }
    }

  
    private void updateMilkAvailability() {
        String name = getSelectedCoffeeName();
        boolean milkEnabled = !name.equals("Espresso") && !name.equals("Americano");
        comboBox.setEnabled(milkEnabled);
        lblMilk.setEnabled(milkEnabled);
        if (!milkEnabled) comboBox.setSelectedIndex(0);
    }

    public GUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1060, 900);
        contentPane = new JPanel();
        contentPane.setForeground(new Color(0, 0, 0));
        contentPane.setLayout(null);
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        for (Item item : menu.getTheMenu().values()) {
            item.addObserver(this);
        }

        // sections and titles
        JLabel lblTitle = new JLabel("Dolan's Cafe");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setBounds(423, 6, 203, 40);
        contentPane.add(lblTitle);

        
        JLabel lblCoffeeTitle = new JLabel("Coffee");
        lblCoffeeTitle.setFont(FONT_SECTION);
        lblCoffeeTitle.setBounds(66, 152, 100, 29);
        contentPane.add(lblCoffeeTitle);

        JLabel lblSandwichTitle = new JLabel("Sandwiches");
        lblSandwichTitle.setFont(FONT_SECTION);
        lblSandwichTitle.setBounds(492, 152, 120, 29);
        contentPane.add(lblSandwichTitle);

        JLabel lblSoupTitle = new JLabel("Soup");
        lblSoupTitle.setFont(FONT_SECTION);
        lblSoupTitle.setBounds(913, 152, 100, 29);
        contentPane.add(lblSoupTitle);

        
        rdbtnSitIn = new JRadioButton("Sit in");
        rdbtnSitIn.setFont(FONT_DINE);
        rdbtnSitIn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                toggleAll(true);
                toggleSoup(true);
                checkStockAvailability();
                updatePrice();
            }
        });
        buttonGroup.add(rdbtnSitIn);
        rdbtnSitIn.setBounds(402, 83, 141, 23);
        contentPane.add(rdbtnSitIn);

        rdbtnTakeaway = new JRadioButton("Takeaway");
        rdbtnTakeaway.setFont(FONT_DINE);
        rdbtnTakeaway.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                toggleAll(true);
                toggleSoup(false);
                checkStockAvailability();
                updatePrice();
            }
        });
        buttonGroup.add(rdbtnTakeaway);
        rdbtnTakeaway.setBounds(575, 83, 141, 23);
        contentPane.add(rdbtnTakeaway);

        // coffee buttons
        rdbtnEspresso = new JRadioButton(itemLabel("Espresso", "Espresso"));
        rdbtnEspresso.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnEspresso);
        rdbtnEspresso.setBounds(33, 204, 200, 23);
        rdbtnEspresso.addActionListener(e -> handleCoffeeToggle(rdbtnEspresso));
        contentPane.add(rdbtnEspresso);

        rdbtnLatte = new JRadioButton(itemLabel("Latte", "Latte"));
        rdbtnLatte.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnLatte);
        rdbtnLatte.setBounds(33, 239, 200, 23);
        rdbtnLatte.addActionListener(e -> handleCoffeeToggle(rdbtnLatte));
        contentPane.add(rdbtnLatte);

        rdbtnCappuccino = new JRadioButton(itemLabel("Cappuccino", "Cappuccino"));
        rdbtnCappuccino.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnCappuccino);
        rdbtnCappuccino.setBounds(33, 274, 200, 23);
        rdbtnCappuccino.addActionListener(e -> handleCoffeeToggle(rdbtnCappuccino));
        contentPane.add(rdbtnCappuccino);

        rdbtnAmericano = new JRadioButton(itemLabel("Americano", "Americano"));
        rdbtnAmericano.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnAmericano);
        rdbtnAmericano.setBounds(33, 306, 200, 23);
        rdbtnAmericano.addActionListener(e -> handleCoffeeToggle(rdbtnAmericano));
        contentPane.add(rdbtnAmericano);

        rdbtnMocha = new JRadioButton(itemLabel("Mocha", "Mocha"));
        rdbtnMocha.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnMocha);
        rdbtnMocha.setBounds(33, 341, 200, 23);
        rdbtnMocha.addActionListener(e -> handleCoffeeToggle(rdbtnMocha));
        contentPane.add(rdbtnMocha);

        rdbtnFlatWhite = new JRadioButton(itemLabel("Cortado", "Cortado"));
        rdbtnFlatWhite.setFont(FONT_ITEM);
        buttonGroup_1.add(rdbtnFlatWhite);
        rdbtnFlatWhite.setBounds(33, 376, 200, 23);
        rdbtnFlatWhite.addActionListener(e -> handleCoffeeToggle(rdbtnFlatWhite));
        contentPane.add(rdbtnFlatWhite);

        // sandwich buttons
        rdbtnBLT = new JRadioButton(itemLabel("BLT", "BLT"));
        rdbtnBLT.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnBLT);
        rdbtnBLT.setBounds(473, 204, 220, 23);
        rdbtnBLT.addActionListener(e -> handleSandwichToggle(rdbtnBLT));
        contentPane.add(rdbtnBLT);

        rdbtnChickenSalad = new JRadioButton(itemLabel("Chicken Salad", "Chicken Salad"));
        rdbtnChickenSalad.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnChickenSalad);
        rdbtnChickenSalad.setBounds(473, 239, 220, 23);
        rdbtnChickenSalad.addActionListener(e -> handleSandwichToggle(rdbtnChickenSalad));
        contentPane.add(rdbtnChickenSalad);

        rdbtnPloughmans = new JRadioButton(itemLabel("Ploughmans", "Ploughmans"));
        rdbtnPloughmans.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnPloughmans);
        rdbtnPloughmans.setBounds(473, 274, 220, 23);
        rdbtnPloughmans.addActionListener(e -> handleSandwichToggle(rdbtnPloughmans));
        contentPane.add(rdbtnPloughmans);

        rdbtnEggMayo = new JRadioButton(itemLabel("Egg Mayo", "Egg Mayo"));
        rdbtnEggMayo.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnEggMayo);
        rdbtnEggMayo.setBounds(473, 306, 220, 23);
        rdbtnEggMayo.addActionListener(e -> handleSandwichToggle(rdbtnEggMayo));
        contentPane.add(rdbtnEggMayo);

        rdbtnPeanutButterBanana = new JRadioButton(itemLabel("Chicken & Sweetcorn", "Chicken & Sweetcorn"));
        rdbtnPeanutButterBanana.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnPeanutButterBanana);
        rdbtnPeanutButterBanana.setBounds(473, 341, 220, 23);
        rdbtnPeanutButterBanana.addActionListener(e -> handleSandwichToggle(rdbtnPeanutButterBanana));
        contentPane.add(rdbtnPeanutButterBanana);

        rdbtnCheeseHam = new JRadioButton(itemLabel("Cheese & Ham", "Cheese & Ham"));
        rdbtnCheeseHam.setFont(FONT_ITEM);
        buttonGroup_2.add(rdbtnCheeseHam);
        rdbtnCheeseHam.setBounds(473, 376, 220, 23);
        rdbtnCheeseHam.addActionListener(e -> handleSandwichToggle(rdbtnCheeseHam));
        contentPane.add(rdbtnCheeseHam);

        // sand extras
        JLabel lblBread = new JLabel("Bread Type:");
        lblBread.setFont(FONT_ITEM);
        lblBread.setBounds(423, 445, 80, 23);
        contentPane.add(lblBread);

        comboBoxBread = new JComboBox();
        comboBoxBread.setModel(new DefaultComboBoxModel(buildBreadLabels()));
        comboBoxBread.setFont(FONT_ITEM);
        comboBoxBread.setSelectedIndex(0);
        comboBoxBread.setBounds(492, 444, 130, 26);
        comboBoxBread.addActionListener(e -> updatePrice());
        contentPane.add(comboBoxBread);

        chkDoubleMeat = new JCheckBox("Double Filling + \u00a3" + String.format("%.2f", Sandwich.DOUBLE_FILLING_PRICE));
        chkDoubleMeat.setFont(FONT_ITEM);
        chkDoubleMeat.setBounds(477, 500, 180, 23);
        chkDoubleMeat.addActionListener(e -> updatePrice());
        contentPane.add(chkDoubleMeat);

        // soup buttons
        rdbtnTomato = new JRadioButton(itemLabel("Tomato", "Tomato"));
        rdbtnTomato.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnTomato);
        rdbtnTomato.setBounds(880, 204, 200, 23);
        rdbtnTomato.addActionListener(e -> handleSoupToggle(rdbtnTomato));
        contentPane.add(rdbtnTomato);

        rdbtnChickenSoup = new JRadioButton(itemLabel("Chicken", "Chicken"));
        rdbtnChickenSoup.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnChickenSoup);
        rdbtnChickenSoup.setBounds(880, 239, 200, 23);
        rdbtnChickenSoup.addActionListener(e -> handleSoupToggle(rdbtnChickenSoup));
        contentPane.add(rdbtnChickenSoup);

        rdbtnMushroom = new JRadioButton(itemLabel("Mushroom", "Mushroom"));
        rdbtnMushroom.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnMushroom);
        rdbtnMushroom.setBounds(880, 274, 200, 23);
        rdbtnMushroom.addActionListener(e -> handleSoupToggle(rdbtnMushroom));
        contentPane.add(rdbtnMushroom);

        rdbtnLeekPotato = new JRadioButton(itemLabel("Leek & Potato", "Leek & Potato"));
        rdbtnLeekPotato.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnLeekPotato);
        rdbtnLeekPotato.setBounds(880, 306, 200, 23);
        rdbtnLeekPotato.addActionListener(e -> handleSoupToggle(rdbtnLeekPotato));
        contentPane.add(rdbtnLeekPotato);

        rdbtnLentil = new JRadioButton(itemLabel("Lentil", "Lentil"));
        rdbtnLentil.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnLentil);
        rdbtnLentil.setBounds(880, 341, 200, 23);
        rdbtnLentil.addActionListener(e -> handleSoupToggle(rdbtnLentil));
        contentPane.add(rdbtnLentil);

        rdbtnVegetable = new JRadioButton(itemLabel("Vegetable", "Vegetable"));
        rdbtnVegetable.setFont(FONT_ITEM);
        buttonGroup_3.add(rdbtnVegetable);
        rdbtnVegetable.setBounds(880, 376, 200, 23);
        rdbtnVegetable.addActionListener(e -> handleSoupToggle(rdbtnVegetable));
        contentPane.add(rdbtnVegetable);

        // soup extras
        JLabel lblSize = new JLabel("Size:");
        lblSize.setFont(FONT_ITEM);
        lblSize.setBounds(880, 445, 40, 23);
        contentPane.add(lblSize);

        comboBoxSize = new JComboBox();
        comboBoxSize.setModel(new DefaultComboBoxModel(buildSizeLabels()));
        comboBoxSize.setFont(FONT_ITEM);
        comboBoxSize.setSelectedIndex(1);
        comboBoxSize.setBounds(919, 444, 120, 26);
        comboBoxSize.addActionListener(e -> updatePrice());
        contentPane.add(comboBoxSize);

        chkSalt = new JCheckBox("Add Salt");
        chkSalt.setFont(FONT_ITEM);
        chkSalt.setBounds(880, 480, 100, 23);
        contentPane.add(chkSalt);

        chkPepper = new JCheckBox("Add Pepper");
        chkPepper.setFont(FONT_ITEM);
        chkPepper.setBounds(880, 515, 110, 23);
        contentPane.add(chkPepper);

        // coffee extras
        JLabel lblSugar = new JLabel("How Many Sugars?");
        lblSugar.setFont(FONT_ITEM);
        lblSugar.setBounds(54, 456, 130, 26);
        contentPane.add(lblSugar);

        spinner = new JSpinner();
        spinner.setModel(new SpinnerNumberModel(0, 0, 5, 1));
        spinner.setFont(FONT_ITEM);
        spinner.setBounds(180, 457, 34, 26);
        spinner.addChangeListener(e -> updatePrice());
        contentPane.add(spinner);

        JLabel lblShots = new JLabel("How Many Shots?");
        lblShots.setFont(FONT_ITEM);
        lblShots.setBounds(54, 418, 130, 26);
        contentPane.add(lblShots);

        spinner_1 = new JSpinner();
        spinner_1.setModel(new SpinnerNumberModel(
            Coffee.MIN_SHOTS, Coffee.MIN_SHOTS, Coffee.MAX_SHOTS, 1));
        spinner_1.setFont(FONT_ITEM);
        spinner_1.setBounds(180, 418, 34, 26);
        spinner_1.addChangeListener(e -> {
            updatePrice();
            updateShotPriceLabel();
        });
        contentPane.add(spinner_1);

        // shot price
        lblShotPrice = new JLabel("");
        lblShotPrice.setFont(FONT_ITEM);
        lblShotPrice.setBounds(218, 418, 60, 26);
        contentPane.add(lblShotPrice);

        lblMilk = new JLabel("Which Milk?");
        lblMilk.setFont(FONT_ITEM);
        lblMilk.setBounds(54, 499, 130, 26);
        contentPane.add(lblMilk);

        // milk dropsdwon
        comboBox = new JComboBox();
        comboBox.setModel(new DefaultComboBoxModel(buildMilkLabels()));
        comboBox.setFont(FONT_ITEM);
        comboBox.setSelectedIndex(0);
        comboBox.setBounds(180, 500, 145, 27);
        comboBox.addActionListener(e -> updatePrice());
        contentPane.add(comboBox);

        // price breakdown
        subtotalLabel = new JLabel("Subtotal: \u00a30.00");
        subtotalLabel.setFont(FONT_PRICE);
        subtotalLabel.setBounds(250, 628, 250, 25);
        contentPane.add(subtotalLabel);

        vatLabel = new JLabel("VAT: \u00a30.00");
        vatLabel.setFont(FONT_PRICE);
        vatLabel.setBounds(253, 664, 250, 25);
        contentPane.add(vatLabel);

        priceLabel = new JLabel("Item Total: \u00a30.00");
        priceLabel.setFont(FONT_PRICE_BOLD);
        priceLabel.setBounds(250, 701, 250, 25);
        contentPane.add(priceLabel);

        // add/remove to cart buttons
        btnAddToCart = new JButton("Add Item");
        btnAddToCart.setFont(FONT_ITEM);
        btnAddToCart.setBounds(242, 739, 117, 29);
        btnAddToCart.addActionListener(e -> addToCart());
        contentPane.add(btnAddToCart);

        btnUndo = new JButton("Remove Item");
        btnUndo.setFont(FONT_ITEM);
        btnUndo.setBounds(242, 771, 117, 29);
        btnUndo.setEnabled(false);
        btnUndo.addActionListener(e -> {
            commandManager.undo();
            updateCart();
            checkStockAvailability();
            btnUndo.setEnabled(commandManager.hasHistory());
        });
        contentPane.add(btnUndo);

        cartDisplay = new JTextArea();
        cartDisplay.setBounds(418, 628, 263, 192);
        cartDisplay.setEditable(false);
        cartDisplay.setFont(new Font("Monospaced", Font.PLAIN, 12));
        contentPane.add(cartDisplay);

        totalLabel = new JLabel("Order Total: \u00a30.00");
        totalLabel.setFont(FONT_PRICE_BOLD);
        totalLabel.setBounds(487, 589, 250, 25);
        contentPane.add(totalLabel);

        btnPlaceOrder = new JButton("Place Order");
        btnPlaceOrder.setFont(FONT_PRICE);
        btnPlaceOrder.setBounds(473, 831, 150, 35);
        btnPlaceOrder.addActionListener(e -> placeOrder());
        contentPane.add(btnPlaceOrder);

        
        toggleAll(false);
        toggleSoup(false);
        updateShotPriceLabel();
    }

    // 
    private void updateRadioButton(JRadioButton btn, String displayName, String menuKey) {
        btn.setText(itemLabel(displayName, menuKey));
        btn.setEnabled(menu.getTheMenu().get(menuKey).isAvailable());
    }

    // check stock
    private void checkStockAvailability() {
        updateRadioButton(rdbtnEspresso, "Espresso", "Espresso");
        updateRadioButton(rdbtnLatte, "Latte", "Latte");
        updateRadioButton(rdbtnCappuccino, "Cappuccino", "Cappuccino");
        updateRadioButton(rdbtnAmericano, "Americano", "Americano");
        updateRadioButton(rdbtnMocha, "Mocha", "Mocha");
        updateRadioButton(rdbtnFlatWhite, "Cortado", "Cortado");
        updateRadioButton(rdbtnBLT, "BLT", "BLT");
        updateRadioButton(rdbtnChickenSalad, "Chicken Salad", "Chicken Salad");
        updateRadioButton(rdbtnPloughmans, "Ploughmans", "Ploughmans");
        updateRadioButton(rdbtnEggMayo, "Egg Mayo", "Egg Mayo");
        updateRadioButton(rdbtnPeanutButterBanana, "Chicken & Sweetcorn", "Chicken & Sweetcorn");
        updateRadioButton(rdbtnCheeseHam, "Cheese & Ham", "Cheese & Ham");

        if (rdbtnSitIn.isSelected()) {
            updateRadioButton(rdbtnTomato, "Tomato", "Tomato");
            updateRadioButton(rdbtnChickenSoup, "Chicken", "Chicken");
            updateRadioButton(rdbtnMushroom, "Mushroom", "Mushroom");
            updateRadioButton(rdbtnLeekPotato, "Leek & Potato", "Leek & Potato");
            updateRadioButton(rdbtnLentil, "Lentil", "Lentil");
            updateRadioButton(rdbtnVegetable, "Vegetable", "Vegetable");
        }
    }

    // coffee handler
    private void handleCoffeeToggle(JRadioButton clicked) {
        buttonGroup_2.clearSelection();
        buttonGroup_3.clearSelection();
        lastSelectedSandwich = null;
        lastSelectedSoup = null;

        if (clicked == lastSelectedCoffee) {
            buttonGroup_1.clearSelection();
            lastSelectedCoffee = null;
            resetPriceLabels();
        } else {
            lastSelectedCoffee = clicked;
            updatePrice();
        }
        updateMilkAvailability();
    }

    // sandwich handler
    private void handleSandwichToggle(JRadioButton clicked) {
        buttonGroup_1.clearSelection();
        buttonGroup_3.clearSelection();
        lastSelectedCoffee = null;
        lastSelectedSoup = null;

        if (clicked == lastSelectedSandwich) {
            buttonGroup_2.clearSelection();
            lastSelectedSandwich = null;
            resetPriceLabels();
        } else {
            lastSelectedSandwich = clicked;
            updatePrice();
        }
    }

    // soup handler
    private void handleSoupToggle(JRadioButton clicked) {
        buttonGroup_1.clearSelection();
        buttonGroup_2.clearSelection();
        lastSelectedCoffee = null;
        lastSelectedSandwich = null;

        if (clicked == lastSelectedSoup) {
            buttonGroup_3.clearSelection();
            lastSelectedSoup = null;
            resetPriceLabels();
        } else {
            lastSelectedSoup = clicked;
            updatePrice();
        }
    }

    
    private void resetPriceLabels() {
        subtotalLabel.setText("Subtotal: \u00a30.00");
        vatLabel.setText("VAT: \u00a30.00");
        priceLabel.setText("Item Total: \u00a30.00");
    }

   
    private void toggleAll(boolean enabled) {
        btnAddToCart.setEnabled(enabled);
        spinner.setEnabled(enabled);
        spinner_1.setEnabled(enabled);
        chkDoubleMeat.setEnabled(enabled);
        comboBoxBread.setEnabled(enabled);

        if (enabled) {
            rdbtnEspresso.setEnabled(menu.getTheMenu().get("Espresso").isAvailable());
            rdbtnLatte.setEnabled(menu.getTheMenu().get("Latte").isAvailable());
            rdbtnCappuccino.setEnabled(menu.getTheMenu().get("Cappuccino").isAvailable());
            rdbtnAmericano.setEnabled(menu.getTheMenu().get("Americano").isAvailable());
            rdbtnMocha.setEnabled(menu.getTheMenu().get("Mocha").isAvailable());
            rdbtnFlatWhite.setEnabled(menu.getTheMenu().get("Cortado").isAvailable());
            rdbtnBLT.setEnabled(menu.getTheMenu().get("BLT").isAvailable());
            rdbtnChickenSalad.setEnabled(menu.getTheMenu().get("Chicken Salad").isAvailable());
            rdbtnPloughmans.setEnabled(menu.getTheMenu().get("Ploughmans").isAvailable());
            rdbtnEggMayo.setEnabled(menu.getTheMenu().get("Egg Mayo").isAvailable());
            rdbtnPeanutButterBanana.setEnabled(menu.getTheMenu().get("Chicken & Sweetcorn").isAvailable());
            rdbtnCheeseHam.setEnabled(menu.getTheMenu().get("Cheese & Ham").isAvailable());
            updateMilkAvailability();
        } else {
            rdbtnEspresso.setEnabled(false);
            rdbtnLatte.setEnabled(false);
            rdbtnCappuccino.setEnabled(false);
            rdbtnAmericano.setEnabled(false);
            rdbtnMocha.setEnabled(false);
            rdbtnFlatWhite.setEnabled(false);
            rdbtnBLT.setEnabled(false);
            rdbtnChickenSalad.setEnabled(false);
            rdbtnPloughmans.setEnabled(false);
            rdbtnEggMayo.setEnabled(false);
            rdbtnPeanutButterBanana.setEnabled(false);
            rdbtnCheeseHam.setEnabled(false);
            buttonGroup_1.clearSelection();
            buttonGroup_2.clearSelection();
            lastSelectedCoffee = null;
            lastSelectedSandwich = null;
            lastSelectedSoup = null;
            chkDoubleMeat.setSelected(false);
            comboBoxBread.setSelectedIndex(0);
            resetPriceLabels();
            comboBox.setEnabled(false);
            lblMilk.setEnabled(false);
            lblShotPrice.setText("");
        }
    }

    // 
    private void toggleSoup(boolean enabled) {
        comboBoxSize.setEnabled(enabled);
        chkSalt.setEnabled(enabled);
        chkPepper.setEnabled(enabled);

        if (enabled) {
            rdbtnTomato.setEnabled(menu.getTheMenu().get("Tomato").isAvailable());
            rdbtnChickenSoup.setEnabled(menu.getTheMenu().get("Chicken").isAvailable());
            rdbtnMushroom.setEnabled(menu.getTheMenu().get("Mushroom").isAvailable());
            rdbtnLeekPotato.setEnabled(menu.getTheMenu().get("Leek & Potato").isAvailable());
            rdbtnLentil.setEnabled(menu.getTheMenu().get("Lentil").isAvailable());
            rdbtnVegetable.setEnabled(menu.getTheMenu().get("Vegetable").isAvailable());
        } else {
            rdbtnTomato.setEnabled(false);
            rdbtnChickenSoup.setEnabled(false);
            rdbtnMushroom.setEnabled(false);
            rdbtnLeekPotato.setEnabled(false);
            rdbtnLentil.setEnabled(false);
            rdbtnVegetable.setEnabled(false);
            buttonGroup_3.clearSelection();
            lastSelectedSoup = null;
            comboBoxSize.setSelectedIndex(1);
            chkSalt.setSelected(false);
            chkPepper.setSelected(false);
        }
    }

    // checks selected item and stores user inputs into array, passed into menu method
    private double[] calculatePrice() {
        if (lastSelectedSoup != null) {
            String name = getSelectedSoupName();
            if (name.isEmpty()) return new double[]{0.0, 0.0};
            return menu.calculateSoupPrice(name, getSizeClean());

        } else if (lastSelectedSandwich != null) {
            String name = getSelectedSandwichName();
            if (name.isEmpty()) return new double[]{0.0, 0.0};
            return menu.calculateSandwichPrice(name, getBreadClean(), chkDoubleMeat.isSelected());

        } else if (lastSelectedCoffee != null) {
            String name = getSelectedCoffeeName();
            if (name.isEmpty()) return new double[]{0.0, 0.0};
            return menu.calculateCoffeePrice(
                name,
                (int) spinner_1.getValue(),
                getMilkClean(),
                (int) spinner.getValue()
            );
        }

        return new double[]{0.0, 0.0};
    }

    // stores returned array from menu, sets elements into variables and updates label
    private void updatePrice() {
        double[] result = calculatePrice();
        double subtotal = result[0];
        double vat = result[1];
        double total = subtotal + vat;

        if (subtotal == 0.0) {
            resetPriceLabels();
            return;
        }

        subtotalLabel.setText(String.format("Subtotal: \u00a3%.2f", subtotal));
        vatLabel.setText(String.format("VAT: \u00a3%.2f", vat));
        priceLabel.setText(String.format("Item Total: \u00a3%.2f", total));
    }

    
    private void updateCart() {
        StringBuilder sb  = new StringBuilder();
        double cartTotal  = 0.0;

        for (Item item : theCart.getTheCart()) {
            sb.append(String.format("%-20s \u00a3%.2f%n", item.getName(), item.getPrice()));
            cartTotal += item.getPrice();
        }

        cartDisplay.setText(sb.toString());
        totalLabel.setText(String.format("Order Total: \u00a3%.2f", cartTotal));
    }

  
    private String getSelectedSoupName() {
        if (rdbtnTomato.isSelected())     
        	return "Tomato";
        if (rdbtnChickenSoup.isSelected()) 
        	return "Chicken";
        if (rdbtnMushroom.isSelected())    
        	return "Mushroom";
        if (rdbtnLeekPotato.isSelected())  
        	return "Leek & Potato";
        if (rdbtnLentil.isSelected())      
        	return "Lentil";
        if (rdbtnVegetable.isSelected())   
        	return "Vegetable";
       
            return "";
    }

    private String getSelectedSandwichName() {
        if (rdbtnBLT.isSelected())             
        	return "BLT";
        if (rdbtnChickenSalad.isSelected())    
        	return "Chicken Salad";
        if (rdbtnPloughmans.isSelected())       
        	return "Ploughmans";
        if (rdbtnEggMayo.isSelected())           
        	return "Egg Mayo";
        if (rdbtnPeanutButterBanana.isSelected())
        	return "Chicken & Sweetcorn";
        if (rdbtnCheeseHam.isSelected())        
        	return "Cheese & Ham";
        
            return "";
    }

    private String getSelectedCoffeeName() {
        if (rdbtnEspresso.isSelected())  
        	return "Espresso";
        if (rdbtnLatte.isSelected())    
        	return "Latte";
        if (rdbtnCappuccino.isSelected()) 
        	return "Cappuccino";
        if (rdbtnAmericano.isSelected())  
        	return "Americano";
        if (rdbtnMocha.isSelected())      
        	return "Mocha";
        if (rdbtnFlatWhite.isSelected())  
        	return "Cortado";
        
            return "";
    }

    
    private void addToCart() {
        String coffeeName = getSelectedCoffeeName();
        String sandwichName = getSelectedSandwichName();
        String soupName = getSelectedSoupName();

        if (!coffeeName.isEmpty()) {
            addCoffeeToCart(coffeeName);
        } else if (!sandwichName.isEmpty()) {
            addSandwichToCart(sandwichName);
        } else if (!soupName.isEmpty()) {
            addSoupToCart(soupName);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item first!");
        }
    }
    
   
    private void addCoffeeToCart(String coffeeName) {
        Coffee coffee = menu.buildCoffee(
            coffeeName,
            (int) spinner_1.getValue(),
            getMilkClean(),
            (int) spinner.getValue(),
            rdbtnTakeaway.isSelected()
        );

        commandManager.executeCommand(new UpdateCart(theCart, coffee, menu, coffeeName));

        updateCart();
        btnUndo.setEnabled(true);
        JOptionPane.showMessageDialog(this, "Added to cart!");
    }

    private void addSandwichToCart(String sandwichName) {
        Sandwich sandwich = menu.buildSandwich(
            sandwichName,
            getBreadClean(),
            chkDoubleMeat.isSelected(),
            rdbtnTakeaway.isSelected()
        );

        commandManager.executeCommand(new UpdateCart(theCart, sandwich, menu, sandwichName));

        updateCart();
        btnUndo.setEnabled(true);
        JOptionPane.showMessageDialog(this, "Added to cart!");
    }

    private void addSoupToCart(String soupName) {
        Soup soup = menu.buildSoup(
            soupName,
            getSizeClean(),
            chkSalt.isSelected(),
            chkPepper.isSelected()
        );

        commandManager.executeCommand(new UpdateCart(theCart, soup, menu, soupName));

        updateCart();
        btnUndo.setEnabled(true);
        JOptionPane.showMessageDialog(this, "Added to cart!");
    }

   
    private void placeOrder() {
        if (theCart.getTheCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!");
            return;
        }



        int confirm = JOptionPane.showConfirmDialog(this, "Place your order?");
        if (confirm != JOptionPane.YES_OPTION) return;
        
        commandManager.clear();
        btnUndo.setEnabled(false);

        theCart.getTheCart().clear();

        buttonGroup.clearSelection();
        buttonGroup_1.clearSelection();
        buttonGroup_2.clearSelection();
        buttonGroup_3.clearSelection();
        spinner.setValue(0);
        spinner_1.setValue(Coffee.MIN_SHOTS);
        comboBox.setSelectedIndex(0);
        comboBoxBread.setSelectedIndex(0);
        comboBoxSize.setSelectedIndex(1);
        chkDoubleMeat.setSelected(false);
        chkSalt.setSelected(false);
        chkPepper.setSelected(false);
        lastSelectedCoffee = null;
        lastSelectedSandwich = null;
        lastSelectedSoup = null;

        toggleAll(false);
        toggleSoup(false);

        cartDisplay.setText("");
        totalLabel.setText("Order Total: \u00a30.00");
        resetPriceLabels();

        JOptionPane.showMessageDialog(this, "Order placed! Thank you!");
    }
}