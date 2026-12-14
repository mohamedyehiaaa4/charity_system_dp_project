INSERT OR IGNORE INTO users (name, email, role, preferred_channel)
VALUES ('Admin', 'admin@fooddonation.org', 'ADMIN', 'IN_APP');

INSERT OR IGNORE INTO users (name, email, phone, role, preferred_channel)
VALUES ('Sample Volunteer', 'volunteer@fooddonation.org', '01000000000', 'VOLUNTEER', 'IN_APP');

INSERT OR IGNORE INTO volunteer_profiles (user_id, skills, availability)
SELECT id, 'DRIVER,PACKER', 'Weekends' FROM users WHERE email = 'volunteer@fooddonation.org';
