create table inbox_item (
    id      integer         generated always as identity primary key,
    title   text            not null,
    captured_at timestamptz not null
);