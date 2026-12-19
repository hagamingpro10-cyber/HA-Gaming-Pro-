import React from 'react';
import { Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { ScreenHeader } from '../../src/components/ScreenHeader';
import { ThemePreference, useAppTheme } from '../../src/theme/ThemeContext';

const THEME_OPTIONS: { key: ThemePreference; label: string; icon: keyof typeof Ionicons.glyphMap }[] = [
  { key: 'dark', label: 'Sombre', icon: 'moon' },
  { key: 'light', label: 'Clair', icon: 'sunny' },
  { key: 'system', label: 'Système', icon: 'phone-portrait-outline' },
];

const VIP_TIERS = [
  { name: 'STANDARD', price: '500 FCFA / semaine' },
  { name: 'PREMIUM', price: '2 000 FCFA / mois' },
  { name: 'PREMIUM PLUS', price: '10 000 FCFA / an' },
];

export default function ProfileScreen() {
  const { colors, preference, setPreference } = useAppTheme();

  return (
    <View style={[styles.root, { backgroundColor: colors.background }]}>
      <ScreenHeader title="Profil" subtitle="Compte, VIP & Préférences" />

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View
          style={[
            styles.card,
            { backgroundColor: colors.surface, borderColor: colors.cardBorder },
          ]}
        >
          <View style={styles.accountHeader}>
            <View style={[styles.avatar, { backgroundColor: colors.primary }]}>
              <Ionicons name="person" size={26} color={colors.onPrimary} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={[styles.userName, { color: colors.textPrimary }]}>
                Connexion requise
              </Text>
              <Text style={[styles.userSub, { color: colors.textSecondary }]}>
                Google ou E-mail / Mot de passe via Supabase Auth
              </Text>
            </View>
          </View>
        </View>

        <View
          style={[
            styles.card,
            { backgroundColor: colors.surface, borderColor: colors.cardBorder },
          ]}
        >
          <Text style={[styles.sectionTitle, { color: colors.textPrimary }]}>
            Apparence (Clair / Sombre)
          </Text>
          <View style={styles.themeRow}>
            {THEME_OPTIONS.map((option) => {
              const selected = preference === option.key;
              return (
                <Pressable
                  key={option.key}
                  onPress={() => setPreference(option.key)}
                  style={[
                    styles.themeOption,
                    {
                      backgroundColor: selected ? colors.primary : colors.surfaceElevated,
                      borderColor: selected ? colors.primaryAccent : colors.cardBorder,
                    },
                  ]}
                >
                  <Ionicons
                    name={option.icon}
                    size={18}
                    color={selected ? colors.onPrimary : colors.textPrimary}
                  />
                  <Text
                    style={[
                      styles.themeLabel,
                      { color: selected ? colors.onPrimary : colors.textPrimary },
                    ]}
                  >
                    {option.label}
                  </Text>
                </Pressable>
              );
            })}
          </View>
        </View>

        <View
          style={[
            styles.card,
            { backgroundColor: colors.surface, borderColor: colors.cardBorder },
          ]}
        >
          <Text style={[styles.sectionTitle, { color: colors.textPrimary }]}>
            Formules d&apos;abonnement VIP
          </Text>
          {VIP_TIERS.map((tier) => (
            <View
              key={tier.name}
              style={[
                styles.tierRow,
                { backgroundColor: colors.surfaceElevated, borderColor: colors.cardBorder },
              ]}
            >
              <Text style={[styles.tierName, { color: colors.primaryAccent }]}>{tier.name}</Text>
              <Text style={[styles.tierPrice, { color: colors.textPrimary }]}>{tier.price}</Text>
            </View>
          ))}
          <Text style={[styles.paymentNote, { color: colors.textSecondary }]}>
            Moyens pris en charge : Orange Money, MTN Mobile Money, Moov Money, Wave, Visa /
            Mastercard et PayPal.
          </Text>
        </View>
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1 },
  content: { padding: 16, gap: 14, paddingBottom: 32 },
  card: { borderRadius: 16, borderWidth: 1, padding: 16, gap: 12 },
  accountHeader: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  avatar: {
    width: 52,
    height: 52,
    borderRadius: 26,
    alignItems: 'center',
    justifyContent: 'center',
  },
  userName: { fontSize: 16, fontWeight: '800' },
  userSub: { fontSize: 12.5, marginTop: 2 },
  sectionTitle: { fontSize: 15, fontWeight: '800' },
  themeRow: { flexDirection: 'row', gap: 8 },
  themeOption: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 6,
    paddingVertical: 11,
    borderRadius: 10,
    borderWidth: 1,
  },
  themeLabel: { fontSize: 13, fontWeight: '700' },
  tierRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: 12,
    borderRadius: 10,
    borderWidth: 1,
  },
  tierName: { fontSize: 13.5, fontWeight: '800' },
  tierPrice: { fontSize: 13.5, fontWeight: '700' },
  paymentNote: { fontSize: 12, lineHeight: 18 },
});
