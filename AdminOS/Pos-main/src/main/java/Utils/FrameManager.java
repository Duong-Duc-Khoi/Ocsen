package Utils;

import Views.Auth.AccountFrame;
import Views.Auth.LoginFrame;
import Views.Auth.RegisterFrame;
import Views.Blog.BlogView;
import Views.Blog.BlogStaffView;
import Views.Categories.CategoryFrame;
import Views.Customer.CustomerFrame;
import Views.Products.ProductFrame;
import Views.Sales.InvoiceSearchFrame;
import Views.Sales.SaleFrame;
import Views.Statistical.InventoryListView;
import Views.Statistical.SalesView;
import Views.Statistical.StatisticView;
import Views.Supplier.SupplierFrame;

public class FrameManager {
    private static LoginFrame loginFrame;
    private static RegisterFrame registerFrame;
    private static AccountFrame accountFrame;
    private static CustomerFrame customerFrame;
    private static ProductFrame productFrame;
    private static SaleFrame saleFrame;
    private static InvoiceSearchFrame invoiceSearchFrame;
    private static SupplierFrame supplierFrame;
    private static CategoryFrame categoryFrame;
    private static InventoryListView inventoryListView;
    private static SalesView salesView;
    private static StatisticView statisticView;
    private static BlogView blogView;
    private static BlogStaffView blogStaffView;

    public static void showAccountFrame() {
        if (accountFrame == null || !accountFrame.isDisplayable()) {
            accountFrame = new AccountFrame();
        }
        accountFrame.setVisible(true);
        accountFrame.toFront();
    }

    public static void showCusomerFrame() {
        if (customerFrame == null || !customerFrame.isDisplayable()) {
            customerFrame = new CustomerFrame();
        }
        customerFrame.setVisible(true);
        customerFrame.toFront();
    }

    public static void showProductsFrame() {
        if (productFrame == null || !productFrame.isDisplayable()) {
            productFrame = new ProductFrame();
        }
        productFrame.setVisible(true);
        productFrame.toFront();
    }

    public static void showSaleFrame() {
        if (saleFrame == null || !saleFrame.isDisplayable()) {
            saleFrame = new SaleFrame();
        }
        saleFrame.setVisible(true);
        saleFrame.toFront();
    }

    public static void showInvoiceSearchFrame() {
        if (invoiceSearchFrame == null || !invoiceSearchFrame.isDisplayable()) {
            invoiceSearchFrame = new InvoiceSearchFrame();
        }
        invoiceSearchFrame.setVisible(true);
        invoiceSearchFrame.toFront();
    }

    public static void showCategoryFrame() {
        if (categoryFrame == null || !categoryFrame.isDisplayable()) {
            categoryFrame = new CategoryFrame();
        }
        categoryFrame.setVisible(true);
        categoryFrame.toFront();
    }

    public static void showSupplierFrame() {
        if (supplierFrame == null || !supplierFrame.isDisplayable()) {
            supplierFrame = new SupplierFrame();
        }
        supplierFrame.setVisible(true);
        supplierFrame.toFront();
    }

    public static void showStatisticsFrame() {
        if (statisticView == null || !statisticView.isDisplayable()) {
            statisticView = new StatisticView();
        }
        statisticView.setVisible(true);
        statisticView.toFront();
    }

    public static void showInventoryListView() {
        if (inventoryListView == null || !inventoryListView.isDisplayable()) {
            inventoryListView = new InventoryListView();
        }
        inventoryListView.setVisible(true);
        inventoryListView.toFront();
    }

    public static void showSalesView() {
        if (salesView == null || !salesView.isDisplayable()) {
            if (salesView == null || !salesView.isDisplayable()) {
                salesView = new SalesView();
            }
            salesView.setVisible(true);
            salesView.toFront();
        }
    }

    public static void showBlogView() {
        if (blogView == null || !blogView.isDisplayable()) {
            blogView = new BlogView();
        }
        blogView.setVisible(true);
        blogView.toFront();
    }

    public static void showBlogViewStaff() {
        if (blogStaffView == null || !blogStaffView.isDisplayable()) {
            blogStaffView = new BlogStaffView();
        }
        blogStaffView.setVisible(true);
        blogStaffView.toFront();
    }

    public static void showLoginFrame() {
        if (loginFrame == null || !loginFrame.isDisplayable()) {
            loginFrame = new LoginFrame();
        }
        loginFrame.setVisible(true);
        loginFrame.toFront();
    }

    public static void showRegisterFrame() {
        if (registerFrame == null || !registerFrame.isDisplayable()) {
            registerFrame = new RegisterFrame();
        }
        registerFrame.setVisible(true);
        registerFrame.toFront();
    }


    public static void closeAll() {
        if (accountFrame != null) accountFrame.dispose();
        if (customerFrame != null) customerFrame.dispose();
        if (productFrame != null) productFrame.dispose();
        if (saleFrame != null) saleFrame.dispose();
        if (salesView != null) salesView.dispose();
        if (supplierFrame != null) supplierFrame.dispose();
        if (inventoryListView != null) inventoryListView.dispose();
        if (statisticView != null) statisticView.dispose();
        if (blogView != null) blogView.dispose();
        if (blogStaffView != null) blogStaffView.dispose();
    }
}
