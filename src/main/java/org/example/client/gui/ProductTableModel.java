package org.example.client.gui;

import org.example.shared.product.Product;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ProductTableModel extends AbstractTableModel {
    private final String[] columnNames = {
            "ID", "Name", "X", "Y", "Creation Date",
            "Price", "Unit", "Owner Name",
            "Owner Height", "Owner Country", "Owner Login"
    };

    private List<Product> products = new ArrayList<>();

    public void setProducts(List<Product> products) {
        this.products = new ArrayList<>(products);
        fireTableDataChanged();
    }

    public Product getProductAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < products.size()) {
            return products.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return products.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Product p = products.get(rowIndex);
        switch (columnIndex) {
            case 0: return p.getId();
            case 1: return p.getName();
            case 2: return p.getCoordinates().getX();
            case 3: return p.getCoordinates().getY();
            case 4: return p.getCreationDate();
            case 5: return p.getPrice();
            case 6: return p.getUnitOfMeasure();
            case 7: return p.getOwner() != null ? p.getOwner().getName() : "-";
            case 8: return p.getOwner() != null ? p.getOwner().getHeight() : "-";
            case 9: return p.getOwner() != null ? p.getOwner().getNationality() : "-";
            case 10: return p.getOwnerLogin();
            default: return null;
        }
    }
}
