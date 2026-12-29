package com.calorie.tracker.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private Integer dailyCalorieGoal;

    private Integer dailyProteinGoal;
    private Integer dailyCarbGoal;
    private Integer dailyFatGoal;

    public User(String username, String password, Integer dailyCalorieGoal) {
        this.username = username;
        this.password = password;
        this.dailyCalorieGoal = dailyCalorieGoal;
    }

    public boolean exceedsCalorieGoal(int calories) {
        return dailyCalorieGoal != null && calories > dailyCalorieGoal;
    }
}
