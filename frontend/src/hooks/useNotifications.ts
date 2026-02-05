import { useEffect, useState } from 'react';
import { notificationStore } from '../store/notification.store';

export const useNotifications = () => {
  const [state, setState] = useState(notificationStore.getState());

  useEffect(() => {
    const subscription = notificationStore.state$.subscribe(setState);
    return () => subscription.unsubscribe();
  }, []);

  return {
    notifications: state.notifications,
    clearNotification: notificationStore.clearNotification,
    clearAll: notificationStore.clearAll,
  };
};
