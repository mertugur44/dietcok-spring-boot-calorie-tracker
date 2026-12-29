-- Foods without a user are shared by everyone; the others are visible only to their owner.
ALTER TABLE foods
    ADD COLUMN user_id BIGINT NULL;

ALTER TABLE foods
    ADD CONSTRAINT fk_foods_user FOREIGN KEY (user_id) REFERENCES users (id),
    ADD CONSTRAINT uk_foods_user_name UNIQUE (user_id, name);
