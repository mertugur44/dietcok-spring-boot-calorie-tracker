package com.calorie.tracker.repository;

import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/** A food is visible to a user when it is shared or was added by that user. */
public interface FoodRepository extends JpaRepository<Food, Long> {

    @Query("""
            select f from Food f
            where (f.owner is null or f.owner = :user)
              and lower(f.name) like lower(concat('%', :#{escape(#name)}, '%')) escape :#{escapeCharacter()}
            order by f.name""")
    List<Food> searchVisible(User user, String name);

    @Query("select f from Food f where f.id = :id and (f.owner is null or f.owner = :user)")
    Optional<Food> findVisibleById(Long id, User user);

    @Query("select count(f) > 0 from Food f where f.name = :name and (f.owner is null or f.owner = :user)")
    boolean existsVisibleByName(String name, User user);

    List<Food> findByOwnerOrderByName(User owner);

    Optional<Food> findByIdAndOwner(Long id, User owner);
}
