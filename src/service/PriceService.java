package service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PriceService {
    private final Path shopFile = Paths.get("shops.txt");
    private final Path priceFile = Paths.get("prices.txt");

    /** Returns the saved shop name after login, or null for an incorrect PIN. */
    public String login(String shop, String area, String pin) throws IOException {
        List<String[]> shops = read(shopFile, 3);
        // Keep the original demo hash so saved PINs continue to work.
        String hash = String.valueOf((shop.toLowerCase() + ":" + pin).hashCode());
        for (String[] row : shops) {
            if (sameShop(row, shop, area)) {
                return row[2].equals(hash) ? row[0] : null;
            }
        }
        shops.add(new String[] { shop, area, hash });
        write(shopFile, shops);
        return shop;
    }

    public void setPrice(String shop, String area, String item, BigDecimal price)
            throws IOException {
        List<String[]> prices = read(priceFile, 5);
        removeRow(prices, shop, area, item);
        prices.add(new String[] { shop, area, item, price.toPlainString(),
                LocalDate.now().toString() });
        write(priceFile, prices);
    }

    public boolean remove(String shop, String area, String item) throws IOException {
        List<String[]> prices = read(priceFile, 5);
        if (!removeRow(prices, shop, area, item)) {
            return false;
        }
        write(priceFile, prices);
        return true;
    }

    public List<String[]> myPrices(String shop, String area) throws IOException {
        List<String[]> found = new ArrayList<>();
        for (String[] row : read(priceFile, 5)) {
            if (sameShop(row, shop, area) && validPriceRow(row)) {
                found.add(row);
            }
        }
        found.sort(Comparator.comparing(row -> row[2]));
        return found;
    }

    /** Prices of one item in one area, cheapest first. */
    public List<String[]> search(String area, String item) throws IOException {
        List<String[]> found = new ArrayList<>();
        for (String[] row : read(priceFile, 5)) {
            if (row[1].equals(area) && row[2].equals(item) && validPriceRow(row)) {
                found.add(row);
            }
        }
        found.sort(Comparator.comparing(row -> new BigDecimal(row[3])));
        return found;
    }

    public List<BasketResult> compareBasket(String area, List<String> items) throws IOException {
        List<String[]> prices = read(priceFile, 5);
        List<BasketResult> results = new ArrayList<>();
        for (String[] shop : read(shopFile, 3)) {
            if (!shop[1].equals(area)) {
                continue;
            }
            BasketResult result = new BasketResult(shop[0]);
            for (String item : items) {
                BigDecimal price = findPrice(prices, shop[0], area, item);
                if (price == null) {
                    result.missing.add(item);
                } else {
                    result.total = result.total.add(price);
                }
            }
            results.add(result);
        }
        results.sort(Comparator.comparing(BasketResult::isIncomplete)
                .thenComparing(result -> result.total)
                .thenComparing(result -> result.shop, String.CASE_INSENSITIVE_ORDER));
        return results;
    }

    private static BigDecimal findPrice(List<String[]> prices, String shop, String area, String item) {
        for (String[] row : prices) {
            if (sameShop(row, shop, area) && row[2].equals(item) && validPriceRow(row)) {
                return new BigDecimal(row[3]);
            }
        }
        return null;
    }

    private static boolean sameShop(String[] row, String shop, String area) {
        return row[0].equalsIgnoreCase(shop) && row[1].equals(area);
    }

    private static boolean removeRow(List<String[]> prices, String shop, String area, String item) {
        return prices.removeIf(row -> sameShop(row, shop, area) && row[2].equals(item));
    }

    private static boolean validPriceRow(String[] row) {
        try {
            LocalDate.parse(row[4]);
            return new BigDecimal(row[3]).signum() > 0;
        } catch (NumberFormatException | DateTimeParseException ex) {
            return false;
        }
    }

    private static List<String[]> read(Path file, int columns) throws IOException {
        List<String[]> rows = new ArrayList<>();
        if (Files.notExists(file)) {
            return rows;
        }
        for (String line : Files.readAllLines(file)) {
            String[] row = line.split("\t", -1);
            if (row.length == columns) {
                rows.add(row);
            }
        }
        return rows;
    }

    private static void write(Path file, List<String[]> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) {
            lines.add(String.join("\t", row));
        }
        Path temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "local-price-", ".tmp");
        try {
            Files.write(temporary, lines);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static class BasketResult {
        public final String shop;
        public final List<String> missing = new ArrayList<>();
        public BigDecimal total = BigDecimal.ZERO;

        public BasketResult(String shop) {
            this.shop = shop;
        }

        public boolean isIncomplete() {
            return !missing.isEmpty();
        }
    }
}
