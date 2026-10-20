/** @type {import('tailwindcss').Config} */
export default {
  darkMode: ['class'],
  content: [
    './index.html',
    './src/**/*.{js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      colors: {
        background: '#060B16',
        'background-secondary': '#0B1424',
        card: '#101C30',
        'card-hover': '#14233D',
        border: 'rgba(255, 255, 255, 0.08)',
        'border-focus': 'rgba(101, 84, 255, 0.5)',
        primary: {
          DEFAULT: '#6554FF',
          hover: '#7A6BFF',
          dark: '#5141E5',
          light: '#8B7EFF',
        },
        secondary: {
          DEFAULT: '#318BFF',
          hover: '#4C9DFF',
          dark: '#1A74EB',
        },
        success: {
          DEFAULT: '#00D4A4',
          hover: '#05E2B0',
        },
        warning: {
          DEFAULT: '#F59E0B',
          hover: '#FBBF24',
        },
        danger: {
          DEFAULT: '#EF4444',
          hover: '#F87171',
        },
        foreground: '#F5F8FF',
        muted: '#94A3B8',
        'muted-dark': '#64748B',
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
        mono: ['JetBrains Mono', 'Fira Code', 'monospace'],
      },
      boxShadow: {
        glow: '0 0 20px -5px rgba(101, 84, 255, 0.3)',
        'glow-cyan': '0 0 20px -5px rgba(49, 139, 255, 0.3)',
        'glow-success': '0 0 20px -5px rgba(0, 212, 164, 0.3)',
        glass: '0 8px 32px 0 rgba(0, 0, 0, 0.37)',
      },
      backdropBlur: {
        xs: '2px',
      },
    },
  },
  plugins: [],
}
