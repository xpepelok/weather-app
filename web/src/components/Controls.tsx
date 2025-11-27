import { Globe2, Map, Search, Thermometer, LocateFixed } from 'lucide-react';
import { Units } from '../types';
import classNames from 'classnames';
import { useTranslation } from 'react-i18next';

interface Props {
  city: string;
  onCityChange: (city: string) => void;
  onSubmitCity: () => void;
  onGeo: () => void;
  lang: string;
  onLangChange: (lang: string) => void;
  units: Units;
  onUnitsChange: (units: Units) => void;
}

export const Controls = ({
  city,
  onCityChange,
  onSubmitCity,
  onGeo,
  lang,
  onLangChange,
  units,
  onUnitsChange,
}: Props) => {
  const { t } = useTranslation();

  const languages = [
    { label: t('controls.lang.ru'), value: 'ru' },
    { label: t('controls.lang.en'), value: 'en' },
    { label: t('controls.lang.ua'), value: 'ua' },
  ];

  const unitOptions: { label: string; value: Units }[] = [
    { label: t('controls.unitsLabels.metric'), value: 'metric' },
    { label: t('controls.unitsLabels.imperial'), value: 'imperial' },
    { label: t('controls.unitsLabels.standard'), value: 'standard' },
  ];

  return (
    <div className="flex flex-col gap-3 rounded-3xl border border-white/10 bg-white/5 p-6 shadow-glass backdrop-blur-2xl">
      <div className="flex flex-wrap items-center gap-3">
        <div className="flex items-center gap-2 rounded-2xl bg-white/10 px-4 py-3 flex-1 min-w-[240px]">
          <Search size={18} className="text-slate-300" />
          <input
            value={city}
            onChange={(e) => onCityChange(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && onSubmitCity()}
            placeholder={t('controls.placeholder')}
            className="w-full bg-transparent text-base text-slate-100 placeholder:text-slate-400 focus:outline-none"
          />
        </div>
        <button
          onClick={onSubmitCity}
          className="inline-flex items-center gap-2 rounded-2xl bg-white/90 px-4 py-3 text-sm font-semibold text-slate-900 transition hover:translate-y-[-1px] hover:shadow-lg"
        >
          <Map size={16} />
          {t('controls.show')}
        </button>
        <button
          onClick={onGeo}
          className="inline-flex items-center gap-2 rounded-2xl border border-white/20 px-4 py-3 text-sm font-semibold text-slate-100 transition hover:bg-white/10"
        >
          <LocateFixed size={16} />
          {t('controls.geo')}
        </button>
      </div>
      <div className="flex flex-wrap gap-3">
        <Pill label={t('controls.language')} icon={<Globe2 size={14} />}>
          <div className="flex gap-2">
            {languages.map((l) => (
              <button
                key={l.value}
                onClick={() => onLangChange(l.value)}
                className={classNames(
                  'px-3 py-1.5 text-sm rounded-xl border transition',
                  l.value === lang
                    ? 'border-white/60 bg-white/20 text-white'
                    : 'border-white/10 bg-white/5 text-slate-200 hover:border-white/20',
                )}
              >
                {l.label}
              </button>
            ))}
          </div>
        </Pill>
        <Pill label={t('controls.units')} icon={<Thermometer size={14} />}>
          <div className="flex gap-2">
            {unitOptions.map((u) => (
              <button
                key={u.value}
                onClick={() => onUnitsChange(u.value)}
                className={classNames(
                  'px-3 py-1.5 text-sm rounded-xl border transition',
                  u.value === units
                    ? 'border-white/60 bg-white/20 text-white'
                    : 'border-white/10 bg-white/5 text-slate-200 hover:border-white/20',
                )}
              >
                {u.label}
              </button>
            ))}
          </div>
        </Pill>
      </div>
    </div>
  );
};

const Pill = ({
  label,
  icon,
  children,
}: {
  label: string;
  icon: React.ReactNode;
  children: React.ReactNode;
}) => (
  <div className="flex items-center gap-3 rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-slate-200">
    <div className="flex items-center gap-2 text-slate-300">
      {icon}
      <span>{label}</span>
    </div>
    {children}
  </div>
);

export default Controls;
