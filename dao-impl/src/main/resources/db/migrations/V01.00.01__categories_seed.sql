-- The categories a seller chooses from.
--
-- They are reference data rather than anybody's content: the platform owns them, no endpoint
-- creates them, and a deployment without them has a working assignment API and nothing to
-- assign into. That is what makes a migration the right place for these rows and the wrong
-- place for a product.
--
-- The identifications are fixed rather than generated, so that every environment names the same
-- category by the same identification and a client may hard-code one. They are written with
-- UUID_TO_BIN and no second argument: the swapping form rearranges the time fields of a version
-- 1 UUID to make it sort well, and these are version 7, which already sorts.
--
-- created_by_id and updated_by_id are NOT NULL and there is no person behind these rows, so they
-- carry the nil UUID. The column asked for an actor and the honest answer is that there is none.

INSERT INTO `categories` (`id`, `created_by_id`, `updated_by_id`, `name`, `description`, `status`)
VALUES (UUID_TO_BIN('01940000-0000-7000-8000-000000000001'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Electronics',
        'Phones, computers, audio and anything else that needs charging.',
        'ACTIVE'),

       (UUID_TO_BIN('01940000-0000-7000-8000-000000000002'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Home and Kitchen',
        'Furniture, cookware, storage and the small appliances that live on a worktop.',
        'ACTIVE'),

       (UUID_TO_BIN('01940000-0000-7000-8000-000000000003'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Sports and Outdoors',
        'Equipment for training, cycling, camping and everything done outside on purpose.',
        'ACTIVE'),

       (UUID_TO_BIN('01940000-0000-7000-8000-000000000004'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Books',
        'Printed and bound, fiction and otherwise.',
        'ACTIVE'),

       (UUID_TO_BIN('01940000-0000-7000-8000-000000000005'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Toys and Games',
        'Building sets, board games, puzzles and the things that come with small parts.',
        'ACTIVE'),

       (UUID_TO_BIN('01940000-0000-7000-8000-000000000006'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        UUID_TO_BIN('00000000-0000-0000-0000-000000000000'),
        'Clothing',
        'Everything worn, in every size.',
        'ACTIVE');
