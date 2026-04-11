alter table receivables
    add column paid_amount numeric(12, 2) not null default 0;

alter table receivables
    add constraint ck_receivables_paid_amount
        check (paid_amount >= 0 and paid_amount <= amount);