package com.example.Reponse;

import com.example.DTO.Category;

import java.util.List;

public class CategoryResponse {
    private int status;
    private String message;
    private List<Category> data;

    // getters & setters
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<Category> getData() { return data; }
    public void setData(List<Category> data) { this.data = data; }
}
