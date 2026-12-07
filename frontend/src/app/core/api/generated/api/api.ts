export * from './inbox-controller.service';
import { InboxControllerService } from './inbox-controller.service';
export * from './todo-controller.service';
import { TodoControllerService } from './todo-controller.service';
export const APIS = [InboxControllerService, TodoControllerService];
