import java.util.HashMap;
import java.util.Map;

/** Character to Huffman bit-string mapping used by the supplied classes. */
public class CharCodeMap {
    private final Map<Character, String> codes = new HashMap<>();

    public void put(char symbol, String code) {
        codes.put(symbol, code);
    }

    public String get(char symbol) {
        return codes.get(symbol);
    }
}
