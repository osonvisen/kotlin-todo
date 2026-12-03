alter table todo
    add column status text not null default 'NOT_STARTED'
        check (status in ('NOT_STARTED', 'IN_PROGRESS', 'SOMEDAY', 'DONE'));

update todo set status = 'DONE' where done;

alter table todo drop column done;