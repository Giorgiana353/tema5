import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        Path file = Paths.get("storage/output.txt");
        String password = "parolaSuperSigura";

        DataSource source = new EncryptionDecorator(
                new CompressionDecorator(
                        new StorageDataSource(file)
                ),
                password
        );

        String originalData =
                "{\n" +
                "  \"user\": \"Roxana\",\n" +
                "  \"message\": \"Salut din DataSourceDecorator!\"\n" +
                "}";

        source.writeData(originalData);
        String recovered = source.readData();

        System.out.println("Fișier salvat în: " + file.toAbsolutePath());
        System.out.println("Datele coincid: " + originalData.equals(recovered));
        System.out.println("Conținut recuperat:\n" + recovered);
    }
}
