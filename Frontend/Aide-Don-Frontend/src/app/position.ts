import { Position } from './models';

/** Position GPS du navigateur, ou null si elle est refusée ou trop longue à obtenir (un SOS ne doit pas attendre). */
export function maPosition(maxMs = 5000): Promise<Position | null> {
  return new Promise((resolve) => {
    if (!navigator.geolocation) return resolve(null);
    setTimeout(() => resolve(null), maxMs);
    navigator.geolocation.getCurrentPosition(
      (p) => resolve({ latitude: p.coords.latitude, longitude: p.coords.longitude }),
      () => resolve(null),
      { timeout: maxMs },
    );
  });
}
