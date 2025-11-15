-- Align lots table with current JPA entity mapping

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_name = 'lots' and column_name = 'seller_id'
    ) then
        execute 'alter table lots rename column seller_id to seller_user_id';
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_name = 'lots' and column_name = 'price'
    ) then
        execute 'alter table lots rename column price to price_fixed';
    end if;
end$$;

alter table lots
    add column if not exists is_auction boolean,
    add column if not exists min_price numeric(10,2),
    add column if not exists bid_step numeric(10,2),
    add column if not exists reserved_until timestamptz;

update lots set is_auction = coalesce(is_auction, true);
alter table lots alter column is_auction set not null;
alter table lots alter column is_auction set default true;

update lots set bid_step = coalesce(bid_step, 1);
alter table lots alter column bid_step set not null;
alter table lots alter column bid_step set default 1;
