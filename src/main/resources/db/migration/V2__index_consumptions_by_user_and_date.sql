-- Daily and monthly views always filter by user and date.
CREATE INDEX idx_consumptions_user_date ON consumptions (user_id, date);
