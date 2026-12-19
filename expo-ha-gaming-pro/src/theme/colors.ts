export interface AppPalette {
  mode: 'dark' | 'light';
  background: string;
  surface: string;
  surfaceElevated: string;
  cardBorder: string;
  primary: string;
  primaryAccent: string;
  onPrimary: string;
  textPrimary: string;
  textSecondary: string;
  tabBarBg: string;
  tabBarBorder: string;
  badgeBg: string;
  success: string;
  warning: string;
  danger: string;
}

export const DarkPalette: AppPalette = {
  mode: 'dark',
  background: '#050811',
  surface: '#0B1221',
  surfaceElevated: '#111C33',
  cardBorder: '#1E325C',
  primary: '#2563EB',
  primaryAccent: '#38BDF8',
  onPrimary: '#FFFFFF',
  textPrimary: '#F8FAFC',
  textSecondary: '#94A3B8',
  tabBarBg: '#070C18',
  tabBarBorder: '#182848',
  badgeBg: '#102447',
  success: '#10B981',
  warning: '#F59E0B',
  danger: '#EF4444',
};

export const LightPalette: AppPalette = {
  mode: 'light',
  background: '#F4F7FC',
  surface: '#FFFFFF',
  surfaceElevated: '#EBF2FF',
  cardBorder: '#D4E0F5',
  primary: '#1D4ED8',
  primaryAccent: '#0284C7',
  onPrimary: '#FFFFFF',
  textPrimary: '#090D16',
  textSecondary: '#475569',
  tabBarBg: '#FFFFFF',
  tabBarBorder: '#DCE6F7',
  badgeBg: '#DBEAFE',
  success: '#059669',
  warning: '#D97706',
  danger: '#DC2626',
};
