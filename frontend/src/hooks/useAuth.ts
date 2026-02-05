import { useEffect, useState } from 'react';
import { authStore } from '../store/auth.store';

export const useAuth = () => {
  const [state, setState] = useState(authStore.getState());

  useEffect(() => {
    const subscription = authStore.state$.subscribe(setState);
    return () => subscription.unsubscribe();
  }, []);

  return state;
};
