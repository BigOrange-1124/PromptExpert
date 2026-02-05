/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        ambient: {
          base: '#0a0a0f',
          purple: {
            400: 'rgba(147, 51, 234, 0.4)',
            500: 'rgba(147, 51, 234, 0.5)',
            600: 'rgba(147, 51, 234, 0.6)',
          },
          blue: {
            400: 'rgba(59, 130, 246, 0.4)',
            500: 'rgba(59, 130, 246, 0.5)',
            600: 'rgba(59, 130, 246, 0.6)',
          },
          teal: {
            400: 'rgba(20, 184, 166, 0.4)',
            500: 'rgba(20, 184, 166, 0.5)',
            600: 'rgba(20, 184, 166, 0.6)',
          },
        },
      },
      animation: {
        'drift-slow': 'drift 16s ease-in-out infinite',
        'drift-medium': 'drift 12s ease-in-out infinite',
        'drift-fast': 'drift 8s ease-in-out infinite',
        'glow-pulse': 'glowPulse 3s ease-in-out infinite',
      },
      keyframes: {
        drift: {
          '0%, 100%': { transform: 'translate(0, 0) scale(1)' },
          '25%': { transform: 'translate(30px, -30px) scale(1.1)' },
          '50%': { transform: 'translate(-20px, 20px) scale(0.9)' },
          '75%': { transform: 'translate(20px, 10px) scale(1.05)' },
        },
        glowPulse: {
          '0%, 100%': { opacity: '0.3' },
          '50%': { opacity: '0.5' },
        },
      },
      backdropBlur: {
        xs: '2px',
      },
    },
  },
  plugins: [],
}
