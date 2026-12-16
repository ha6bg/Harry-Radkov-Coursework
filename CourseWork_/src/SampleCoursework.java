//Изготвил: Хари Радков
//Факултетен номер: 24180114
//Тема: Електронна книжарница (ebook shop)

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class SampleCoursework {

    JScrollPane scrollPane;
    JTable table;

    String connectionUrl = "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;"
        + "databaseName=ebookshop;"
        + "user=ebook_user;"
        + "password=12345;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        JMenuItem menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);

        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(500, 100));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        scrollPane = new JScrollPane(table);

        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    private TableModel selectData() {
        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
            ResultSet rset = stmt.executeQuery(
                    "select * from books order by id")
        ) {

            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Title");
            columnNames.add("Author");
            columnNames.add("Price");
            columnNames.add("Qty");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                String title = rset.getString("title");
                String author = rset.getString("author");
                double price = rset.getDouble("price");
                int qty = rset.getInt("qty");

                Vector<String> currentRow = new Vector<>();
                currentRow.add(id + "");
                currentRow.add(title);
                currentRow.add(author);
                currentRow.add(price + "");
                currentRow.add(qty + "");

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return new DefaultTableModel();
    }

    private void createNew() {

        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField();

        Object[] message = {
            "Title:", titleField,
            "Author:", authorField,
            "Price:", priceField,
            "Qty:", qtyField
        };

        int option = JOptionPane.showConfirmDialog(
                null,
                message,
                "Create new book",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option == JOptionPane.OK_OPTION) {
            try (
                Connection conn = DriverManager.getConnection(connectionUrl);
                PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO books (title, author, price, qty) VALUES (?, ?, ?, ?)")
            ) {

                pstmt.setString(1, titleField.getText());
                pstmt.setString(2, authorField.getText());
                pstmt.setDouble(3, Double.parseDouble(priceField.getText()));
                pstmt.setInt(4, Integer.parseInt(qtyField.getText()));

                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(null, "Book added successfully!");

                refreshTable();

            } catch (SQLException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, ex.toString());
            }
        }
    }

    private void deleteRow() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Please select a row first!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 0).toString()
        );

        int option = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to delete this book?",
                "Delete book",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            try (
                Connection conn = DriverManager.getConnection(connectionUrl);
                PreparedStatement pstmt = conn.prepareStatement(
                    "DELETE FROM books WHERE id = ?")
            ) {

                pstmt.setInt(1, id);
                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(null, "Book deleted successfully!");

                refreshTable();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, ex.toString());
            }
        }
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    public static void main(String[] args) {

        JFrame frame = new JFrame("Sample Coursework");

        SampleCoursework app = new SampleCoursework();

        frame.setJMenuBar(app.createMenuBar());
        frame.setContentPane(app.createContentPane());

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

