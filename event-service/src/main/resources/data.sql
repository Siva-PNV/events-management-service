INSERT INTO events (event_title, event_date, location, details, created_at) VALUES
 ('AI Symposium', '2025-12-10', 'Auditorium', 'Talks on latest AI research', CURRENT_TIMESTAMP),
 ('Past Alumni Meetup', '2025-10-01', 'Conference Hall', 'Networking with alumni', CURRENT_TIMESTAMP),
 ('Winter Coding Bootcamp', '2026-01-15', 'Lab 3', 'Intensive coding sessions', CURRENT_TIMESTAMP),
 ('Career Fair', '2025-12-02', 'Main Hall', 'Company booths and interviews', CURRENT_TIMESTAMP);

-- Insert admin user (username: admin, password: admin123)
INSERT INTO admin_users (username, password, created_at, created_by) VALUES ('admin', '$2a$10$Dow1WmBz6Y3uQyWw6sQ0re0hXz1kF6QzVf2nYzQk5N4YdI7QGqH2C', CURRENT_TIMESTAMP, 'system');