-- Matches the schema Hibernate generated before Flyway, so existing databases are baselined at this version.
CREATE TABLE users (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    username           VARCHAR(255) NOT NULL,
    password           VARCHAR(255) NOT NULL,
    daily_calorie_goal INT,
    daily_protein_goal INT,
    daily_carb_goal    INT,
    daily_fat_goal     INT,
    PRIMARY KEY (id),
    CONSTRAINT UK_r43af9ap4edm43mmtq01oddj6 UNIQUE (username)
);

CREATE TABLE foods (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(255) NOT NULL,
    calories INT,
    protein  DOUBLE,
    carbs    DOUBLE,
    fat      DOUBLE,
    PRIMARY KEY (id)
);

CREATE TABLE consumptions (
    id        BIGINT NOT NULL AUTO_INCREMENT,
    user_id   BIGINT NOT NULL,
    food_id   BIGINT NOT NULL,
    date      DATE   NOT NULL,
    meal_type ENUM ('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK') NOT NULL,
    amount    DOUBLE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT FK19gdr6hljy3p2pcdudlgm7qgd FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT FKcfj2thnhtdrtfjk6i5v773t0v FOREIGN KEY (food_id) REFERENCES foods (id)
);
