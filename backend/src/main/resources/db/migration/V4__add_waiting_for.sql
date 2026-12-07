alter table todo drop constraint todo_status_check;
alter table todo add constraint todo_status_check
    check (status in ('NOT_STARTED', 'IN_PROGRESS', 'WAITING', 'SOMEDAY', 'DONE'));

alter table todo
    add column waiting_for  text,
    add column follow_up_on date;

alter table todo add constraint todo_waiting_needs_follow_up
    check (status <> 'WAITING' or follow_up_on is not null);