import React, { createContext, useContext, useMemo, useState } from 'react';
import { useColorScheme } from 'react-native';
import { AppPalette, DarkPalette, LightPalette } from './colors';

export type ThemePreference = 'system' | 'dark' | 'light';

interface ThemeContextValue {
  preference: ThemePreference;
  isDark: boolean;
  colors: AppPalette;
  setPreference: (pref: ThemePreference) => void;
  toggleTheme: () => void;
}

const ThemeContext = createContext<ThemeContextValue | undefined>(undefined);

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  const systemScheme = useColorScheme();
  const [preference, setPreference] = useState<ThemePreference>('dark');

  const isDark = useMemo(() => {
    if (preference === 'system') {
      return systemScheme !== 'light';
    }
    return preference === 'dark';
  }, [preference, systemScheme]);

  const colors = useMemo(() => (isDark ? DarkPalette : LightPalette), [isDark]);

  const toggleTheme = () => {
    setPreference((prev) => {
      if (prev === 'system') return isDark ? 'light' : 'dark';
      return prev === 'dark' ? 'light' : 'dark';
    });
  };

  const value = useMemo(
    () => ({ preference, isDark, colors, setPreference, toggleTheme }),
    [preference, isDark, colors]
  );

  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>;
}

export function useAppTheme(): ThemeContextValue {
  const ctx = useContext(ThemeContext);
  if (!ctx) {
    throw new Error('useAppTheme must be used inside ThemeProvider');
  }
  return ctx;
}
