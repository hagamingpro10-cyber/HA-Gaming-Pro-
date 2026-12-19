-- ============================================================================
-- H.A GAMING PRO — Schéma SQL complet Supabase (PostgreSQL + RLS)
-- ============================================================================
-- Exécuter ce script dans l'éditeur SQL de Supabase (Dashboard > SQL Editor).
-- Inclut : extensions, types ENUM, tables, index, fonctions/triggers de
-- sécurité, données initiales (10 plateformes + 3 offres VIP) et politiques RLS.
-- ============================================================================

-- 1. EXTENSIONS
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 2. TYPES ENUM
DO $$ BEGIN
  CREATE TYPE public.user_role AS ENUM ('user', 'moderator', 'admin');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.vip_tier AS ENUM ('FREE', 'STANDARD', 'PREMIUM', 'PREMIUM_PLUS');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.payment_provider AS ENUM (
    'orange_money',
    'mtn_momo',
    'moov_money',
    'wave',
    'visa_mastercard',
    'paypal'
  );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.payment_status AS ENUM ('pending', 'confirmed', 'failed', 'refunded');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.game_mode AS ENUM ('offline', 'online', 'both');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.forum_category AS ENUM (
    'general',
    'aide_technique',
    'winlator_emulation',
    'demande_jeu',
    'contact_admin'
  );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.report_status AS ENUM ('open', 'reviewing', 'resolved', 'dismissed');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.news_tag AS ENUM ('actualite', 'mise_a_jour', 'tutoriel', 'annonce');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
  CREATE TYPE public.notification_type AS ENUM (
    'new_game',
    'game_update',
    'news',
    'announcement',
    'subscription',
    'admin_message',
    'forum_reply'
  );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- 3. FONCTIONS UTILITAIRES DE MISE À JOUR HORODATÉE
CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$;

-- ============================================================================
-- 4. UTILISATEURS & PROFILS
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.profiles (
  id uuid PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  email text UNIQUE NOT NULL,
  display_name text NOT NULL DEFAULT 'Joueur',
  avatar_url text,
  role public.user_role NOT NULL DEFAULT 'user',
  vip_tier public.vip_tier NOT NULL DEFAULT 'FREE',
  vip_expires_at timestamptz,
  preferred_theme text NOT NULL DEFAULT 'system' CHECK (preferred_theme IN ('system', 'dark', 'light')),
  device_info jsonb NOT NULL DEFAULT '{}'::jsonb,
  is_banned boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

DROP TRIGGER IF EXISTS trg_profiles_updated_at ON public.profiles;
CREATE TRIGGER trg_profiles_updated_at
  BEFORE UPDATE ON public.profiles
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- Création automatique du profil à l'inscription (Google ou E-mail/Mot de passe)
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  initial_role public.user_role := 'user';
  raw_name text;
BEGIN
  IF lower(COALESCE(NEW.email, '')) = 'hagamingpro10@gmail.com'
     AND NEW.email_confirmed_at IS NOT NULL THEN
    initial_role := 'admin';
  END IF;

  raw_name := COALESCE(
    NULLIF(trim(NEW.raw_user_meta_data ->> 'full_name'), ''),
    NULLIF(trim(NEW.raw_user_meta_data ->> 'name'), ''),
    split_part(COALESCE(NEW.email, 'Joueur'), '@', 1)
  );

  INSERT INTO public.profiles (id, email, display_name, avatar_url, role)
  VALUES (
    NEW.id,
    COALESCE(NEW.email, NEW.id::text || '@user.local'),
    raw_name,
    NEW.raw_user_meta_data ->> 'avatar_url',
    initial_role
  )
  ON CONFLICT (id) DO NOTHING;

  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- Empêche un utilisateur non-admin de modifier ses privilèges (role, vip_tier, vip_expires_at, is_banned)
CREATE OR REPLACE FUNCTION public.protect_profile_privileged_columns()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  caller_is_admin boolean := false;
BEGIN
  -- Autoriser les opérations internes SQL / service_role sans JWT utilisateur
  IF current_setting('request.jwt.claim.role', true) = 'service_role'
     OR auth.uid() IS NULL THEN
    RETURN NEW;
  END IF;

  SELECT EXISTS (
    SELECT 1 FROM public.profiles p
    WHERE p.id = auth.uid() AND p.role = 'admin' AND NOT p.is_banned
  ) INTO caller_is_admin;

  IF NOT caller_is_admin THEN
    IF NEW.role IS DISTINCT FROM OLD.role
       OR NEW.vip_tier IS DISTINCT FROM OLD.vip_tier
       OR NEW.vip_expires_at IS DISTINCT FROM OLD.vip_expires_at
       OR NEW.is_banned IS DISTINCT FROM OLD.is_banned THEN
      RAISE EXCEPTION 'Modification des champs privilégiés interdite.';
    END IF;
  END IF;

  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_protect_profile_privileged_columns ON public.profiles;
CREATE TRIGGER trg_protect_profile_privileged_columns
  BEFORE UPDATE ON public.profiles
  FOR EACH ROW EXECUTE FUNCTION public.protect_profile_privileged_columns();

-- ============================================================================
-- 5. FONCTIONS DE SÉCURITÉ RLS (ADMIN & VIP)
-- ============================================================================
CREATE OR REPLACE FUNCTION public.is_admin()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.profiles
    WHERE id = auth.uid()
      AND role = 'admin'
      AND is_banned = false
  );
$$;

CREATE OR REPLACE FUNCTION public.is_not_banned()
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1 FROM public.profiles
    WHERE id = auth.uid()
      AND is_banned = false
  );
$$;

CREATE OR REPLACE FUNCTION public.vip_tier_rank(tier public.vip_tier)
RETURNS smallint
LANGUAGE sql
IMMUTABLE
AS $$
  SELECT CASE tier
    WHEN 'FREE' THEN 0
    WHEN 'STANDARD' THEN 1
    WHEN 'PREMIUM' THEN 2
    WHEN 'PREMIUM_PLUS' THEN 3
  END::smallint;
$$;

CREATE OR REPLACE FUNCTION public.has_required_vip(required public.vip_tier)
RETURNS boolean
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT CASE
    WHEN required = 'FREE' THEN auth.uid() IS NOT NULL AND public.is_not_banned()
    ELSE EXISTS (
      SELECT 1 FROM public.profiles p
      WHERE p.id = auth.uid()
        AND p.is_banned = false
        AND (
          p.role = 'admin'
          OR (
            public.vip_tier_rank(p.vip_tier) >= public.vip_tier_rank(required)
            AND p.vip_expires_at IS NOT NULL
            AND p.vip_expires_at > now()
          )
        )
    )
  END;
$$;

-- ============================================================================
-- 6. CATÉGORIES & BIBLIOTHÈQUE DE JEUX
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.categories (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  slug text UNIQUE NOT NULL,
  name text UNIQUE NOT NULL,
  description text,
  icon_name text NOT NULL DEFAULT 'gamepad-variant',
  sort_order integer NOT NULL DEFAULT 0,
  is_active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now()
);

INSERT INTO public.categories (slug, name, description, icon_name, sort_order) VALUES
  ('android',   'Android',   'Jeux mobiles natifs optimisés pour Android',           'android',             1),
  ('ios',       'iOS',       'Jeux et éditions optimisées pour iPhone & iPad',        'apple',               2),
  ('psp',       'PSP',       'Classiques PlayStation Portable (ISO/CSO PPSSPP)',      'sony-playstation',    3),
  ('ps-vita',   'PS Vita',   'Titres PlayStation Vita et configurations Vita3K',     'controller-classic',  4),
  ('ps2',       'PS2',       'Jeux PlayStation 2 compatibles AetherSX2 / NetherSX2',  'disc',                5),
  ('ps3',       'PS3',       'Jeux PlayStation 3 et profils RPCS3',                   'gamepad-square',      6),
  ('pc',        'PC',        'Jeux PC Windows compressés et repacks vérifiés',        'desktop-tower',       7),
  ('nintendo',  'Nintendo',  'Switch, 3DS, DS et classiques Nintendo',                'nintendo-switch',     8),
  ('dolphin',   'Dolphin',   'ROMs et configurations GameCube & Wii pour Dolphin',    'dolphin',             9),
  ('winlator',  'Winlator',  'Jeux PC prêts pour Winlator sur Android Snapdragon',    'chip',               10)
ON CONFLICT (slug) DO NOTHING;

CREATE TABLE IF NOT EXISTS public.games (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  category_id uuid NOT NULL REFERENCES public.categories(id) ON DELETE RESTRICT,
  slug text UNIQUE NOT NULL,
  title text NOT NULL,
  subtitle text,
  description text NOT NULL,
  features text[] NOT NULL DEFAULT '{}',
  cover_url text NOT NULL,
  screenshots text[] NOT NULL DEFAULT '{}',
  file_size text NOT NULL,
  version text NOT NULL,
  min_requirements text NOT NULL,
  recommended_requirements text NOT NULL,
  compatibility text NOT NULL,
  mode public.game_mode NOT NULL DEFAULT 'offline',
  install_tutorial text NOT NULL,
  required_vip_tier public.vip_tier NOT NULL DEFAULT 'FREE',
  download_count bigint NOT NULL DEFAULT 0,
  rating_avg numeric(3,2) NOT NULL DEFAULT 0.00,
  rating_count integer NOT NULL DEFAULT 0,
  is_featured boolean NOT NULL DEFAULT false,
  is_published boolean NOT NULL DEFAULT true,
  created_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_games_category ON public.games(category_id);
CREATE INDEX IF NOT EXISTS idx_games_published_featured ON public.games(is_published, is_featured, created_at DESC);

DROP TRIGGER IF EXISTS trg_games_updated_at ON public.games;
CREATE TRIGGER trg_games_updated_at
  BEFORE UPDATE ON public.games
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

-- Liens de téléchargement isolés (accessibles uniquement aux utilisateurs inscrits, et VIP si requis)
CREATE TABLE IF NOT EXISTS public.game_download_links (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  game_id uuid NOT NULL REFERENCES public.games(id) ON DELETE CASCADE,
  label text NOT NULL,
  mirror_name text NOT NULL DEFAULT 'Serveur Principal',
  download_url text NOT NULL CHECK (download_url ~* '^https?://'),
  checksum_sha256 text,
  is_active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_game_download_links_game ON public.game_download_links(game_id);

-- Commentaires & Évaluations des jeux
CREATE TABLE IF NOT EXISTS public.game_reviews (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  game_id uuid NOT NULL REFERENCES public.games(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  rating smallint NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment text NOT NULL CHECK (char_length(trim(comment)) BETWEEN 2 AND 2000),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE (game_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_game_reviews_game ON public.game_reviews(game_id, created_at DESC);

DROP TRIGGER IF EXISTS trg_game_reviews_updated_at ON public.game_reviews;
CREATE TRIGGER trg_game_reviews_updated_at
  BEFORE UPDATE ON public.game_reviews
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE OR REPLACE FUNCTION public.recompute_game_rating()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  target_game_id uuid;
BEGIN
  target_game_id := COALESCE(NEW.game_id, OLD.game_id);

  UPDATE public.games g
  SET
    rating_count = COALESCE(stats.cnt, 0),
    rating_avg = COALESCE(stats.avg_rating, 0.00)
  FROM (
    SELECT
      COUNT(*)::integer AS cnt,
      ROUND(AVG(rating)::numeric, 2) AS avg_rating
    FROM public.game_reviews
    WHERE game_id = target_game_id
  ) stats
  WHERE g.id = target_game_id;

  RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_recompute_game_rating ON public.game_reviews;
CREATE TRIGGER trg_recompute_game_rating
  AFTER INSERT OR UPDATE OR DELETE ON public.game_reviews
  FOR EACH ROW EXECUTE FUNCTION public.recompute_game_rating();

-- Journal des téléchargements (incrémente download_count de façon atomique)
CREATE TABLE IF NOT EXISTS public.download_logs (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  game_id uuid NOT NULL REFERENCES public.games(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  downloaded_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_download_logs_user ON public.download_logs(user_id, downloaded_at DESC);

CREATE OR REPLACE FUNCTION public.increment_game_downloads()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
  UPDATE public.games
  SET download_count = download_count + 1
  WHERE id = NEW.game_id;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_increment_game_downloads ON public.download_logs;
CREATE TRIGGER trg_increment_game_downloads
  AFTER INSERT ON public.download_logs
  FOR EACH ROW EXECUTE FUNCTION public.increment_game_downloads();

-- ============================================================================
-- 7. ABONNEMENTS VIP & PAIEMENTS
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.vip_plans (
  tier public.vip_tier PRIMARY KEY CHECK (tier <> 'FREE'),
  name text NOT NULL,
  price_fcfa integer NOT NULL CHECK (price_fcfa > 0),
  duration_days integer NOT NULL CHECK (duration_days > 0),
  perks text[] NOT NULL DEFAULT '{}',
  is_active boolean NOT NULL DEFAULT true
);

INSERT INTO public.vip_plans (tier, name, price_fcfa, duration_days, perks) VALUES
  ('STANDARD',     'VIP Standard',     500,   7,   ARRAY['Téléchargements prioritaires', 'Accès tutoriels avancés', 'Badge Standard']),
  ('PREMIUM',      'VIP Premium',      2000,  30,  ARRAY['Serveurs haut débit illimités', 'Profils Winlator & Dolphin exclusifs', 'Support prioritaire']),
  ('PREMIUM_PLUS', 'VIP Premium Plus', 10000, 365, ARRAY['Accès complet 1 an à tous les serveurs privés', 'Demandes de jeux prioritaires', 'Assistant IA avancé illimité'])
ON CONFLICT (tier) DO UPDATE SET
  name = EXCLUDED.name,
  price_fcfa = EXCLUDED.price_fcfa,
  duration_days = EXCLUDED.duration_days,
  perks = EXCLUDED.perks;

CREATE TABLE IF NOT EXISTS public.vip_payments (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  plan_tier public.vip_tier NOT NULL REFERENCES public.vip_plans(tier),
  provider public.payment_provider NOT NULL,
  amount_fcfa integer NOT NULL CHECK (amount_fcfa > 0),
  currency text NOT NULL DEFAULT 'XOF',
  provider_reference text UNIQUE,
  payer_contact text,
  status public.payment_status NOT NULL DEFAULT 'pending',
  metadata jsonb NOT NULL DEFAULT '{}'::jsonb,
  confirmed_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_vip_payments_user ON public.vip_payments(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_vip_payments_status ON public.vip_payments(status, created_at DESC);

DROP TRIGGER IF EXISTS trg_vip_payments_updated_at ON public.vip_payments;
CREATE TRIGGER trg_vip_payments_updated_at
  BEFORE UPDATE ON public.vip_payments
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE TABLE IF NOT EXISTS public.vip_subscriptions (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  payment_id uuid UNIQUE REFERENCES public.vip_payments(id) ON DELETE SET NULL,
  tier public.vip_tier NOT NULL REFERENCES public.vip_plans(tier),
  starts_at timestamptz NOT NULL DEFAULT now(),
  expires_at timestamptz NOT NULL,
  is_active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_vip_subscriptions_user ON public.vip_subscriptions(user_id, expires_at DESC);

-- ============================================================================
-- 8. FORUM & COMMUNAUTÉ
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.forum_topics (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  author_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  category public.forum_category NOT NULL DEFAULT 'general',
  title text NOT NULL CHECK (char_length(trim(title)) BETWEEN 4 AND 160),
  content text NOT NULL CHECK (char_length(trim(content)) BETWEEN 10 AND 8000),
  is_pinned boolean NOT NULL DEFAULT false,
  is_locked boolean NOT NULL DEFAULT false,
  reply_count integer NOT NULL DEFAULT 0,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_forum_topics_pinned_date ON public.forum_topics(is_pinned DESC, created_at DESC);

DROP TRIGGER IF EXISTS trg_forum_topics_updated_at ON public.forum_topics;
CREATE TRIGGER trg_forum_topics_updated_at
  BEFORE UPDATE ON public.forum_topics
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE TABLE IF NOT EXISTS public.forum_replies (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  topic_id uuid NOT NULL REFERENCES public.forum_topics(id) ON DELETE CASCADE,
  author_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  parent_reply_id uuid REFERENCES public.forum_replies(id) ON DELETE CASCADE,
  content text NOT NULL CHECK (char_length(trim(content)) BETWEEN 2 AND 4000),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_forum_replies_topic ON public.forum_replies(topic_id, created_at ASC);

DROP TRIGGER IF EXISTS trg_forum_replies_updated_at ON public.forum_replies;
CREATE TRIGGER trg_forum_replies_updated_at
  BEFORE UPDATE ON public.forum_replies
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE OR REPLACE FUNCTION public.update_topic_reply_count()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  target_topic_id uuid;
BEGIN
  target_topic_id := COALESCE(NEW.topic_id, OLD.topic_id);
  UPDATE public.forum_topics
  SET reply_count = (SELECT COUNT(*)::integer FROM public.forum_replies WHERE topic_id = target_topic_id)
  WHERE id = target_topic_id;
  RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_update_topic_reply_count ON public.forum_replies;
CREATE TRIGGER trg_update_topic_reply_count
  AFTER INSERT OR DELETE ON public.forum_replies
  FOR EACH ROW EXECUTE FUNCTION public.update_topic_reply_count();

CREATE TABLE IF NOT EXISTS public.forum_reports (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  reporter_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  topic_id uuid REFERENCES public.forum_topics(id) ON DELETE CASCADE,
  reply_id uuid REFERENCES public.forum_replies(id) ON DELETE CASCADE,
  reason text NOT NULL CHECK (char_length(trim(reason)) BETWEEN 5 AND 1000),
  status public.report_status NOT NULL DEFAULT 'open',
  admin_notes text,
  created_at timestamptz NOT NULL DEFAULT now(),
  resolved_at timestamptz,
  CHECK (topic_id IS NOT NULL OR reply_id IS NOT NULL)
);

-- ============================================================================
-- 9. ACTUALITÉS & NOTIFICATIONS
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.news_articles (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  slug text UNIQUE NOT NULL,
  title text NOT NULL,
  summary text NOT NULL,
  content text NOT NULL,
  cover_url text NOT NULL,
  tag public.news_tag NOT NULL DEFAULT 'actualite',
  is_published boolean NOT NULL DEFAULT false,
  published_at timestamptz,
  author_id uuid REFERENCES public.profiles(id) ON DELETE SET NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_news_published ON public.news_articles(is_published, published_at DESC);

DROP TRIGGER IF EXISTS trg_news_articles_updated_at ON public.news_articles;
CREATE TRIGGER trg_news_articles_updated_at
  BEFORE UPDATE ON public.news_articles
  FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE TABLE IF NOT EXISTS public.notifications (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  target_user_id uuid REFERENCES public.profiles(id) ON DELETE CASCADE, -- NULL = diffusion globale
  type public.notification_type NOT NULL DEFAULT 'announcement',
  title text NOT NULL,
  body text NOT NULL,
  action_route text,
  created_by uuid REFERENCES public.profiles(id) ON DELETE SET NULL,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_notifications_target ON public.notifications(target_user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS public.notification_reads (
  notification_id uuid NOT NULL REFERENCES public.notifications(id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  read_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (notification_id, user_id)
);

CREATE TABLE IF NOT EXISTS public.user_push_tokens (
  id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id uuid NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
  token text UNIQUE NOT NULL,
  platform text NOT NULL CHECK (platform IN ('android', 'ios', 'web')),
  updated_at timestamptz NOT NULL DEFAULT now()
);

-- ============================================================================
-- 10. CONFIRMATION ATOMIQUE DES PAIEMENTS VIP (WEBHOOK / ADMIN)
-- ============================================================================
CREATE OR REPLACE FUNCTION public.confirm_vip_payment(
  p_payment_id uuid,
  p_provider_reference text DEFAULT NULL
)
RETURNS public.vip_subscriptions
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_payment public.vip_payments;
  v_plan public.vip_plans;
  v_profile public.profiles;
  v_start timestamptz;
  v_expires timestamptz;
  v_sub public.vip_subscriptions;
BEGIN
  -- Autorisé uniquement pour service_role (Edge Function webhook) ou Admin vérifié
  IF current_setting('request.jwt.claim.role', true) <> 'service_role'
     AND NOT public.is_admin() THEN
    RAISE EXCEPTION 'Accès refusé : confirmation réservée au serveur ou à l''administrateur.';
  END IF;

  SELECT * INTO v_payment FROM public.vip_payments WHERE id = p_payment_id FOR UPDATE;
  IF NOT FOUND THEN
    RAISE EXCEPTION 'Paiement introuvable.';
  END IF;
  IF v_payment.status = 'confirmed' THEN
    RAISE EXCEPTION 'Paiement déjà confirmé.';
  END IF;

  SELECT * INTO v_plan FROM public.vip_plans WHERE tier = v_payment.plan_tier;
  SELECT * INTO v_profile FROM public.profiles WHERE id = v_payment.user_id FOR UPDATE;

  -- Prolonge la date d'expiration si l'utilisateur possède déjà un VIP actif de même niveau ou inférieur
  IF v_profile.vip_expires_at IS NOT NULL AND v_profile.vip_expires_at > now() THEN
    v_start := v_profile.vip_expires_at;
  ELSE
    v_start := now();
  END IF;
  v_expires := v_start + make_interval(days => v_plan.duration_days);

  UPDATE public.vip_payments
  SET
    status = 'confirmed',
    provider_reference = COALESCE(p_provider_reference, provider_reference),
    confirmed_at = now()
  WHERE id = v_payment.id;

  INSERT INTO public.vip_subscriptions (user_id, payment_id, tier, starts_at, expires_at, is_active)
  VALUES (v_payment.user_id, v_payment.id, v_payment.plan_tier, now(), v_expires, true)
  RETURNING * INTO v_sub;

  UPDATE public.profiles
  SET
    vip_tier = v_payment.plan_tier,
    vip_expires_at = v_expires
  WHERE id = v_payment.user_id;

  INSERT INTO public.notifications (target_user_id, type, title, body, action_route)
  VALUES (
    v_payment.user_id,
    'subscription',
    'Abonnement ' || v_plan.name || ' activé !',
    'Votre paiement a été confirmé. Votre statut VIP est actif jusqu''au ' || to_char(v_expires, 'DD/MM/YYYY') || '.',
    '/profile'
  );

  RETURN v_sub;
END;
$$;

-- ============================================================================
-- 11. ACTIVATION & POLITIQUES DE SÉCURITÉ RLS (ROW LEVEL SECURITY)
-- ============================================================================
ALTER TABLE public.profiles            ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories          ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.games               ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_download_links ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.game_reviews        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.download_logs       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.vip_plans           ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.vip_payments        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.vip_subscriptions   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.forum_topics        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.forum_replies       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.forum_reports       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.news_articles       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications       ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notification_reads  ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_push_tokens    ENABLE ROW LEVEL SECURITY;

-- PROFILES
DROP POLICY IF EXISTS "profiles_select_authenticated" ON public.profiles;
CREATE POLICY "profiles_select_authenticated" ON public.profiles
  FOR SELECT USING (auth.uid() = id OR public.is_admin());

DROP POLICY IF EXISTS "profiles_update_own_or_admin" ON public.profiles;
CREATE POLICY "profiles_update_own_or_admin" ON public.profiles
  FOR UPDATE USING (auth.uid() = id OR public.is_admin())
  WITH CHECK (auth.uid() = id OR public.is_admin());

-- CATEGORIES (Lecture publique, écriture Admin)
DROP POLICY IF EXISTS "categories_select_all" ON public.categories;
CREATE POLICY "categories_select_all" ON public.categories
  FOR SELECT USING (is_active = true OR public.is_admin());

DROP POLICY IF EXISTS "categories_admin_all" ON public.categories;
CREATE POLICY "categories_admin_all" ON public.categories
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- GAMES (Lecture publique des jeux publiés, écriture Admin)
DROP POLICY IF EXISTS "games_select_published" ON public.games;
CREATE POLICY "games_select_published" ON public.games
  FOR SELECT USING (is_published = true OR public.is_admin());

DROP POLICY IF EXISTS "games_admin_all" ON public.games;
CREATE POLICY "games_admin_all" ON public.games
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- GAME_DOWNLOAD_LINKS (Inscription obligatoire + vérification VIP côté serveur)
DROP POLICY IF EXISTS "download_links_authenticated_vip" ON public.game_download_links;
CREATE POLICY "download_links_authenticated_vip" ON public.game_download_links
  FOR SELECT USING (
    public.is_admin()
    OR (
      is_active = true
      AND auth.uid() IS NOT NULL
      AND EXISTS (
        SELECT 1 FROM public.games g
        WHERE g.id = game_download_links.game_id
          AND g.is_published = true
          AND public.has_required_vip(g.required_vip_tier)
      )
    )
  );

DROP POLICY IF EXISTS "download_links_admin_all" ON public.game_download_links;
CREATE POLICY "download_links_admin_all" ON public.game_download_links
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- GAME_REVIEWS
DROP POLICY IF EXISTS "reviews_select_all" ON public.game_reviews;
CREATE POLICY "reviews_select_all" ON public.game_reviews
  FOR SELECT USING (true);

DROP POLICY IF EXISTS "reviews_insert_own" ON public.game_reviews;
CREATE POLICY "reviews_insert_own" ON public.game_reviews
  FOR INSERT WITH CHECK (auth.uid() = user_id AND public.is_not_banned());

DROP POLICY IF EXISTS "reviews_update_own" ON public.game_reviews;
CREATE POLICY "reviews_update_own" ON public.game_reviews
  FOR UPDATE USING (auth.uid() = user_id AND public.is_not_banned())
  WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "reviews_delete_own_or_admin" ON public.game_reviews;
CREATE POLICY "reviews_delete_own_or_admin" ON public.game_reviews
  FOR DELETE USING (auth.uid() = user_id OR public.is_admin());

-- DOWNLOAD_LOGS
DROP POLICY IF EXISTS "download_logs_select_own_or_admin" ON public.download_logs;
CREATE POLICY "download_logs_select_own_or_admin" ON public.download_logs
  FOR SELECT USING (auth.uid() = user_id OR public.is_admin());

DROP POLICY IF EXISTS "download_logs_insert_own" ON public.download_logs;
CREATE POLICY "download_logs_insert_own" ON public.download_logs
  FOR INSERT WITH CHECK (
    auth.uid() = user_id
    AND EXISTS (
      SELECT 1 FROM public.games g
      WHERE g.id = download_logs.game_id
        AND g.is_published = true
        AND public.has_required_vip(g.required_vip_tier)
    )
  );

-- VIP_PLANS
DROP POLICY IF EXISTS "vip_plans_select_all" ON public.vip_plans;
CREATE POLICY "vip_plans_select_all" ON public.vip_plans
  FOR SELECT USING (is_active = true OR public.is_admin());

DROP POLICY IF EXISTS "vip_plans_admin_all" ON public.vip_plans;
CREATE POLICY "vip_plans_admin_all" ON public.vip_plans
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- VIP_PAYMENTS (L'utilisateur crée uniquement en 'pending' pour lui-même ; jamais auto-confirmé)
DROP POLICY IF EXISTS "vip_payments_select_own_or_admin" ON public.vip_payments;
CREATE POLICY "vip_payments_select_own_or_admin" ON public.vip_payments
  FOR SELECT USING (auth.uid() = user_id OR public.is_admin());

DROP POLICY IF EXISTS "vip_payments_insert_pending" ON public.vip_payments;
CREATE POLICY "vip_payments_insert_pending" ON public.vip_payments
  FOR INSERT WITH CHECK (
    auth.uid() = user_id
    AND public.is_not_banned()
    AND status = 'pending'
    AND confirmed_at IS NULL
    AND amount_fcfa = (SELECT price_fcfa FROM public.vip_plans WHERE tier = plan_tier)
  );

DROP POLICY IF EXISTS "vip_payments_admin_update" ON public.vip_payments;
CREATE POLICY "vip_payments_admin_update" ON public.vip_payments
  FOR UPDATE USING (public.is_admin()) WITH CHECK (public.is_admin());

-- VIP_SUBSCRIPTIONS
DROP POLICY IF EXISTS "vip_subs_select_own_or_admin" ON public.vip_subscriptions;
CREATE POLICY "vip_subs_select_own_or_admin" ON public.vip_subscriptions
  FOR SELECT USING (auth.uid() = user_id OR public.is_admin());

DROP POLICY IF EXISTS "vip_subs_admin_all" ON public.vip_subscriptions;
CREATE POLICY "vip_subs_admin_all" ON public.vip_subscriptions
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- FORUM_TOPICS
DROP POLICY IF EXISTS "forum_topics_select_all" ON public.forum_topics;
CREATE POLICY "forum_topics_select_all" ON public.forum_topics
  FOR SELECT USING (true);

DROP POLICY IF EXISTS "forum_topics_insert_auth" ON public.forum_topics;
CREATE POLICY "forum_topics_insert_auth" ON public.forum_topics
  FOR INSERT WITH CHECK (auth.uid() = author_id AND public.is_not_banned() AND is_pinned = false);

DROP POLICY IF EXISTS "forum_topics_update_own_or_admin" ON public.forum_topics;
CREATE POLICY "forum_topics_update_own_or_admin" ON public.forum_topics
  FOR UPDATE USING ((auth.uid() = author_id AND NOT is_locked AND public.is_not_banned()) OR public.is_admin())
  WITH CHECK ((auth.uid() = author_id AND is_pinned = false) OR public.is_admin());

DROP POLICY IF EXISTS "forum_topics_delete_own_or_admin" ON public.forum_topics;
CREATE POLICY "forum_topics_delete_own_or_admin" ON public.forum_topics
  FOR DELETE USING (auth.uid() = author_id OR public.is_admin());

-- FORUM_REPLIES
DROP POLICY IF EXISTS "forum_replies_select_all" ON public.forum_replies;
CREATE POLICY "forum_replies_select_all" ON public.forum_replies
  FOR SELECT USING (true);

DROP POLICY IF EXISTS "forum_replies_insert_unlocked" ON public.forum_replies;
CREATE POLICY "forum_replies_insert_unlocked" ON public.forum_replies
  FOR INSERT WITH CHECK (
    auth.uid() = author_id
    AND public.is_not_banned()
    AND EXISTS (
      SELECT 1 FROM public.forum_topics t
      WHERE t.id = forum_replies.topic_id AND t.is_locked = false
    )
  );

DROP POLICY IF EXISTS "forum_replies_delete_own_or_admin" ON public.forum_replies;
CREATE POLICY "forum_replies_delete_own_or_admin" ON public.forum_replies
  FOR DELETE USING (auth.uid() = author_id OR public.is_admin());

-- FORUM_REPORTS
DROP POLICY IF EXISTS "forum_reports_insert_auth" ON public.forum_reports;
CREATE POLICY "forum_reports_insert_auth" ON public.forum_reports
  FOR INSERT WITH CHECK (auth.uid() = reporter_id AND public.is_not_banned() AND status = 'open');

DROP POLICY IF EXISTS "forum_reports_select_own_or_admin" ON public.forum_reports;
CREATE POLICY "forum_reports_select_own_or_admin" ON public.forum_reports
  FOR SELECT USING (auth.uid() = reporter_id OR public.is_admin());

DROP POLICY IF EXISTS "forum_reports_admin_update" ON public.forum_reports;
CREATE POLICY "forum_reports_admin_update" ON public.forum_reports
  FOR UPDATE USING (public.is_admin()) WITH CHECK (public.is_admin());

-- NEWS_ARTICLES
DROP POLICY IF EXISTS "news_select_published" ON public.news_articles;
CREATE POLICY "news_select_published" ON public.news_articles
  FOR SELECT USING (is_published = true OR public.is_admin());

DROP POLICY IF EXISTS "news_admin_all" ON public.news_articles;
CREATE POLICY "news_admin_all" ON public.news_articles
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

-- NOTIFICATIONS & LECTURES & PUSH TOKENS
DROP POLICY IF EXISTS "notifications_select_target" ON public.notifications;
CREATE POLICY "notifications_select_target" ON public.notifications
  FOR SELECT USING (
    public.is_admin()
    OR (auth.uid() IS NOT NULL AND (target_user_id IS NULL OR target_user_id = auth.uid()))
  );

DROP POLICY IF EXISTS "notifications_admin_all" ON public.notifications;
CREATE POLICY "notifications_admin_all" ON public.notifications
  FOR ALL USING (public.is_admin()) WITH CHECK (public.is_admin());

DROP POLICY IF EXISTS "notification_reads_own" ON public.notification_reads;
CREATE POLICY "notification_reads_own" ON public.notification_reads
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "push_tokens_own" ON public.user_push_tokens;
CREATE POLICY "push_tokens_own" ON public.user_push_tokens
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
