package com.example.CulinaryBlog.repository;

import com.example.CulinaryBlog.model.Blog;
import com.example.CulinaryBlog.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Integer> {
    Blog findByAuthor(Person author);

}