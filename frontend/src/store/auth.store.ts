import { BehaviorSubject } from 'rxjs';

interface AuthState {
  isAuthenticated: boolean;
  username: string | null;
}

const getInitialState = (): AuthState => {
  const savedUsername = localStorage.getItem('username');
  const hasToken = localStorage.getItem('accessToken') !== null;

  if (savedUsername && hasToken) {
    return { isAuthenticated: true, username: savedUsername };
  }
  return { isAuthenticated: false, username: null };
};

const authSubject = new BehaviorSubject<AuthState>(getInitialState());

export const authStore = {
  state$: authSubject.asObservable(),

  getState: () => authSubject.getValue(),

  setAuthenticated: (username: string) => {
    localStorage.setItem('username', username);
    authSubject.next({ isAuthenticated: true, username });
  },

  logout: () => {
    localStorage.removeItem('username');
    authSubject.next({ isAuthenticated: false, username: null });
  },
};
