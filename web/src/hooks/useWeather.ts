import { useQuery } from '@tanstack/react-query';
import { getWeatherByCity, getWeatherByCoords } from '../api/weatherClient';
import { Units } from '../types';

type Mode =
  | { type: 'city'; city: string }
  | { type: 'coords'; lat: number; lon: number };

export const useWeather = (mode: Mode | undefined, lang?: string, units?: Units) => {
  return useQuery({
    queryKey: ['weather', mode, lang, units],
    queryFn: () => {
      if (!mode) {
        throw new Error('no mode provided');
      }
      if (mode.type === 'city') {
        return getWeatherByCity(mode.city, lang, units);
      }
      return getWeatherByCoords(mode.lat, mode.lon, lang, units);
    },
    enabled: Boolean(mode),
    staleTime: 1000 * 60, // 1 minute
  });
};
