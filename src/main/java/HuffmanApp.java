import javafx.application.Application;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

public class HuffmanApp extends Application {
    private Path selectedFile;
    private final Label fileLabel = new Label("Choose a file to begin");
    private final Label statusLabel = new Label("Ready");
    private final TextArea reportArea = new TextArea();
    private final TableView<HuffmanCodec.CodeRow> codeTable = new TableView<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Huffman File Studio");

        Label title = new Label("Huffman File Studio");
        Label subtitle = new Label(
                "Lossless byte compression, prefix codes, and binary file support");
        Button chooseButton = new Button("Choose file");
        Button compressButton = new Button("Compress and verify");
        Button decompressButton = new Button("Decompress .huf file");

        chooseButton.setOnAction(event -> chooseFile(stage));
        compressButton.setOnAction(event -> compressFile());
        decompressButton.setOnAction(event -> decompressFile(stage));

        fileLabel.setWrapText(true);

        HBox buttons = new HBox(
                10,
                chooseButton,
                compressButton,
                decompressButton);
        buttons.setPadding(new Insets(12, 0, 8, 0));

        VBox topSection = new VBox(
                5,
                title,
                subtitle,
                fileLabel,
                buttons);
        topSection.setPadding(new Insets(20));

        createCodeTable();

        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPrefRowCount(5);
        reportArea.setPromptText("Header and compression results appear here.");

        Label reportLabel = new Label("File header and results");
        VBox bottomSection = new VBox(
                8,
                reportLabel,
                reportArea,
                statusLabel);
        bottomSection.setPadding(new Insets(12, 20, 18, 20));

        BorderPane root = new BorderPane();
        root.setTop(topSection);
        root.setCenter(codeTable);
        root.setBottom(bottomSection);

        stage.setScene(new Scene(root, 760, 620));
        stage.show();
    }

    private void createCodeTable() {
        TableColumn<HuffmanCodec.CodeRow, String> symbolColumn =
                new TableColumn<>("Byte");
        symbolColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                HuffmanCodec.symbolLabel(cell.getValue().symbol())));
        symbolColumn.setPrefWidth(100);

        TableColumn<HuffmanCodec.CodeRow, Number> frequencyColumn =
                new TableColumn<>("Frequency");
        frequencyColumn.setCellValueFactory(cell -> new SimpleLongProperty(
                cell.getValue().frequency()));
        frequencyColumn.setPrefWidth(120);

        TableColumn<HuffmanCodec.CodeRow, String> codeColumn =
                new TableColumn<>("Huffman code");
        codeColumn.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().code()));
        codeColumn.setPrefWidth(300);

        codeTable.getColumns().addAll(
                symbolColumn,
                frequencyColumn,
                codeColumn);
        codeTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void chooseFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select a file to compress");
        File file = chooser.showOpenDialog(stage);

        if (file == null) {
            return;
        }

        selectedFile = file.toPath();
        fileLabel.setText(selectedFile.toAbsolutePath().toString());
        statusLabel.setText("File selected. Ready to compress.");
    }

    private void compressFile() {
        if (selectedFile == null) {
            showError("Choose an input file first.");
            return;
        }

        Path compressedFile = selectedFile.resolveSibling(
                selectedFile.getFileName() + ".huf");
        Path decodedFile = selectedFile.resolveSibling(
                selectedFile.getFileName() + ".decoded");

        try {
            HuffmanCodec.Stats stats = HuffmanCodec.compress(
                    selectedFile,
                    compressedFile);
            long decodedBytes = HuffmanCodec.decompress(
                    compressedFile,
                    decodedFile);
            byte[] original = Files.readAllBytes(selectedFile);
            byte[] decoded = Files.readAllBytes(decodedFile);

            if (!Arrays.equals(original, decoded)) {
                throw new IOException(
                        "Verification failed: decoded bytes differ from input.");
            }

            codeTable.getItems().setAll(stats.codes());
            showCompressionReport(stats, compressedFile, decodedFile, decodedBytes);
            statusLabel.setText(
                    "Compression and byte-for-byte verification complete.");
        } catch (IOException exception) {
            showError(exception.getMessage());
        }
    }

    private void showCompressionReport(
            HuffmanCodec.Stats stats,
            Path compressedFile,
            Path decodedFile,
            long decodedBytes) {
        String ratio = stats.originalBytes() == 0
                ? "not available for an empty file"
                : String.format(Locale.ROOT, "%.2f%%", stats.ratio() * 100);
        String saved = stats.originalBytes() == 0
                ? "not available for an empty file"
                : String.format(Locale.ROOT, "%.2f%%", (1 - stats.ratio()) * 100);

        reportArea.setText(
                stats.header()
                        + "\nCompressed file: " + compressedFile
                        + "\nDecoded verification: " + decodedFile
                        + " (" + decodedBytes + " bytes)"
                        + "\nCompression ratio (compressed/original): " + ratio
                        + "\nSpace saved: " + saved);
    }

    private void decompressFile(Stage stage) {
        FileChooser inputChooser = new FileChooser();
        inputChooser.setTitle("Select a .huf file");
        inputChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Huffman files (*.huf)",
                        "*.huf"));
        File inputFile = inputChooser.showOpenDialog(stage);

        if (inputFile == null) {
            return;
        }

        Path inputPath = inputFile.toPath();
        String outputName = inputPath.getFileName().toString();

        if (outputName.toLowerCase(Locale.ROOT).endsWith(".huf")) {
            outputName = outputName.substring(0, outputName.length() - 4);
        }

        FileChooser outputChooser = new FileChooser();
        outputChooser.setTitle("Save decoded file");
        outputChooser.setInitialFileName(outputName);
        File outputFile = outputChooser.showSaveDialog(stage);

        if (outputFile == null) {
            return;
        }

        try {
            long decodedBytes = HuffmanCodec.decompress(
                    inputPath,
                    outputFile.toPath());
            selectedFile = inputPath;
            fileLabel.setText(inputPath.toAbsolutePath().toString());
            codeTable.getItems().clear();
            reportArea.setText(
                    "HUF1 file decoded successfully."
                            + "\nInput: " + inputPath
                            + "\nOutput: " + outputFile
                            + "\nDecoded bytes: " + decodedBytes);
            statusLabel.setText("Decompression complete.");
        } catch (IOException exception) {
            showError(exception.getMessage());
        }
    }

    private void showError(String message) {
        statusLabel.setText("Error: " + message);
    }
}
