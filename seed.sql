USE qlsv;
GO

-- Insert default admin user if not exists
IF NOT EXISTS (SELECT * FROM users WHERE username = 'admin')
BEGIN
    INSERT INTO users (username, password, role, status, created_at)
    VALUES ('admin', '$2y$12$ulh1be/C4qTeeh0T0Xd2UOwviywbEe/9tv7JnSEp9caeGEo8Bc7h2', 'admin', 'active', GETDATE());
END
ELSE
BEGIN
    -- Update existing admin password to the new hash
    UPDATE users SET password = '$2y$12$ulh1be/C4qTeeh0T0Xd2UOwviywbEe/9tv7JnSEp9caeGEo8Bc7h2' WHERE username = 'admin';
END
GO
