-- Daily price statistics per item

create table if not exists price_stats_daily (
    id               bigserial primary key,
    item_id          bigint not null references item_catalog(id),
    day              date not null,
    min_price        numeric(12,2) not null,
    avg_price        numeric(12,2) not null,
    max_price        numeric(12,2) not null,
    volume           int not null default 0,
    unique (item_id, day)
);

create index if not exists idx_price_stats_item_day on price_stats_daily(item_id, day desc);









