# GW2 Calculator

A JavaFX desktop calculator for Guild Wars 2 currency and Trading Post sales.

The application keeps the original tab layout (sum, subtract, multiply, value in
stacks) and adds a live **TP Prices** tab backed by the official Guild Wars 2
API. All money math uses exact copper values stored in a `long`, so there are no
floating point rounding errors.

## Features

- **Sum Gold** - add several gold/silver/copper amounts.
- **Gold subtract** - subtract one amount from another.
- **Gold Multiplier** - multiply and accumulate amounts.
- **Value in stacks** - convert a budget into whole stacks (250 units) and extra
  units.
- **TP Prices** - search an item by name, item ID or in-game chat link, then read
  its current buy/sell prices from `api.guildwars2.com`.
- **TP@ Valuer** - calculate the gross value, the real fees and the net amount
  received when selling a quantity of items.
- **Offline name search** - a compact item index (about 247 KB, 27,983 tradeable
  items) is bundled in the application. No catalogue download is needed at
  launch.

## Requirements

- JDK 21 (`JAVA_HOME` must point to it).
- The bundled Maven wrapper, so Maven does not need to be installed separately.
- Internet access for the live prices. The other tabs work offline.

## Build and run

From the `demo` directory:

```powershell
# Windows
.\mvnw.cmd javafx:run

# Linux / macOS
./mvnw javafx:run
```

Run the tests:

```powershell
.\mvnw.cmd test
```

Build a runtime image with `jlink`:

```powershell
.\mvnw.cmd javafx:jlink
```

Build the native app image with `jpackage`:

```powershell
.\mvnw.cmd jpackage:jpackage
```

If `java` is not on `PATH`, set `JAVA_HOME` first:

```powershell
$env:JAVA_HOME = "C:\Users\<you>\.jdks\ms-21.0.13.1"
```

## Money model

`org.example.demo.model.Coins` is immutable and stores one `long`:

- `1 gold = 100 silver`
- `1 silver = 100 copper`
- `1 gold = 10,000 copper`

`CoinParser` accepts decimal input with `.` or `,` and converts it to exact
copper using `BigDecimal`. UI fields can be left empty; empty means zero.

## Trading Post fees

The calculator uses the current in-game fees:

| Fee | Rate | Rounding |
| --- | --- | --- |
| Listing fee | 5% of the gross sale value | rounded up to the next copper, minimum 1 copper |
| Exchange fee | 10% of the gross sale value | rounded up to the next copper, minimum 1 copper |

`net = gross - listing fee - exchange fee`

Example: selling 250 units at 5 copper each:

- gross = `250 * 5 = 1,250` copper
- listing fee = `ceil(1250 * 5 / 100) = 63` copper
- exchange fee = `ceil(1250 * 10 / 100) = 125` copper
- net = `1,250 - 63 - 125 = 1,062` copper

The `TP@ Valuer` tab shows all four values, plus the net per unit.

## Using TP Prices

1. Open the **TP Prices** tab.
2. Type an item name, an item ID such as `19721`, or an in-game chat link such
   as `[&AgEdbwAA]`.
3. Press **SEARCH** or Enter.
4. Select a result from the list. The live price is loaded in the background.

The details panel shows:

- **Highest buy order** - what an instant sale receives, before fees.
- **Lowest sell listing** - the current lowest listing, i.e. the price to
  undercut.
- **Buy orders / sell listings** - available quantity.
- **Instant sell net** - net after fees for the selected quantity.
- **List at lowest net** - net after fees when listing at the lowest sell price.
- **Break-even vs vendor** - minimum unit price needed so the net after fees is
  at least the item's vendor value.
- **Recommendation** - compares instant sale, listing and vendor value.

The quantity field can be changed at any time; the scenarios are recalculated
immediately.

## Architecture

```text
demo/src/main/java/org/example/demo/
  AppContext.java              shared services injected into controllers
  Main.java                    JavaFX entry point
  controllers/                 JavaFX controllers and ViewHelper
  model/                       Coins, SaleBreakdown, item records
  services/                    calculator interfaces
  services/impl/               implementations, bundled item catalogue
  services/gw2/                API client, chat-link decoder, JSON parser
  tools/ItemIndexGenerator.java
```

The project is a Java module (`module-info.java`) and must keep using only
explicit modules because `jlink`/`jpackage` reject automatic modules. That is
why the GW2 API JSON is read with a small internal parser instead of
Gson/Jackson.

`requires java.net.http;` is declared in `module-info.java` because the API
client uses `java.net.http.HttpClient`.

## Guild Wars 2 API

Public endpoints used (no API key required):

| Endpoint | Purpose |
| --- | --- |
| `GET /v2/items/{id}?lang=en` | item name, type, rarity, vendor value |
| `GET /v2/commerce/prices/{id}` | current buy/sell prices |
| `GET /v2/commerce/prices` | IDs of every tradeable item |
| `GET /v2/items?ids=...&lang=en` | batch item details for the local index |

The client sets a `User-Agent`, requests gzip, retries busy responses and
handles `404` as "item has no data" instead of a crash.

## Regenerating the item index

The bundled index is `demo/src/main/resources/org/example/demo/data/item-index.tsv.gz`.
Regenerate it after a game update that adds new items:

```powershell
cd demo
.\mvnw.cmd -q -DskipTests compile
java -cp target/classes org.example.demo.tools.ItemIndexGenerator
```

The generator:

1. Reads the tradeable item IDs from `/v2/commerce/prices`.
2. Downloads the item summaries in batches of 200.
3. Writes the compressed `id, name, type, rarity, vendor value` index.

The full run takes a few minutes and only downloads tradeable items. Commit the
resulting `.gz` file so users never have to download the catalogue.

## Tests

The test suite covers:

- coin parsing and formatting;
- Trading Post fee rounding and break-even prices;
- stack and subtraction services;
- chat-link decoding;
- the JSON parser;
- item catalogue search and ranking.

Run it with `.\mvnw.cmd test`.

## Limitations

- The item index is a snapshot; regenerate it to include new items.
- Prices are fetched per selected item and are not cached between lookups.
- Only items with Trading Post data appear in the bundled search index.
- The app reads public data only; it does not log in or place Trading Post
  orders.
