export type VipTier = 'FREE' | 'STANDARD' | 'PREMIUM' | 'PREMIUM_PLUS';
export type UserRole = 'user' | 'moderator' | 'admin';
export type GameMode = 'offline' | 'online' | 'both';
export type ForumCategory =
  | 'general'
  | 'aide_technique'
  | 'winlator_emulation'
  | 'demande_jeu'
  | 'contact_admin';

export interface Profile {
  id: string;
  email: string;
  display_name: string;
  avatar_url: string | null;
  role: UserRole;
  vip_tier: VipTier;
  vip_expires_at: string | null;
  preferred_theme: 'system' | 'dark' | 'light';
  is_banned: boolean;
  created_at: string;
}

export interface Category {
  id: string;
  slug: string;
  name: string;
  description: string | null;
  icon_name: string;
  sort_order: number;
}

export interface Game {
  id: string;
  category_id: string;
  slug: string;
  title: string;
  subtitle: string | null;
  description: string;
  features: string[];
  cover_url: string;
  screenshots: string[];
  file_size: string;
  version: string;
  min_requirements: string;
  recommended_requirements: string;
  compatibility: string;
  mode: GameMode;
  install_tutorial: string;
  required_vip_tier: VipTier;
  download_count: number;
  rating_avg: number;
  rating_count: number;
  is_featured: boolean;
}

export interface ForumTopic {
  id: string;
  author_id: string;
  category: ForumCategory;
  title: string;
  content: string;
  is_pinned: boolean;
  is_locked: boolean;
  reply_count: number;
  created_at: string;
}

export interface NewsArticle {
  id: string;
  slug: string;
  title: string;
  summary: string;
  content: string;
  cover_url: string;
  tag: 'actualite' | 'mise_a_jour' | 'tutoriel' | 'annonce';
  published_at: string | null;
}

export interface VipPlan {
  tier: Exclude<VipTier, 'FREE'>;
  name: string;
  price_fcfa: number;
  duration_days: number;
  perks: string[];
}

export const PLATFORM_CATEGORIES: string[] = [
  'Android',
  'iOS',
  'PSP',
  'PS Vita',
  'PS2',
  'PS3',
  'PC',
  'Nintendo',
  'Dolphin',
  'Winlator',
];
