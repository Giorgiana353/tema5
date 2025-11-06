import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class StorageDataSource implements DataSource {
    private final Path file;
    public StorageDataSource(Path file) { this.file = file; }

    @Override
    public void writeData(String data) throws IOException {
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.write(file, data.getBytes(StandardCharsets.UTF_8));
    }
    @Override
public String readData() throws IOException {
    if (!Files.exists(file)) return "";
    return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
}
}
