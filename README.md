# Huffman File Studio

Java 21 and JavaFX application for lossless Huffman compression of arbitrary files. File bytes are mapped one to one to characters with ISO-8859-1, then compressed with the supplied `HuffmanCharCode`, `HuffmanMinHeap`, `huffmanTreeBuilder`, and `Node` classes. `CharFrequencyMap` and `CharCodeMap` provide the map operations those classes use.

## Run the JavaFX application

Install JDK 21 and Maven, then run from this folder:

```powershell
mvn javafx:run
```

Choose a file and press **Compress + verify**. The app writes `original-name.huf` and `original-name.decoded` next to the selected input, displays the byte/code/frequency table and header information, and checks the decoded bytes against the original. To decode an existing `.huf` file, press **Decompress .huf…** and choose an output path.

## File Explorer workflow

Drag a file onto `Compress-File.bat` or a `.huf` file onto `Decompress-File.bat` in Windows Explorer. First build the project with `mvn package`; the scripts use the resulting JavaFX-free CLI entry point in the jar:

```powershell
java -jar huffman-compressor-1.0.0.jar --compress "C:\path\input.bin" "C:\path\input.bin.huf"
java -jar huffman-compressor-1.0.0.jar --decompress "C:\path\input.bin.huf" "C:\path\input.bin"
```

The CLI prints concise status/errors for the simplified file workflow.

## Format

The `.huf` stream stores a 4-byte character count, a 4-byte symbol count, each symbol as a 2-byte character plus a 4-byte frequency, then Huffman bits packed most-significant-bit first. The frequency table rebuilds the tree for decoding. Small files can grow because the symbol frequencies are stored in the compressed file. Empty and one-symbol files are handled explicitly.
