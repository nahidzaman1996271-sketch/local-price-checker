package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import service.PriceService;
import service.PriceService.BasketResult;

public class PriceCheckerGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String[] AREAS = { "Mirpur", "Dhanmondi", "Uttara", "Mohammadpur" };
    private static final String[] ITEMS = { "Potato (kg)", "Onion (kg)", "Rice (kg)",
            "Egg (dozen)", "Soybean Oil (litre)" };
    private final PriceService service = new PriceService();

    private final JTextField shopName = new JTextField();
    private final JPasswordField pin = new JPasswordField();
    private final JComboBox<String> shopArea = new JComboBox<>(AREAS);
    private final JComboBox<String> shopItem = new JComboBox<>(ITEMS);
    private final JTextField price = new JTextField();
    private final JButton signIn = new JButton("Sign In / Register");
    private final JButton signOut = new JButton("Sign Out");
    private final JButton update = new JButton("Update Price");
    private final JButton remove = new JButton("Remove Item");
    private final JLabel shopStatus = new JLabel("Sign in to manage your prices.");
    private final DefaultTableModel myPrices = new DefaultTableModel(
            new String[] { "Item", "Price (taka)", "Updated" }, 0);
    private String signedInShop;

    public PriceCheckerGUI() {
        super("Local Price Checker");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Buyer", buyer());
        tabs.addTab("Basket Comparison", basket());
        tabs.addTab("Shopkeeper", shopkeeper());
        add(tabs);
        setSize(850, 500);
        setMinimumSize(new java.awt.Dimension(760, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private JPanel buyer() {
        JComboBox<String> area = new JComboBox<>(AREAS);
        JComboBox<String> item = new JComboBox<>(ITEMS);
        JButton search = new JButton("Search");
        JLabel status = new JLabel("Choose an area and item to compare prices.");
        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Shop", "Price (taka)", "Updated" }, 0);
        search.addActionListener(e -> {
            model.setRowCount(0);
            try {
                for (String[] row : service.search((String) area.getSelectedItem(),
                        (String) item.getSelectedItem())) {
                    model.addRow(new Object[] { row[0], amount(new BigDecimal(row[3])), dateLabel(row[4]) });
                }
                status.setText(model.getRowCount() == 0 ? "No prices found." : "Prices shown cheapest first.");
            } catch (IOException ex) {
                showFileError(status, "Could not read prices.");
            }
        });
        area.addActionListener(e -> {
            model.setRowCount(0);
            status.setText("Click Search to see prices for this area.");
        });
        item.addActionListener(e -> {
            model.setRowCount(0);
            status.setText("Click Search to see prices for this item.");
        });
        JPanel controls = new JPanel();
        controls.add(new JLabel("Area"));
        controls.add(area);
        controls.add(new JLabel("Item"));
        controls.add(item);
        controls.add(search);
        return page(controls, table(model, "Item Prices", 38, 23, 39), status);
    }

    private JPanel basket() {
        JComboBox<String> area = new JComboBox<>(AREAS);
        JButton compare = new JButton("Compare Basket");
        JLabel status = new JLabel("Select at least two items. Each selection counts as one listed unit.");
        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Shop", "Total / subtotal (taka)", "Missing items" }, 0);
        JCheckBox[] choices = new JCheckBox[ITEMS.length];
        JPanel items = new JPanel(new GridLayout(1, 0, 4, 4));
        items.setBorder(BorderFactory.createTitledBorder("Basket Items"));
        for (int i = 0; i < ITEMS.length; i++) {
            choices[i] = new JCheckBox(ITEMS[i]);
            items.add(choices[i]);
            choices[i].addActionListener(e -> {
                model.setRowCount(0);
                status.setText("Click Compare Basket to update the results.");
            });
        }
        area.addActionListener(e -> {
            model.setRowCount(0);
            status.setText("Click Compare Basket to see shops in this area.");
        });
        compare.addActionListener(e -> {
            List<String> selected = new ArrayList<>();
            for (JCheckBox choice : choices) {
                if (choice.isSelected()) {
                    selected.add(choice.getText());
                }
            }
            model.setRowCount(0);
            if (selected.size() < 2) {
                status.setText("Select at least two items to compare a basket.");
                return;
            }
            try {
                for (BasketResult result : service.compareBasket((String) area.getSelectedItem(), selected)) {
                    String total = amount(result.total) + (result.isIncomplete() ? " (partial)" : "");
                    String missing = result.isIncomplete() ? String.join(", ", result.missing) : "None";
                    model.addRow(new Object[] { result.shop, total, missing });
                }
                status.setText(model.getRowCount() == 0 ? "No shops registered in this area."
                        : "Complete baskets are listed first. Partial subtotals cover available items only.");
            } catch (IOException ex) {
                showFileError(status, "Could not compare basket prices.");
            }
        });
        JPanel filters = new JPanel();
        filters.add(new JLabel("Area"));
        filters.add(area);
        filters.add(compare);
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(filters, BorderLayout.NORTH);
        controls.add(items, BorderLayout.CENTER);
        JScrollPane results = table(model, "Basket Results", 20, 24, 56);
        JTable resultTable = (JTable) results.getViewport().getView();
        resultTable.getColumnModel().getColumn(2).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void setValue(Object value) {
                        super.setValue(value);
                        setToolTipText(value.toString());
                    }
                });
        return page(controls, results, status);
    }

    private JPanel shopkeeper() {
        JPanel fields = new JPanel(new GridLayout(3, 4, 8, 6));
        Component[] controls = { new JLabel("Shop name"), shopName, new JLabel("Area"), shopArea,
                new JLabel("PIN"), pin, signIn, signOut,
                new JLabel("Item"), shopItem, new JLabel("Price (taka)"), price };
        for (Component control : controls) {
            fields.add(control);
        }
        JPanel actions = new JPanel();
        actions.add(update);
        actions.add(remove);
        JPanel form = new JPanel(new BorderLayout());
        form.setBorder(BorderFactory.createTitledBorder("Shop Account and Price Entry"));
        form.add(fields, BorderLayout.CENTER);
        form.add(actions, BorderLayout.SOUTH);
        signIn.addActionListener(e -> signIn());
        pin.addActionListener(e -> signIn());
        signOut.addActionListener(e -> {
            signedInShop = null;
            price.setText("");
            myPrices.setRowCount(0);
            updateSessionControls();
            shopStatus.setText("Signed out. Sign in to manage your prices.");
        });
        update.addActionListener(e -> savePrice(false));
        remove.addActionListener(e -> savePrice(true));
        updateSessionControls();
        return page(form, table(myPrices, "My Prices", 42, 25, 33), shopStatus);
    }

    private void signIn() {
        String shop = shopName.getText().replaceAll("\\s+", " ").trim();
        char[] enteredPin = pin.getPassword();
        try {
            if (shop.isEmpty() || enteredPin.length == 0) {
                shopStatus.setText("Enter a shop name and PIN. New shops can choose a PIN.");
                return;
            }
            signedInShop = service.login(shop, selectedShopArea(), new String(enteredPin));
            if (signedInShop == null) {
                shopStatus.setText("Incorrect PIN for this shop and area.");
                return;
            }
            shopName.setText(signedInShop);
            updateSessionControls();
            refreshMyPrices();
            shopStatus.setText("Signed in as " + signedInShop + " in " + selectedShopArea() + ".");
        } catch (IOException ex) {
            showFileError(shopStatus, "Could not open shop data.");
        } finally {
            Arrays.fill(enteredPin, '\0');
            pin.setText("");
        }
    }

    private void updateSessionControls() {
        boolean signedIn = signedInShop != null;
        shopName.setEnabled(!signedIn);
        shopArea.setEnabled(!signedIn);
        pin.setEnabled(!signedIn);
        signIn.setEnabled(!signedIn);
        signOut.setEnabled(signedIn);
        shopItem.setEnabled(signedIn);
        price.setEnabled(signedIn);
        update.setEnabled(signedIn);
        remove.setEnabled(signedIn);
    }

    private void savePrice(boolean removing) {
        String item = (String) shopItem.getSelectedItem();
        try {
            if (removing) {
                boolean removed = service.remove(signedInShop, selectedShopArea(), item);
                shopStatus.setText(removed ? "Removed " + item + "." : "No saved price for " + item + ".");
            } else {
                BigDecimal value = new BigDecimal(price.getText().trim());
                if (value.signum() <= 0 || value.compareTo(new BigDecimal("100000")) >= 0
                        || value.stripTrailingZeros().scale() > 2) {
                    throw new NumberFormatException();
                }
                service.setPrice(signedInShop, selectedShopArea(), item, value.stripTrailingZeros());
                shopStatus.setText("Saved price for " + item + ".");
            }
            price.setText("");
            refreshMyPrices();
        } catch (NumberFormatException ex) {
            shopStatus.setText("Enter a price from 0.01 to 99999.99 with up to two decimal places.");
        } catch (IOException ex) {
            showFileError(shopStatus, "Could not finish updating prices.");
        }
    }

    private void refreshMyPrices() throws IOException {
        myPrices.setRowCount(0);
        for (String[] row : service.myPrices(signedInShop, selectedShopArea())) {
            myPrices.addRow(new Object[] { row[2], amount(new BigDecimal(row[3])), dateLabel(row[4]) });
        }
    }

    private String selectedShopArea() {
        return (String) shopArea.getSelectedItem();
    }

    private static String amount(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String dateLabel(String value) {
        boolean old = LocalDate.parse(value).isBefore(LocalDate.now().minusDays(3));
        return old ? value + " (old)" : value;
    }

    private static JPanel page(Component top, JScrollPane table, JLabel status) {
        JPanel page = new JPanel(new BorderLayout(8, 8));
        page.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        page.add(top, BorderLayout.NORTH);
        page.add(table, BorderLayout.CENTER);
        page.add(status, BorderLayout.SOUTH);
        return page;
    }

    private static JScrollPane table(DefaultTableModel model, String title, int... widths) {
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i] * 8);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    private void showFileError(JLabel status, String message) {
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "File Error", JOptionPane.ERROR_MESSAGE);
    }
}
