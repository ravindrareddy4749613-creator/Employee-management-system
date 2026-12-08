import { useCallback, useEffect, useState } from 'react';
import { errorMessage } from '../services/api.js';

/**
 * Calls an async function when the component mounts and exposes { data, error, loading, reload }.
 * The function passed in must be stable (a service method or a useCallback).
 */
export function useFetch(fn) {
  const [state, setState] = useState({ data: null, error: '', loading: true });

  const run = useCallback(async () => {
    setState((s) => ({ ...s, loading: true, error: '' }));
    try {
      setState({ data: await fn(), error: '', loading: false });
    } catch (err) {
      setState({ data: null, error: errorMessage(err), loading: false });
    }
  }, [fn]);

  useEffect(() => {
    run();
  }, [run]);

  return { ...state, reload: run };
}
