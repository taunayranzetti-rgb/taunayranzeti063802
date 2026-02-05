import { BehaviorSubject } from 'rxjs';
import type { WebSocketMessage } from '../types';

interface NotificationState {
  notifications: WebSocketMessage[];
}

const initialState: NotificationState = {
  notifications: [],
};

const notificationSubject = new BehaviorSubject<NotificationState>(initialState);

export const notificationStore = {
  state$: notificationSubject.asObservable(),

  getState: () => notificationSubject.getValue(),

  addNotification: (notification: WebSocketMessage) => {
    const state = notificationSubject.getValue();
    notificationSubject.next({
      notifications: [notification, ...state.notifications].slice(0, 10),
    });
  },

  clearNotification: (index: number) => {
    const state = notificationSubject.getValue();
    const notifications = state.notifications.filter((_, i) => i !== index);
    notificationSubject.next({ notifications });
  },

  clearAll: () => {
    notificationSubject.next(initialState);
  },
};
