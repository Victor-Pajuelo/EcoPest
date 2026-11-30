-- PostgreSQL. Aplicar solo tras respaldar la base de destino.
-- Agrega la relacion de 10A cuando falta. Las cuentas existentes conservan sus valores.
BEGIN;
SET LOCAL lock_timeout = '5s';

ALTER TABLE public.users ADD COLUMN IF NOT EXISTS id_business_entity bigint;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint AS c
        JOIN pg_attribute AS source_column
          ON source_column.attrelid = c.conrelid AND c.conkey = ARRAY[source_column.attnum]
        JOIN pg_attribute AS target_column
          ON target_column.attrelid = c.confrelid AND c.confkey = ARRAY[target_column.attnum]
        WHERE c.contype = 'f'
          AND c.convalidated
          AND c.conrelid = 'public.users'::regclass
          AND c.confrelid = 'public.business_entities'::regclass
          AND source_column.attname = 'id_business_entity'
          AND target_column.attname = 'id_business_entity'
    ) THEN
        ALTER TABLE public.users
            ADD CONSTRAINT fk_ecopest_user_business_entity_10a
            FOREIGN KEY (id_business_entity)
            REFERENCES public.business_entities (id_business_entity);
    END IF;
END $$;
COMMIT;
