package com.example.CulinaryBlog.repository;

import com.example.CulinaryBlog.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<Person, Integer> {
    //fetch = FetchType.LAZY
    //JPQL - запрос. При загрузке пользователя его роль будет загружена сразу,
    //в рамках одной транзакции и сессии Hibernate
    @Query("SELECT p FROM Person p JOIN FETCH p.role WHERE p.username = :username")
    Person findByUsername(@Param("username") String username);
}
