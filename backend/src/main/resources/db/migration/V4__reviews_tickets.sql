-- Reviews and tickets (complaints)

create table if not exists reviews (
    id               bigserial primary key,
    created_at       timestamptz not null default now(),
    author_user_id   bigint not null references users(id),
    target_user_id   bigint not null references users(id),
    rating           int not null check (rating between 1 and 5),
    comment          text
);

create index if not exists idx_reviews_target on reviews(target_user_id);

create table if not exists tickets (
    id               bigserial primary key,
    created_at       timestamptz not null default now(),
    updated_at       timestamptz not null default now(),
    author_user_id   bigint not null references users(id),
    target_user_id   bigint,
    lot_id           bigint,
    message_id       bigint,
    type             varchar(32) not null, -- LOT | USER | MESSAGE
    status           varchar(32) not null default 'OPEN', -- OPEN | IN_PROGRESS | RESOLVED | REJECTED
    description      text
);

create index if not exists idx_tickets_status on tickets(status);









