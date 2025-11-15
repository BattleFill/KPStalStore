create table if not exists item_category_options (
    id          bigserial primary key,
    created_at  timestamptz not null default now(),
    updated_at  timestamptz not null default now(),
    label       varchar(128) not null,
    code        varchar(64) not null unique,
    category    varchar(64) not null,
    rarity      varchar(32) not null,
    description text
);

insert into item_category_options (label, code, category, rarity, description)
values
    ('Оружие · Обычное', 'weapon_common', 'WEAPON', 'COMMON', 'Базовые образцы оружия'),
    ('Оружие · Редкое', 'weapon_rare', 'WEAPON', 'RARE', 'Редкие экземпляры'),
    ('Оружие · Эпическое', 'weapon_epic', 'WEAPON', 'EPIC', 'Эпические образцы'),
    ('Броня · Общая', 'armor_common', 'ARMOR', 'COMMON', 'Базовая броня'),
    ('Гаджеты · Легендарные', 'gadget_legendary', 'GADGET', 'LEGENDARY', 'Уникальные гаджеты')
on conflict (code) do nothing;
