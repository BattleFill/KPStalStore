-- Ensure seeded accounts have a known password ("password")
update users
set password_hash = '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5CR1SIs7GL2/ux0xQ/7wH/7QYUi76'
where email in ('admin@stalstore.app', 'support@stalstore.app');
