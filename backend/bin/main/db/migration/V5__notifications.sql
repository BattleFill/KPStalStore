-- Subscriptions and notification events

create table if not exists subscriptions (
    id               bigserial primary key,
    created_at       timestamptz not null default now(),
    user_id          bigint not null references users(id),
    type             varchar(32) not null, -- ITEM_NEW, PRICE_BELOW, LOT_UPDATE
    item_id          bigint,
    lot_id           bigint,
    price_threshold  numeric(12,2),
    channel          varchar(16) not null default 'INAPP' -- INAPP | EMAIL | PUSH
);

create index if not exists idx_subscriptions_user on subscriptions(user_id);
create index if not exists idx_subscriptions_item on subscriptions(item_id);
create index if not exists idx_subscriptions_lot on subscriptions(lot_id);

create table if not exists notification_events (
    id               bigserial primary key,
    created_at       timestamptz not null default now(),
    type             varchar(32) not null, -- BID_PLACED, LOT_RESERVED, LOT_SOLD, LOT_CANCELLED
    user_id          bigint not null references users(id),
    payload          text,
    status           varchar(16) not null default 'QUEUED' -- QUEUED | SENT | FAILED
);

create index if not exists idx_notif_events_user on notification_events(user_id);
create index if not exists idx_notif_events_status on notification_events(status);









