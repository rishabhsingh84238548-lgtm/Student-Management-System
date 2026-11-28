import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

/** Converts a JDBC ResultSet into a Swing table model. */
public class Table {
    public DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        Vector<String> columnNames = new Vector<String>();
        for (int i = 1; i <= columnCount; i++) columnNames.add(metaData.getColumnLabel(i));

        Vector<Vector<Object>> rowData = new Vector<Vector<Object>>();
        while (rs.next()) {
            Vector<Object> row = new Vector<Object>();
            for (int i = 1; i <= columnCount; i++) row.add(rs.getObject(i));
            rowData.add(row);
        }
        return new DefaultTableModel(rowData, columnNames) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }
}
