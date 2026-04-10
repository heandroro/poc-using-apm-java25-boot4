insert into users (id, name, email, password_hash, active, created_at, updated_at)
values (
    '31f2ff93-6ea2-4714-897d-e2e5aa550001',
    'Administrador Inicial',
    'admin@grafica.local',
    '{noop}admin123',
    true,
    now(),
    now())
on conflict (email) do nothing;

insert into user_roles (user_id, role_id)
values (
    '31f2ff93-6ea2-4714-897d-e2e5aa550001',
    '5a51dba0-5114-45d0-bf36-6bf2c39a1111')
on conflict (user_id, role_id) do nothing;