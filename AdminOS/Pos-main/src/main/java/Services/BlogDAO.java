package Services;

import DTO.Blog;
import Utils.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class BlogDAO {

    public List<Blog> getAllBlogs() {
        List<Blog> blogs = new ArrayList<>();
        String sql = "SELECT * FROM blog";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                blogs.add(new Blog(
                        rs.getInt("blog_id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("author"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getTimestamp("updated_at").toLocalDateTime(),
                        rs.getBoolean("is_published")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi lấy danh sách blog", e);
        }
        return blogs;
    }

    public void add(Blog blog) {
        String sql = "INSERT INTO blog (title, content, author, is_published) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, blog.getTitle());
            pstmt.setString(2, blog.getContent());
            pstmt.setString(3, blog.getAuthor());
            pstmt.setBoolean(4, blog.getIsPublished());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thêm blog", e);
        }
    }

    public void update(Blog blog) {
        String sql = "UPDATE blog SET title = ?, content = ?, author = ?, is_published = ? WHERE blog_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, blog.getTitle());
            pstmt.setString(2, blog.getContent());
            pstmt.setString(3, blog.getAuthor());
            pstmt.setBoolean(4, blog.getIsPublished());
            pstmt.setInt(5, blog.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi cập nhật blog", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM blog WHERE blog_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi xóa blog", e);
        }
    }

    public List<Blog> search(String keyword) {
        List<Blog> blogs = new ArrayList<>();
        String sql = """
            SELECT * FROM blog 
            WHERE LOWER(title) LIKE ? 
            OR LOWER(content) LIKE ? 
            OR LOWER(author) LIKE ? 
            OR CAST(blog_id AS CHAR) LIKE ?
            OR LOWER(DATE_FORMAT(created_at, '%d-%m-%Y %H:%i:%s')) LIKE ?
            OR LOWER(DATE_FORMAT(updated_at, '%d-%m-%Y %H:%i:%s')) LIKE ?
            OR LOWER(CASE WHEN is_published THEN 'Có' ELSE 'Không' END) LIKE ?
        """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + keyword.toLowerCase() + "%";
            for (int i = 1; i <= 7; i++) {
                pstmt.setString(i, searchPattern);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    blogs.add(new Blog(
                            rs.getInt("blog_id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("author"),
                            rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getTimestamp("updated_at").toLocalDateTime(),
                            rs.getBoolean("is_published")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm kiếm blog", e);
        }
        return blogs;
    }

    public List<Blog> sortByTitle() {
        List<Blog> blogs = getAllBlogs();
        return blogs.stream()
                .sorted(Comparator.comparing(Blog::getIsPublished))
                .collect(Collectors.toList());
    }

    public void clear() {
        String sql = "TRUNCATE TABLE blog";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi xóa tất cả blog", e);
        }
    }
}