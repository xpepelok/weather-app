const pad = (n: number) => n.toString().padStart(2, '0');

const timestamp = (epochSeconds: number) => {
  if (!epochSeconds) return '—';
  const date = new Date(epochSeconds * 1000);
  return `${pad(date.getHours())}:${pad(date.getMinutes())}, ${pad(date.getDate())}.${pad(
    date.getMonth() + 1,
  )}.${date.getFullYear()}`;
};

export const format = { timestamp };
