export type Units = 'standard' | 'metric' | 'imperial';

export interface WeatherEntity {
  location: string;
  temp: number;
  feelsLike: number;
  pressure: number;
  humidity: number;
  windSpeed: number;
  description: string;
  timestampEpoch: number;
}
