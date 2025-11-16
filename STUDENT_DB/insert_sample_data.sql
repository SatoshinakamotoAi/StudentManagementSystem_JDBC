USE studentdb;

INSERT IGNORE INTO users (username, password) VALUES
('admin', 'admin123'); -- simple plaintext password for demo (change in prod)
