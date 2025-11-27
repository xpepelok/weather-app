import { WeatherEntity, Units } from '../types';
import { Cloud, Droplets, Gauge, MapPin, ThermometerSun, Wind } from 'lucide-react';
import { format } from '../utils/format';
import classNames from 'classnames';
import { useTranslation } from 'react-i18next';

interface Props {
  weather: WeatherEntity;
  units: Units;
}

const formatTemp = (value: number, units: Units) => {
  const suffix = units === 'imperial' ? '°F' : units === 'standard' ? 'K' : '°C';
  return `${Math.round(value)}${suffix}`;
};

export const WeatherCard = ({ weather, units }: Props) => {
  const { t, i18n } = useTranslation();
  const windUnit =
    units === 'imperial'
      ? 'mph'
      : i18n.language === 'ru' || i18n.language === 'ua'
        ? 'м/с'
        : 'm/s';
  const pressureUnit = i18n.language === 'en' ? 'hPa' : 'гПа';

  return (
    <div className="relative overflow-hidden rounded-3xl bg-white/5 p-8 shadow-glass backdrop-blur-2xl border border-white/10">
      <div className="absolute inset-0 bg-gradient-to-br from-white/10 via-white/5 to-transparent pointer-events-none" />
      <div className="relative flex items-start justify-between gap-6">
        <div>
          <div className="flex items-center gap-2 text-sm text-slate-300">
            <MapPin size={16} />
            <span className="font-medium">{weather.location || t('weather.unknownCity')}</span>
          </div>
          <div className="mt-4 flex items-end gap-3">
            <span className="text-6xl font-semibold">{formatTemp(weather.temp, units)}</span>
            <span className="text-lg text-slate-300">
              {t('weather.feelsLike', { value: formatTemp(weather.feelsLike, units) })}
            </span>
          </div>
          <div className="mt-2 flex items-center gap-2 text-lg text-slate-200 capitalize">
            <Cloud size={18} />
            <span>{weather.description || '—'}</span>
          </div>
          <p className="mt-4 text-sm text-slate-400">
            {t('weather.timestamp', { time: format.timestamp(weather.timestampEpoch) })}
          </p>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <InfoPill
            icon={<Wind size={16} />}
            label={t('weather.wind')}
            value={`${Math.round(weather.windSpeed)} ${windUnit}`}
          />
          <InfoPill icon={<Droplets size={16} />} label={t('weather.humidity')} value={`${weather.humidity}%`} />
          <InfoPill icon={<Gauge size={16} />} label={t('weather.pressure')} value={`${weather.pressure} ${pressureUnit}`} />
          <InfoPill
            icon={<ThermometerSun size={16} />}
            label={t('weather.feelsLikeLabel')}
            value={formatTemp(weather.feelsLike, units)}
          />
        </div>
      </div>
    </div>
  );
};

const InfoPill = ({
  icon,
  label,
  value,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
}) => {
  return (
    <div className="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-slate-200 flex items-center gap-3">
      <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-white/10 text-slate-100">{icon}</div>
      <div>
        <p className="text-xs text-slate-400">{label}</p>
        <p className={classNames('font-semibold text-sm text-slate-100')}>{value}</p>
      </div>
    </div>
  );
};

export default WeatherCard;
