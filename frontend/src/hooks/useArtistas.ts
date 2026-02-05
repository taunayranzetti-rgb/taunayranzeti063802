import { useEffect, useState } from 'react';
import { artistaStore } from '../store/artista.store';

export const useArtistas = () => {
  const [state, setState] = useState(artistaStore.getState());

  useEffect(() => {
    const subscription = artistaStore.state$.subscribe(setState);
    return () => subscription.unsubscribe();
  }, []);

  return state;
};
