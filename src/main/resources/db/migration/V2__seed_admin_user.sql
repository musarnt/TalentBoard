-- V2: Seed default admin user
-- Credentials: admin@talentboard.com / Admin123!

INSERT INTO users (first_name, last_name, email, password, role, active)
VALUES (
    'Admin',
    'TalentBoard',
    'admin@talentboard.com',
    '$2b$10$gd427RrI535/ShJvN00nZub9TLUno1rAiSzr.wll.M3TIXEZ3BEyO',
    'ADMIN',
    TRUE
);
