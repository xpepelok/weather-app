/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['"Inter"', 'system-ui', 'sans-serif'],
      },
      colors: {
        primary: '#2563eb',
        accent: '#38bdf8',
      },
      boxShadow: {
        glass: '0 10px 50px rgba(15, 23, 42, 0.25)',
      },
      backgroundImage: {
        'gradient-sky': 'linear-gradient(135deg, #0f172a 0%, #1e293b 30%, #2563eb 70%, #38bdf8 100%)',
      },
    },
  },
  plugins: [],
};
