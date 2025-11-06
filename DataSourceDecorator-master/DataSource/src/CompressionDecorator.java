import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class CompressionDecorator extends DataSourceDecorator {
    public CompressionDecorator(DataSource wrappee) { super(wrappee); }

    @Override
    public void writeData(String data) throws IOException {
        byte[] raw = data.getBytes(StandardCharsets.UTF_8);
        byte[] gz = gzip(raw);
        String b64 = Base64.getEncoder().encodeToString(gz);
        super.writeData(b64);
    }
    @Override
    public String readData() throws IOException {
        String b64 = super.readData();
        if (b64 == null || b64.isEmpty()) return "";
        byte[] gz = Base64.getDecoder().decode(b64);
        byte[] raw = gunzip(gz);
        return new String(raw, StandardCharsets.UTF_8);
    }

    private static byte[] gzip(byte[] in) throws IOException {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bout)) { gz.write(in); }
        return bout.toByteArray();
    }
    private static byte[] gunzip(byte[] in) throws IOException {
        try (GZIPInputStream gin = new GZIPInputStream(new ByteArrayInputStream(in))) {
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int r;
            while ((r = gin.read(buf)) != -1) { bout.write(buf, 0, r); }
            return bout.toByteArray();
        }
    }
}
