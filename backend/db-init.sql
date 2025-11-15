-- StalStore DB bootstrap script
\set ON_ERROR_STOP on
\set dbname stalstore

SELECT 'CREATE DATABASE ' || quote_ident(:'dbname') || ' OWNER postgres'
WHERE NOT EXISTS (
    SELECT FROM pg_database WHERE datname = :'dbname'
)\gexec

\connect :dbname

\ir src/main/resources/db/migration/V1__init.sql
\ir src/main/resources/db/migration/V2__insert_sample_data.sql
\ir src/main/resources/db/migration/V4__reviews_tickets.sql
\ir src/main/resources/db/migration/V5__notifications.sql
\ir src/main/resources/db/migration/V6__price_stats.sql
\ir src/main/resources/db/migration/V7__align_dialogs_messages.sql
\ir src/main/resources/db/migration/V8__item_images_bytea.sql
\ir src/main/resources/db/migration/V9__align_lots_schema.sql
\ir src/main/resources/db/migration/V10__seed_admin_user.sql
\ir src/main/resources/db/migration/V11__update_seed_user_hash.sql
