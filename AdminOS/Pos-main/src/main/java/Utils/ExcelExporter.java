package Utils;

import DTO.Sales.Invoice;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExcelExporter {

    public static void exportTableToExcel(JTable table, String filePath) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Hóa đơn");

        TableModel model = table.getModel();

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.BLUE_GREY.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        setAllBorders(headerStyle);

        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.LEFT);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        setAllBorders(cellStyle);

        CellStyle moneyStyle = workbook.createCellStyle();
        moneyStyle.cloneStyleFrom(cellStyle);
        DataFormat format = workbook.createDataFormat();
        moneyStyle.setDataFormat(format.getFormat("#,##0 \"đ\""));

        double totalAmount = 0;
        int totalColumnIndex = -1;
        for (int i = 0; i < model.getColumnCount(); i++) {
            if (model.getColumnName(i).toLowerCase().contains("tổng tiền")) {
                totalColumnIndex = i;
                break;
            }
        }

        if (totalColumnIndex != -1) {
            for (int row = 0; row < model.getRowCount(); row++) {
                try {
                    String val = model.getValueAt(row, totalColumnIndex).toString().replaceAll("[^\\d]", "");
                    totalAmount += Double.parseDouble(val);
                } catch (Exception ignored) {
                }
            }
        }

        int rowIndex = 0;

        Row totalRow = sheet.createRow(rowIndex++);
        Cell totalLabel = totalRow.createCell(9);
        totalLabel.setCellValue("TỔNG CỘNG:");
        totalLabel.setCellStyle(headerStyle);

        Cell totalValue = totalRow.createCell(10);
        totalValue.setCellValue(totalAmount);
        totalValue.setCellStyle(moneyStyle);

        sheet.autoSizeColumn(9);
        sheet.autoSizeColumn(10);

        rowIndex++;

        Row headerRow = sheet.createRow(rowIndex++);
        for (int col = 0; col < model.getColumnCount(); col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(model.getColumnName(col));
            cell.setCellStyle(headerStyle);
        }

        for (int row = 0; row < model.getRowCount(); row++) {
            Row excelRow = sheet.createRow(rowIndex++);
            for (int col = 0; col < model.getColumnCount(); col++) {
                Cell cell = excelRow.createCell(col);
                Object value = model.getValueAt(row, col);
                cell.setCellValue(value != null ? value.toString() : "");
                cell.setCellStyle(col == totalColumnIndex ? moneyStyle : cellStyle);
            }
        }

        for (int i = 0; i < model.getColumnCount(); i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream out = new FileOutputStream(filePath)) {
            workbook.write(out);
            workbook.close();
            JOptionPane.showMessageDialog(null, "Xuất Excel thành công!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi ghi file: " + e.getMessage());
        }
    }

    public static void exportInvoicesToExcel(List<Invoice> invoices, String filePath) {
        Workbook workbook = new XSSFWorkbook();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM-yyyy");

        Map<String, List<Invoice>> groupedByMonth = invoices.stream()
                .collect(Collectors.groupingBy(inv -> monthFormat.format(inv.getCreatedAt())));

        for (String month : groupedByMonth.keySet()) {
            List<Invoice> monthInvoices = groupedByMonth.get(month);
            Sheet sheet = workbook.createSheet("Tháng " + month);
            int rowIndex = 0;

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.BLUE_GREY.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setAllBorders(headerStyle);

            CellStyle cellStyle = workbook.createCellStyle();
            cellStyle.setAlignment(HorizontalAlignment.LEFT);
            cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setAllBorders(cellStyle);

            CellStyle moneyStyle = workbook.createCellStyle();
            moneyStyle.cloneStyleFrom(cellStyle);
            DataFormat format = workbook.createDataFormat();
            moneyStyle.setDataFormat(format.getFormat("#,##0 \"đ\""));

            String[] columns = {"ID", "Ngày tạo", "Khách hàng", "SĐT", "Nhân viên", "Tổng tiền", "Phương thức", "Trạng thái"};

            double totalAmount = monthInvoices.stream()
                    .mapToDouble(inv -> inv.getFinalAmount().doubleValue())
                    .sum();

            Row headerRow = sheet.createRow(rowIndex++);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            Cell totalLabel = headerRow.createCell(9);
            totalLabel.setCellValue("TỔNG CỘNG:");
            totalLabel.setCellStyle(headerStyle);

            Cell totalAmountCell = headerRow.createCell(10);
            totalAmountCell.setCellValue(totalAmount);
            totalAmountCell.setCellStyle(moneyStyle);

            sheet.autoSizeColumn(9);
            sheet.autoSizeColumn(10);

            for (Invoice inv : monthInvoices) {
                Row row = sheet.createRow(rowIndex++);

                row.createCell(0).setCellValue(inv.getId());
                row.createCell(1).setCellValue(sdf.format(inv.getCreatedAt()));
                row.createCell(2).setCellValue(inv.getCustomerName() != null ? inv.getCustomerName() : "Khách lẻ");
                row.createCell(3).setCellValue(inv.getCustomerPhone() != null ? inv.getCustomerPhone() : "Không có");
                row.createCell(4).setCellValue(inv.getStaffName() != null ? inv.getStaffName() : "Không xác định");

                Cell moneyCell = row.createCell(5);
                moneyCell.setCellValue(inv.getFinalAmount().doubleValue());
                moneyCell.setCellStyle(moneyStyle);

                row.createCell(6).setCellValue(inv.getPaymentMethod() != null ? inv.getPaymentMethod() : "Không xác định");
                row.createCell(7).setCellValue(inv.getStatus() != null ? inv.getStatus() : "Không xác định");

                for (int col = 0; col <= 7; col++) {
                    if (col != 5) row.getCell(col).setCellStyle(cellStyle);
                }
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
        }

        try (FileOutputStream out = new FileOutputStream(filePath)) {
            workbook.write(out);
            workbook.close();
            JOptionPane.showMessageDialog(null, "Xuất Excel thành công!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Lỗi khi ghi file: " + e.getMessage());
        }
    }

    private static void setAllBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
