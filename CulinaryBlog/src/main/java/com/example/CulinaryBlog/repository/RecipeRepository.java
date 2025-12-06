package com.example.CulinaryBlog.repository;
import com.example.CulinaryBlog.model.Person;
import com.example.CulinaryBlog.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Integer> {
    //JPQL запросы (использует Spring Data JPA)
    @Query("SELECT r FROM Recipe r LEFT JOIN FETCH r.comments")
    List<Recipe> findAllWithComments();

    //получения рецептов с вычислением среднего рейтинга
    @Query(value = """
    SELECT r.* FROM recipes r
    INNER JOIN ratings rat ON r.id = rat.recipe_id
    GROUP BY r.id
    ORDER BY AVG(rat.score) DESC
    LIMIT 10
    """, nativeQuery = true)
    List<Recipe> findTopRatedRecipes();

    @Query("SELECT r FROM Recipe r LEFT JOIN FETCH r.ratings")
    List<Recipe> findAllWithRatings();

    //нахождение среднего по рейтингам
    @Query("SELECT r, AVG(rat.score) FROM Recipe r " +
            "JOIN r.ratings rat " +
            "JOIN r.author a " +
            "GROUP BY r.id, a.id")
    List<Object[]> findRecipeAvg();

    @Query(value = "SELECT * FROM recipes" +
            " ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<Recipe> findRandomRecipes(@Param("limit") int limit);

    List<Recipe> findByTitleContainingIgnoreCase(String title);
}
