-- Align dialogs/messages schema with JPA entities

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_name = 'dialogs' and column_name = 'participant1_id'
    ) then
        execute 'alter table dialogs rename column participant1_id to user_a_id';
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_name = 'dialogs' and column_name = 'participant2_id'
    ) then
        execute 'alter table dialogs rename column participant2_id to user_b_id';
    end if;
end$$;

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_name = 'messages' and column_name = 'sender_id'
    ) then
        execute 'alter table messages rename column sender_id to sender_user_id';
    end if;

    if exists (
        select 1 from information_schema.columns
        where table_name = 'messages' and column_name = 'content'
    ) then
        execute 'alter table messages rename column content to body';
    end if;
end$$;
