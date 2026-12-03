create table project (
    id              integer         generated always as identity primary key,
    name            text            not null,
    parent_id       integer         references project (id) on delete cascade,
    level           integer         not null check (level between 1 and 3)
);


create table todo (
    id              integer         generated always as identity primary key,
    title           text            not null,
    done            boolean         not null default false,
    project_id      integer         references project (id) on delete cascade
);