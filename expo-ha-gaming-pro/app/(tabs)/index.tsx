import React from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { useRouter } from 'expo-router';
import { ScreenHeader } from '../../src/components/ScreenHeader';
import { useAppTheme } from '../../src/theme/ThemeContext';
import { PLATFORM_CATEGORIES } from '../../src/types/database';
import { isSupabaseConfigured } from '../../src/lib/supabase';

export default function HomeScreen() {
  const { colors } = useAppTheme();
  const router = useRouter();

  return (
    <View style={[styles.root, { backgroundColor: colors.background }]}>
      <ScreenHeader title="H.A Gaming Pro" subtitle="Portail Multi-Plateformes & IA" />

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View
          style={[
            styles.heroCard,
            { backgroundColor: colors.surface, borderColor: colors.primary },
          ]}
        >
          <View style={[styles.badge, { backgroundColor: colors.badgeBg }]}>
            <Ionicons name="flash" size={14} color={colors.primaryAccent} />
            <Text style={[styles.badgeText, { color: colors.primaryAccent }]}>
              NOUVELLE GÉNÉRATION
            </Text>
          </View>
          <Text style={[styles.heroTitle, { color: colors.textPrimary }]}>
            Votre bibliothèque de jeux console, PC et mobile
          </Text>
          <Text style={[styles.heroDesc, { color: colors.textSecondary }]}>
            Tutoriels détaillés, compatibilité vérifiée, forum communautaire et assistance IA
            intelligente.
          </Text>
          <Pressable
            onPress={() => router.push('/(tabs)/games')}
            style={[styles.primaryBtn, { backgroundColor: colors.primary }]}
          >
            <Text style={[styles.primaryBtnText, { color: colors.onPrimary }]}>
              Explorer le catalogue
            </Text>
            <Ionicons name="arrow-forward" size={18} color={colors.onPrimary} />
          </Pressable>
        </View>

        {!isSupabaseConfigured && (
          <View
            style={[
              styles.infoBanner,
              { backgroundColor: colors.surfaceElevated, borderColor: colors.cardBorder },
            ]}
          >
            <Ionicons name="server-outline" size={20} color={colors.primaryAccent} />
            <Text style={[styles.infoBannerText, { color: colors.textSecondary }]}>
              Configurez EXPO_PUBLIC_SUPABASE_URL et EXPO_PUBLIC_SUPABASE_ANON_KEY dans .env pour
              activer la synchronisation temps réel.
            </Text>
          </View>
        )}

        <Text style={[styles.sectionTitle, { color: colors.textPrimary }]}>
          10 Plateformes prises en charge
        </Text>
        <View style={styles.chipGrid}>
          {PLATFORM_CATEGORIES.map((platform) => (
            <Pressable
              key={platform}
              onPress={() => router.push('/(tabs)/games')}
              style={[
                styles.chip,
                { backgroundColor: colors.surface, borderColor: colors.cardBorder },
              ]}
            >
              <Ionicons name="game-controller-outline" size={15} color={colors.primaryAccent} />
              <Text style={[styles.chipText, { color: colors.textPrimary }]}>{platform}</Text>
            </Pressable>
          ))}
        </View>

        <View
          style={[
            styles.vipCard,
            { backgroundColor: colors.surfaceElevated, borderColor: colors.cardBorder },
          ]}
        >
          <View style={styles.vipRow}>
            <Ionicons name="diamond-outline" size={24} color={colors.primaryAccent} />
            <View style={{ flex: 1 }}>
              <Text style={[styles.vipTitle, { color: colors.textPrimary }]}>
                Abonnements VIP H.A Gaming Pro
              </Text>
              <Text style={[styles.vipSubtitle, { color: colors.textSecondary }]}>
                Standard (500 FCFA/sem) · Premium (2 000 FCFA/mois) · Premium Plus (10 000 FCFA/an)
              </Text>
            </View>
          </View>
          <Pressable
            onPress={() => router.push('/(tabs)/profile')}
            style={[styles.secondaryBtn, { borderColor: colors.primaryAccent }]}
          >
            <Text style={[styles.secondaryBtnText, { color: colors.primaryAccent }]}>
              Voir les formules VIP
            </Text>
          </Pressable>
        </View>
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1 },
  content: { padding: 16, gap: 16, paddingBottom: 32 },
  heroCard: {
    borderRadius: 18,
    borderWidth: 1.5,
    padding: 18,
    gap: 10,
  },
  badge: {
    alignSelf: 'flex-start',
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 999,
  },
  badgeText: { fontSize: 11, fontWeight: '800', letterSpacing: 0.8 },
  heroTitle: { fontSize: 21, fontWeight: '800', lineHeight: 28 },
  heroDesc: { fontSize: 14, lineHeight: 20 },
  primaryBtn: {
    marginTop: 6,
    borderRadius: 12,
    paddingVertical: 13,
    paddingHorizontal: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
  },
  primaryBtnText: { fontSize: 15, fontWeight: '700' },
  infoBanner: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    borderRadius: 12,
    borderWidth: 1,
    padding: 12,
  },
  infoBannerText: { flex: 1, fontSize: 12.5, lineHeight: 18 },
  sectionTitle: { fontSize: 16, fontWeight: '800', marginTop: 4 },
  chipGrid: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  chip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingHorizontal: 12,
    paddingVertical: 8,
    borderRadius: 10,
    borderWidth: 1,
  },
  chipText: { fontSize: 13, fontWeight: '600' },
  vipCard: {
    borderRadius: 16,
    borderWidth: 1,
    padding: 16,
    gap: 12,
  },
  vipRow: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  vipTitle: { fontSize: 15, fontWeight: '800' },
  vipSubtitle: { fontSize: 12.5, marginTop: 2, lineHeight: 18 },
  secondaryBtn: {
    borderWidth: 1,
    borderRadius: 10,
    paddingVertical: 10,
    alignItems: 'center',
  },
  secondaryBtnText: { fontSize: 13.5, fontWeight: '700' },
});
