package Controllers;

import DTO.Blog;
import Services.BlogDAO;
import Views.Blog.BlogView;

import java.util.List;

public class BlogController {
    private BlogDAO dao;
    private BlogView view;

    public BlogController(BlogView view) {
        this.dao = new BlogDAO();
        this.view = view;
    }

    public List<Blog> loadAllBlogs() {
        return dao.getAllBlogs();
    }

    public void addBlog(String title, String content, String author, boolean isPublished) {
        dao.add(new Blog(0, title, content, author, null, null, isPublished));
        view.loadTable(dao.getAllBlogs());
    }

    public void updateBlog(int id, String title, String content, String author, boolean isPublished) {
        dao.update(new Blog(id, title, content, author, null, null, isPublished));
        view.loadTable(dao.getAllBlogs());
    }

    public void deleteBlog(int id) {
        dao.delete(id);
        view.loadTable(dao.getAllBlogs());
    }

    public void searchBlog(String keyword) {
        view.loadTable(dao.search(keyword));
    }

    public void sortBlogs() {
        view.loadTable(dao.sortByTitle());
    }

    public void reset() {
        view.loadTable(dao.getAllBlogs());
    }
}