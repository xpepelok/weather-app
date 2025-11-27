import axios from 'axios';
import { WeatherEntity, Units } from '../types';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
});

export const getWeatherByCity = async (city: string, lang?: string, units?: Units) => {
  const { data } = await api.get<WeatherEntity>('/current', { params: { city, lang, units } });
  return data;
};

export const getWeatherByCoords = async (lat: number, lon: number, lang?: string, units?: Units) => {
  const { data } = await api.get<WeatherEntity>('/current/by-coords', { params: { lat, lon, lang, units } });
  return data;
};
