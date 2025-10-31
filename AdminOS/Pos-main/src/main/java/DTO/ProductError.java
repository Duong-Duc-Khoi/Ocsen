package DTO;

import java.util.List;

public class ProductError {
    private List<String> rowData;
    private String errorMessage;

    public ProductError(List<String> rowData, String errorMessage) {
        this.rowData = rowData;
        this.errorMessage = errorMessage;
    }

    public List<String> getRowData() {
        return rowData;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
