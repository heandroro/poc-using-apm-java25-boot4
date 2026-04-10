create table production_jobs (
    id uuid primary key,
    order_id uuid not null,
    status varchar(20) not null,
    planned_start_at timestamp with time zone,
    planned_end_at timestamp with time zone,
    started_at timestamp with time zone,
    finished_at timestamp with time zone,
    notes text,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint fk_production_jobs_order foreign key (order_id) references orders (id) on delete restrict,
    constraint ck_production_jobs_status check (status in ('PENDING', 'STARTED', 'PAUSED', 'FINISHED', 'CANCELLED'))
);

create table production_job_items (
    id uuid primary key,
    production_job_id uuid not null,
    order_item_id uuid not null,
    status varchar(20) not null,
    quantity_planned numeric(12, 3) not null,
    quantity_done numeric(12, 3) not null default 0,
    notes text,
    constraint fk_production_job_items_job foreign key (production_job_id) references production_jobs (id) on delete restrict,
    constraint fk_production_job_items_order_item foreign key (order_item_id) references order_items (id) on delete restrict,
    constraint ck_production_job_items_status check (status in ('PENDING', 'IN_PROGRESS', 'DONE', 'CANCELLED')),
    constraint ck_production_job_items_quantity_planned check (quantity_planned > 0),
    constraint ck_production_job_items_quantity_done check (quantity_done >= 0)
);

create table receivables (
    id uuid primary key,
    order_id uuid not null,
    installment_number integer not null,
    status varchar(20) not null,
    issue_date date not null,
    due_date date not null,
    paid_at timestamp with time zone,
    amount numeric(12, 2) not null,
    payment_method varchar(40),
    notes text,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null,
    constraint uq_receivables_order_installment unique (order_id, installment_number),
    constraint fk_receivables_order foreign key (order_id) references orders (id) on delete restrict,
    constraint ck_receivables_status check (status in ('PENDING', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'CANCELLED')),
    constraint ck_receivables_installment_number check (installment_number > 0),
    constraint ck_receivables_amount check (amount >= 0)
);