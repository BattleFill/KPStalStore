-- Seed default admin/support accounts for testing
insert into users (email, username, password_hash, role)
values ('admin@stalstore.app', 'admin', '$2a$10$Dow1Rjurx8WcN6iYG3PaY.29Qa.MzlmK8t2uQ6Xo8XzYxymNEwGVm', 'ADMIN')
on conflict (email) do nothing;

insert into users (email, username, password_hash, role)
values ('support@stalstore.app', 'support', '$2a$10$Dow1Rjurx8WcN6iYG3PaY.29Qa.MzlmK8t2uQ6Xo8XzYxymNEwGVm', 'SUPPORT')
on conflict (email) do nothing;
