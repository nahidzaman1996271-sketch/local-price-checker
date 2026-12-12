# Local Price Checker

Compare grocery prices by area, one item or one basket at a time. Shopkeepers post and manage their own prices in the same Java Swing app.

## What you can do

| Screen | What it shows |
| --- | --- |
| **Buyer** | Prices for one item in the selected area, cheapest first. Prices last updated more than three days ago are marked as old. |
| **Basket Comparison** | The total for one listed unit of every selected item. Complete baskets appear first, cheapest first. Incomplete baskets show a partial subtotal and name the missing items. |
| **Shopkeeper** | Sign in with a shop name, area and PIN, then update or remove prices from the shop's own **My Prices** table. |

![Basket Comparison showing complete totals and partial subtotals](docs/screenshots/basket.png)

<details>
<summary>See Buyer and My Prices screenshots</summary>

### Buyer

![Buyer search with prices sorted from cheapest to most expensive](docs/screenshots/buyer.png)

### My Prices

![Signed-in shopkeeper viewing their saved prices](docs/screenshots/shopkeeper.png)

</details>

## Run in Eclipse

1. Use **File → Import → General → Existing Projects into Workspace** and select the repository folder.
2. Under `src/main`, right-click `Main.java` and choose **Run As → Java Application**.
3. Use the project directory as the run configuration's working directory so each run reads the same local data.

The project uses Java 8 or later and the Java standard library.

### Try it with fresh data

1. In **Shopkeeper**, enter a shop name, select an area, choose a PIN and click **Sign In / Register**.
2. Post prices for at least two items. Sign out and register a second shop in the same area. Leave one item unpriced to see a partial basket.
3. Open **Buyer** to search for one item or **Basket Comparison** to select two or more items and compare the shops.

## How the code is organized

```text
src/
  main/Main.java                 Starts the Swing app
  service/PriceService.java      Stores shop accounts, prices and comparison logic
  ui/PriceCheckerGUI.java        Builds the three tabs and handles user actions
```

The app creates tab-separated `shops.txt` and `prices.txt` files in its working directory. Both are ignored by Git. Run one app instance at a time when using the same files. The PIN hash is suitable for this local classroom demo only.

The screenshots use sample shops and prices. A new checkout starts with an empty shop list.
