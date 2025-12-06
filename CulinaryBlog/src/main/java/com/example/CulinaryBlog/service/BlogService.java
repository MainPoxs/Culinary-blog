package com.example.CulinaryBlog.service;

import com.example.CulinaryBlog.model.Blog;
import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.repository.BlogRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class BlogService {
    private final BlogRepository blogRepository;

    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }
    public Blog findByAuthor(Person author) {
        return blogRepository.findByAuthor(author);
    }

    public boolean saveBlog(Blog blog) {
        blogRepository.save(blog);
        return true;
    }
    public Blog findById(Integer blogId) {
        return blogRepository.findById(blogId)
                .orElseThrow(() -> new RuntimeException("Блог не найден"));
    }

    public void deleteBlog(Integer blogId) {
        blogRepository.deleteById(blogId);
    }

    public List<Blog> findAll()
    {
        return blogRepository.findAll();
    }

}
