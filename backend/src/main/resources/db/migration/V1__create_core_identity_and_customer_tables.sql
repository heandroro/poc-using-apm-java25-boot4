create table users (
    id uuid primary key,
    name varchar(120) not null,
    email varchar(180) not null unique,
    password_hash varchar(255) not null,
    active boolean not null default true,
    last_login_at timestamp with time zone,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table roles (
    id uuid primary key,
    code varchar(50) not null unique,
    description varchar(180) not null
);

create table user_roles (
    user_id uuid not null,
    role_id uuid not null,
    primary key (user_id, role_id),
    constraint fk_user_roles_user foreign key (user_id) references users (id) on delete restrict,
    constraint fk_user_roles_role foreign key (role_id) references roles (id) on delete restrict
);

create table customers (
    id uuid primary key,
    type varchar(20) not null,
    name varchar(160) not null,
    trade_name varchar(160),
    document varchar(20) unique,
    email varchar(180),
    phone varchar(30),
    mobile_phone varchar(30),
    notes text,
    active boolean not null default true,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint ck_customers_type check (type in ('PERSON', 'COMPANY'))
);

create table customer_addresses (
    id uuid primary key,
    customer_id uuid not null,
    label varchar(60) not null,
    street varchar(180) not null,
    number varchar(20) not null,
    complement varchar(80),
    district varchar(80) not null,
    city varchar(80) not null,
    state varchar(2) not null,
    zip_code varchar(10) not null,
    is_primary boolean not null default false,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint fk_customer_addresses_customer foreign key (customer_id) references customers (id) on delete restrict
);