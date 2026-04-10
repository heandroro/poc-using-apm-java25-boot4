create table catalog_items (
    id uuid primary key,
    type varchar(20) not null,
    sku varchar(60) unique,
    name varchar(160) not null,
    description text,
    unit varchar(20) not null,
    base_price numeric(12, 2) not null,
    production_lead_days integer not null default 0,
    active boolean not null default true,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint ck_catalog_items_type check (type in ('PRODUCT', 'SERVICE')),
    constraint ck_catalog_items_base_price check (base_price >= 0),
    constraint ck_catalog_items_production_lead_days check (production_lead_days >= 0)
);

create table materials (
    id uuid primary key,
    sku varchar(60) unique,
    name varchar(160) not null,
    unit varchar(20) not null,
    current_stock numeric(12, 3) not null default 0,
    minimum_stock numeric(12, 3) not null default 0,
    average_cost numeric(12, 2) not null default 0,
    active boolean not null default true,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint ck_materials_current_stock check (current_stock >= 0),
    constraint ck_materials_minimum_stock check (minimum_stock >= 0),
    constraint ck_materials_average_cost check (average_cost >= 0)
);

create table catalog_item_materials (
    id uuid primary key,
    catalog_item_id uuid not null,
    material_id uuid not null,
    default_quantity numeric(12, 3) not null,
    created_at timestamp with time zone not null,
    constraint uq_catalog_item_materials unique (catalog_item_id, material_id),
    constraint fk_catalog_item_materials_catalog_item foreign key (catalog_item_id) references catalog_items (id) on delete restrict,
    constraint fk_catalog_item_materials_material foreign key (material_id) references materials (id) on delete restrict,
    constraint ck_catalog_item_materials_default_quantity check (default_quantity > 0)
);

create table inventory_movements (
    id uuid primary key,
    material_id uuid not null,
    type varchar(20) not null,
    quantity numeric(12, 3) not null,
    unit_cost numeric(12, 2),
    reference_type varchar(30),
    reference_id uuid,
    occurred_at timestamp with time zone not null,
    notes text,
    created_at timestamp with time zone not null,
    constraint fk_inventory_movements_material foreign key (material_id) references materials (id) on delete restrict,
    constraint ck_inventory_movements_type check (type in ('IN', 'OUT', 'ADJUSTMENT', 'RESERVATION', 'RELEASE')),
    constraint ck_inventory_movements_quantity check (quantity > 0),
    constraint ck_inventory_movements_unit_cost check (unit_cost is null or unit_cost >= 0),
    constraint ck_inventory_movements_reference_type check (
        reference_type is null or reference_type in ('ORDER', 'PRODUCTION_JOB', 'MANUAL', 'PURCHASE')
    )
);