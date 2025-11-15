-- Align bid statuses with mobile client expectations and ensure chat images column exists

alter table bids
    alter column status set default 'ACTIVE';

update bids
set status = 'ACTIVE'
where status in ('PENDING', 'NEW');

alter table messages
    add column if not exists image_data text;
