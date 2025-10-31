package Controllers;

import DTO.Blog;
import Services.BlogDAO;

import java.util.List;

public class BlogStaffController {
    private BlogDAO dao;

    public BlogStaffController() {
        dao = new BlogDAO();
    }

    public void searchBlog(String keyword) {
        dao.search(keyword);
    }

    public void sortBlogs() {
        dao.sortByTitle();
    }

    public List<Blog> loadAllBlogs() {
        return dao.getAllBlogs();
    }
}
