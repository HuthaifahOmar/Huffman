import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/** Command-line entry point for the Explorer helper scripts. */
public final class HuffmanCli {
    private HuffmanCli() {
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            printUsage();
            System.exit(2);
            return;
        }

        String operation = args[0];

        if (!operation.equalsIgnoreCase("--compress")
                && !operation.equalsIgnoreCase("--decompress")) {
            printUsage();
            System.exit(2);
            return;
        }

        Path input = Path.of(args[1]);
        Path output = Path.of(args[2]);

        try {
            if (operation.equalsIgnoreCase("--compress")) {
                compress(input, output);
            } else {
                decompress(input, output);
            }
        } catch (IOException exception) {
            System.err.println("Huffman error: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void compress(Path input, Path output) throws IOException {
        HuffmanCodec.Stats stats = HuffmanCodec.compress(input, output);

        if (stats.originalBytes() == 0) {
            System.out.printf(
                    "Compressed an empty file to %d bytes.%n",
                    stats.compressedBytes());
            return;
        }

        String ratio = String.format(
                Locale.ROOT,
                "%.2f%% of original",
                stats.ratio() * 100);
        System.out.printf(
                "Compressed %d bytes to %d bytes (%s).%n",
                stats.originalBytes(),
                stats.compressedBytes(),
                ratio);
    }

    private static void decompress(Path input, Path output) throws IOException {
        long decodedBytes = HuffmanCodec.decompress(input, output);
        System.out.println("Decoded " + decodedBytes + " bytes to " + output);
    }

    private static void printUsage() {
        System.err.println(
                "Usage: --compress <input> <output.huf>"
                        + " | --decompress <input.huf> <output>");
    }
}
