-- Ensure image columns use bytea to match JPA entities
alter table if exists item_catalog
    alter column image_thumb type bytea using
        case when image_thumb is null then null else decode(encode(image_thumb::bytea, 'escape'), 'escape') end;

alter table if exists item_catalog
    alter column image_medium type bytea using
        case when image_medium is null then null else decode(encode(image_medium::bytea, 'escape'), 'escape') end;
