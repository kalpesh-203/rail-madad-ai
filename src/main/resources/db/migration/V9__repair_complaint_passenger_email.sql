-- Repair complaint ownership rows written while the JWT principal was the User
-- entity instead of the authenticated email address.
UPDATE complaints c
SET passenger_email = u.email
FROM users u
WHERE c.passenger_id = u.id
  AND c.passenger_email LIKE 'com.railmadad.entity.user@%';
