import java.io.IOException;

public abstract class DataSourceDecorator implements DataSource {
    protected final DataSource wrappee;
    protected DataSourceDecorator(DataSource wrappee) { this.wrappee = wrappee; }

    @Override public void writeData(String data) throws IOException { wrappee.writeData(data); }
    @Override public String readData() throws IOException { return wrappee.readData(); }
}
