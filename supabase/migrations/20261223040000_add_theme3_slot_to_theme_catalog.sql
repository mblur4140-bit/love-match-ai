-- Add the numbered Theme 3 destination slot to the server-managed theme catalog.
-- The actual presentation is resolved by private.world_theme_slot_copies; before a copy,
-- this slot safely falls back to the standard world palette.
insert into private.theme_catalog (
    id, display_name, description, design_tokens,
    lifecycle_status, is_builtin, is_fallback, version
) values (
    'theme3',
    'LOVE MATCH · 테마 3 복사 슬롯',
    '테마 2 등 다른 게시된 디자인을 복사해 적용하는 대상 슬롯입니다.',
    jsonb_build_object(
        'palette', jsonb_build_object(
            'primary', '#31594A',
            'primaryDark', '#203F35',
            'primarySoft', '#E6EEE8',
            'secondary', '#B58A58',
            'secondaryInk', '#5C4630',
            'background', '#F5F3EE',
            'surface', '#FFFEFC',
            'surfaceSoft', '#ECEAE3',
            'ink', '#202A26',
            'muted', '#68716B',
            'outline', '#E2E0D8'
        ),
        'presentation', jsonb_build_object(
            'style', 'editorial',
            'shape', 'soft',
            'navigation', 'focused',
            'motion', 'minimal'
        )
    ),
    'published',
    true,
    false,
    1
)
on conflict (id) do nothing;
