-- Extensions
create extension if not exists pg_trgm;

-- Users and item catalog minimal schema
create table if not exists users (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    updated_at      timestamp with time zone default now() not null,
    email           varchar(255) not null unique,
    username        varchar(64) not null unique,
    password_hash   varchar(255) not null,
    role            varchar(32) not null default 'USER',
    enabled         boolean not null default true
);

create table if not exists item_catalog (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    updated_at      timestamp with time zone default now() not null,
    name            varchar(255) not null,
    slug            varchar(255) not null unique,
    category        varchar(64) not null,
    rarity          varchar(32) not null,
    description     text,
    image_thumb     text, -- thumbnail
    image_medium    text  -- medium size for item page
);

create index if not exists idx_item_catalog_category on item_catalog(category);
create index if not exists idx_item_catalog_rarity on item_catalog(rarity);
create index if not exists idx_item_catalog_name_trgm on item_catalog using gin (name gin_trgm_ops);

-- Lots table
create table if not exists lots (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    updated_at      timestamp with time zone default now() not null,
    item_id         bigint not null references item_catalog(id),
    seller_id       bigint not null references users(id),
    title           varchar(255) not null,
    description     text,
    price           decimal(10,2) not null,
    status          varchar(32) not null default 'ACTIVE',
    expires_at      timestamp with time zone,
    image_data      text
);

-- Bids table
create table if not exists bids (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    updated_at      timestamp with time zone default now() not null,
    lot_id          bigint not null references lots(id),
    bidder_id       bigint not null references users(id),
    amount          decimal(10,2) not null,
    message         text,
    status          varchar(32) not null default 'PENDING'
);

-- Dialogs table
create table if not exists dialogs (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    updated_at      timestamp with time zone default now() not null,
    lot_id          bigint references lots(id),
    participant1_id bigint not null references users(id),
    participant2_id bigint not null references users(id),
    last_message_at timestamp with time zone,
    unread_count1   integer default 0,
    unread_count2   integer default 0
);

-- Messages table
create table if not exists messages (
    id              bigserial primary key,
    created_at      timestamp with time zone default now() not null,
    dialog_id       bigint not null references dialogs(id),
    sender_id       bigint not null references users(id),
    content         text,
    image_data      text,
    is_read         boolean default false
);

create index if not exists idx_lots_seller on lots(seller_id);
create index if not exists idx_lots_item on lots(item_id);
create index if not exists idx_lots_status on lots(status);
create index if not exists idx_bids_lot on bids(lot_id);
create index if not exists idx_bids_bidder on bids(bidder_id);
create index if not exists idx_dialogs_participant1 on dialogs(participant1_id);
create index if not exists idx_dialogs_participant2 on dialogs(participant2_id);
create index if not exists idx_messages_dialog on messages(dialog_id);


