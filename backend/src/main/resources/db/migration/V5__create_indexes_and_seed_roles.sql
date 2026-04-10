create index idx_customer_addresses_customer_id on customer_addresses (customer_id);
create index idx_catalog_item_materials_catalog_item_id on catalog_item_materials (catalog_item_id);
create index idx_catalog_item_materials_material_id on catalog_item_materials (material_id);
create index idx_inventory_movements_material_id on inventory_movements (material_id);
create index idx_inventory_movements_occurred_at on inventory_movements (occurred_at);
create index idx_quotes_customer_id on quotes (customer_id);
create index idx_quotes_status on quotes (status);
create index idx_quote_items_quote_id on quote_items (quote_id);
create index idx_orders_customer_id on orders (customer_id);
create index idx_orders_status on orders (status);
create index idx_orders_due_date on orders (due_date);
create index idx_order_items_order_id on order_items (order_id);
create index idx_production_jobs_order_id on production_jobs (order_id);
create index idx_production_jobs_status on production_jobs (status);
create index idx_production_job_items_job_id on production_job_items (production_job_id);
create index idx_production_job_items_order_item_id on production_job_items (order_item_id);
create index idx_receivables_order_id on receivables (order_id);
create index idx_receivables_status on receivables (status);
create index idx_receivables_due_date on receivables (due_date);
create index idx_users_active on users (active);
create index idx_customers_name on customers (name);
create index idx_catalog_items_name on catalog_items (name);
create index idx_materials_name on materials (name);

insert into roles (id, code, description)
values
    ('5a51dba0-5114-45d0-bf36-6bf2c39a1111', 'ADMIN', 'Administrador do sistema'),
    ('a3b66535-3b0a-4c0d-88dc-3a9e1c1b2222', 'SALES', 'Atendimento comercial'),
    ('76d0d8aa-8f67-4bcf-b68f-bfe05a613333', 'PRODUCTION', 'Operacao de producao'),
    ('1d602b73-5c35-4fb6-b7d8-2f6e5d8e4444', 'FINANCE', 'Financeiro')
on conflict (code) do nothing;