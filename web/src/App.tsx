import { useEffect, useMemo, useState } from 'react';
import { isAxiosError } from 'axios';
import { Loader2, Sparkles } from 'lucide-react';
import { Controls } from './components/Controls';
import WeatherCard from './components/WeatherCard';
import { useWeather } from './hooks/useWeather';
import { Units } from './types';
import { useTranslation } from 'react-i18next';

const defaultCity = 'Berlin';

function App() {
  const [city, setCity] = useState(defaultCity);
  const [lang, setLang] = useState('en');
  const [units, setUnits] = useState<Units>('metric');
  const [error, setError] = useState<string | null>(null);
  const [geoLoading, setGeoLoading] = useState(false);
  const [mode, setMode] = useState<{ type: 'city'; city: string } | { type: 'coords'; lat: number; lon: number }>({
    type: 'city',
    city: defaultCity,
  });
  const { t, i18n } = useTranslation();

  const { data, isLoading, isError, error: queryError, refetch, isFetching } = useWeather(mode, lang, units);

  const handleSubmitCity = () => {
    if (!city.trim()) return;
    setMode({ type: 'city', city: city.trim() });
  };

  const handleGeo = () => {
    if (!navigator.geolocation) {
      setError(t('errors.geoNotSupported'));
      return;
    }
    setGeoLoading(true);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setMode({ type: 'coords', lat: pos.coords.latitude, lon: pos.coords.longitude });
        setGeoLoading(false);
        setError(null);
      },
      () => {
        setError(t('errors.geoDenied'));
        setGeoLoading(false);
      },
      { timeout: 5000 },
    );
  };

  useEffect(() => {
    if (!isError || !queryError) {
      return;
    }

    if (isAxiosError(queryError)) {
      if (queryError.response?.status === 500) {
        setError(t('errors.server500'));
        return;
      }

      if (!queryError.response) {
        setError(t('errors.network'));
        return;
      }

      setError(queryError.message);
      return;
    }

    if (queryError instanceof Error) {
      setError(queryError.message);
      return;
    }

    setError(t('errors.network'));
  }, [isError, queryError, t]);

  useEffect(() => {
    void i18n.changeLanguage(lang);
  }, [lang, i18n]);

  const gradientStyles = useMemo(
    () => ({
      backgroundImage:
        'radial-gradient(circle at 20% 20%, rgba(56, 189, 248, 0.25), transparent 25%), radial-gradient(circle at 80% 0%, rgba(37, 99, 235, 0.25), transparent 25%), radial-gradient(circle at 50% 80%, rgba(14, 165, 233, 0.25), transparent 20%)',
    }),
    [],
  );

  return (
    <div className="min-h-screen w-full bg-gradient-sky" style={gradientStyles}>
      <div className="absolute inset-0 bg-[radial-gradient(circle_at_top_right,_rgba(255,255,255,0.08),_transparent_35%)]" />
      <div className="relative mx-auto flex max-w-5xl flex-col gap-6 px-6 py-12">
        <header className="flex items-center justify-between">
          <div>
            <div className="flex items-center gap-2 text-sm text-slate-200/80">
              <Sparkles size={16} />
              <span>{t('meta.tagline')}</span>
            </div>
            <h1 className="mt-2 text-4xl font-semibold tracking-tight text-white">{t('meta.title')}</h1>
            <p className="text-slate-300">{t('meta.subtitle')}</p>
          </div>
        </header>

        <Controls
          city={city}
          onCityChange={setCity}
          onSubmitCity={handleSubmitCity}
          onGeo={handleGeo}
          lang={lang}
          onLangChange={setLang}
          units={units}
          onUnitsChange={setUnits}
        />

        {error && (
          <div className="rounded-2xl border border-red-400/30 bg-red-500/10 px-4 py-3 text-sm text-red-100">
            {error}
          </div>
        )}

        {(isLoading || isFetching || geoLoading) && (
          <div className="flex items-center gap-2 text-slate-100">
            <Loader2 className="animate-spin" size={18} />
            <span>{t('weather.loading')}</span>
          </div>
        )}

        {data && <WeatherCard weather={data} units={units} />}

        {!data && !isLoading && !isFetching && (
          <div className="rounded-2xl border border-white/10 bg-white/5 px-4 py-3 text-sm text-slate-200">
            {t('weather.empty')}
          </div>
        )}

        <footer className="mt-6 flex flex-wrap items-center justify-between gap-2 text-xs text-slate-300">
          <button
            onClick={() => refetch()}
            className="rounded-lg border border-white/10 px-3 py-1.5 text-slate-100 transition hover:bg-white/10"
          >
            {t('weather.refresh')}
          </button>
        </footer>
      </div>
    </div>
  );
}

export default App;
