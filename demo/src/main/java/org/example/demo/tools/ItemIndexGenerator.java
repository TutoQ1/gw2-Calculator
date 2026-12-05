package org.example.demo.tools;

import org.example.demo.model.ItemSummary;
import org.example.demo.services.gw2.Gw2ApiClient;
import org.example.demo.services.gw2.HttpGw2ApiClient;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.GZIPOutputStream;

/**
 * Developer utility that rebuilds the compact item index bundled with the app.
 *
 * <p>Run it from the {@code demo} directory after compiling:</p>
 * <pre>
 * java -cp target/classes org.example.demo.tools.ItemIndexGenerator
 * </pre>
 *
 * <p>It only downloads items that currently have Trading Post data, which is the
 * set the price calculator needs. The resulting file is committed to
 * {@code src/main/resources/org/example/demo/data/item-index.tsv.gz} so users
 * never have to download the full catalog.</p>
 */
public final class ItemIndexGenerator {

    private static final int BATCH_SIZE = 200;
    private static final String DEFAULT_OUTPUT =
            "src/main/resources/org/example/demo/data/item-index.tsv.gz";

    private ItemIndexGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path output = Path.of(args.length > 0 ? args[0] : DEFAULT_OUTPUT);

        Gw2ApiClient client = new HttpGw2ApiClient();

        System.out.println("Fetching the list of tradeable item IDs...");
        List<Long> ids = client.fetchTradeableItemIds();
        System.out.println("Tradeable items: " + ids.size());

        List<ItemSummary> summaries = new ArrayList<>(ids.size());
        for (int start = 0; start < ids.size(); start += BATCH_SIZE) {
            int end = Math.min(start + BATCH_SIZE, ids.size());
            List<Long> batch = ids.subList(start, end);
            summaries.addAll(client.fetchItemSummaries(batch));
            System.out.printf("Fetched %d/%d items%n", end, ids.size());
        }

        summaries.sort(Comparator.comparing(ItemSummary::name, String.CASE_INSENSITIVE_ORDER));

        Files.createDirectories(output.toAbsolutePath().getParent());
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new GZIPOutputStream(Files.newOutputStream(output)), StandardCharsets.UTF_8))) {

            for (ItemSummary summary : summaries) {
                writer.write(Long.toString(summary.id()));
                writer.write('\t');
                writer.write(clean(summary.name()));
                writer.write('\t');
                writer.write(clean(summary.type()));
                writer.write('\t');
                writer.write(clean(summary.rarity()));
                writer.write('\t');
                writer.write(Long.toString(summary.vendorValue().totalCopper()));
                writer.write('\n');
            }
        }

        System.out.printf("Wrote %d items to %s (%d bytes)%n",
                summaries.size(), output.toAbsolutePath(), Files.size(output));
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\t', ' ')
                .replace('\r', ' ')
                .replace('\n', ' ')
                .strip();
    }
}
