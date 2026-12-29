import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** File adapter that uses the supplied Huffman character coding classes. */
public final class HuffmanCodec {
    private static final int FIXED_HEADER_BYTES = Integer.BYTES * 2;

    private HuffmanCodec() {
    }

    public record CodeRow(int symbol, long frequency, String code) {
    }

    public record Stats(
            long originalBytes,
            long compressedBytes,
            double ratio,
            List<CodeRow> codes,
            String header) {
    }

    public static Stats compress(Path input, Path output) throws IOException {
        byte[] inputBytes = Files.readAllBytes(input);
        String inputText = new String(inputBytes, StandardCharsets.ISO_8859_1);
        HuffmanCharCode charCode = new HuffmanCharCode();
        byte[] compressedBytes = charCode.compress(inputText);

        Path parent = output.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.write(output, compressedBytes);

        List<CodeRow> codes = createCodeRows(inputText);
        int entryCount = inputText.isEmpty()
                ? 0
                : ByteBuffer.wrap(compressedBytes, Integer.BYTES, Integer.BYTES)
                        .getInt();
        long compressedSize = compressedBytes.length;
        double ratio = inputBytes.length == 0
                ? 0
                : (double) compressedSize / inputBytes.length;
        String header = String.format(
                Locale.ROOT,
                "Character count: %d | Symbols: %d | Header bytes: %d",
                inputText.length(),
                entryCount,
                inputText.isEmpty()
                        ? Integer.BYTES
                        : FIXED_HEADER_BYTES
                                + entryCount * (Character.BYTES + Integer.BYTES));

        return new Stats(inputBytes.length, compressedSize, ratio, codes, header);
    }

    public static long decompress(Path input, Path output) throws IOException {
        byte[] compressedBytes = Files.readAllBytes(input);
        String decodedText = decodeText(compressedBytes);
        byte[] decodedBytes = decodedText.getBytes(StandardCharsets.ISO_8859_1);
        Path parent = output.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.write(output, decodedBytes);
        return decodedBytes.length;
    }

    private static String decodeText(byte[] compressedBytes) throws IOException {
        if (compressedBytes.length < Integer.BYTES) {
            throw new IOException("Compressed file is incomplete.");
        }

        ByteBuffer header = ByteBuffer.wrap(compressedBytes);
        int characterCount = header.getInt();

        if (characterCount == 0) {
            return "";
        }

        if (compressedBytes.length < FIXED_HEADER_BYTES) {
            throw new IOException("Compressed file is incomplete.");
        }

        int entryCount = header.getInt();

        if (entryCount == 1) {
            if (compressedBytes.length < FIXED_HEADER_BYTES + Character.BYTES + Integer.BYTES) {
                throw new IOException("Compressed file has an incomplete frequency table.");
            }

            char symbol = header.getChar();
            int frequency = header.getInt();

            if (frequency != characterCount) {
                throw new IOException("Compressed file has an invalid frequency table.");
            }

            return String.valueOf(symbol).repeat(characterCount);
        }

        try {
            return new HuffmanCharCode().decompress(compressedBytes);
        } catch (RuntimeException exception) {
            throw new IOException("Unable to decode the compressed file.", exception);
        }
    }

    private static List<CodeRow> createCodeRows(String text) {
        huffmanTreeBuilder treeBuilder = new huffmanTreeBuilder();
        CharFrequencyMap frequencies = treeBuilder.buildFrequencyTable(text);
        Node root = treeBuilder.buildTree(frequencies);
        CharCodeMap codeTable = treeBuilder.generateCodeTable(root);
        char[] symbols = frequencies.getKeys();
        int[] counts = frequencies.getValues();
        List<CodeRow> rows = new ArrayList<>();

        for (
                int index = 0;
                index < frequencies.size();
                index++) {
            rows.add(new CodeRow(
                    symbols[index],
                    counts[index],
                    codeTable.get(symbols[index])));
        }

        return rows;
    }

    public static String symbolLabel(int value) {
        if (value == 32) {
            return "SPACE";
        }

        if (value == 9) {
            return "TAB";
        }

        if (value == 10) {
            return "LF";
        }

        if (value == 13) {
            return "CR";
        }

        if (value >= 33 && value <= 126) {
            return "'" + (char) value + "'";
        }

        return String.format("0x%02X", value);
    }
}
