import React from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { ScreenHeader } from '../../src/components/ScreenHeader';
import { useAppTheme } from '../../src/theme/ThemeContext';

const FORUM_CATEGORIES = [
  { id: 'general', label: 'Discussions générales', icon: 'chatbox-ellipses-outline' as const },
  { id: 'aide_technique', label: 'Aide technique', icon: 'build-outline' as const },
  { id: 'winlator_emulation', label: 'Winlator & Émulation', icon: 'hardware-chip-outline' as const },
  { id: 'demande_jeu', label: 'Demandes de jeux', icon: 'add-circle-outline' as const },
  { id: 'contact_admin', label: 'Contacter l’administration', icon: 'shield-checkmark-outline' as const },
];

export default function ForumScreen() {
  const { colors } = useAppTheme();

  return (
    <View style={[styles.root, { backgroundColor: colors.background }]}>
      <ScreenHeader title="Forum" subtitle="Communauté & Entraide" />

      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View
          style={[
            styles.card,
            { backgroundColor: colors.surfaceElevated, borderColor: colors.primary },
          ]}
        >
          <Text style={[styles.heading, { color: colors.textPrimary }]}>
            Espace Communautaire H.A Gaming Pro
          </Text>
          <Text style={[styles.body, { color: colors.textSecondary }]}>
            Publiez des discussions, répondez aux joueurs, partagez vos réglages Winlator/Dolphin
            et signalez les bugs directement à la modération.
          </Text>
        </View>

        {FORUM_CATEGORIES.map((cat) => (
          <View
            key={cat.id}
            style={[
              styles.categoryRow,
              { backgroundColor: colors.surface, borderColor: colors.cardBorder },
            ]}
          >
            <View style={[styles.iconWrap, { backgroundColor: colors.badgeBg }]}>
              <Ionicons name={cat.icon} size={20} color={colors.primaryAccent} />
            </View>
            <View style={{ flex: 1 }}>
              <Text style={[styles.catTitle, { color: colors.textPrimary }]}>{cat.label}</Text>
              <Text style={[styles.catSub, { color: colors.textSecondary }]}>
                Synchronisé avec forum_topics & forum_replies
              </Text>
            </View>
            <Ionicons name="chevron-forward" size={18} color={colors.textSecondary} />
          </View>
        ))}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1 },
  content: { padding: 16, gap: 12, paddingBottom: 32 },
  card: { borderRadius: 16, borderWidth: 1, padding: 16, gap: 6 },
  heading: { fontSize: 16, fontWeight: '800' },
  body: { fontSize: 13.5, lineHeight: 20 },
  categoryRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    borderRadius: 14,
    borderWidth: 1,
    padding: 14,
  },
  iconWrap: {
    width: 40,
    height: 40,
    borderRadius: 10,
    alignItems: 'center',
    justifyContent: 'center',
  },
  catTitle: { fontSize: 14.5, fontWeight: '700' },
  catSub: { fontSize: 12, marginTop: 2 },
});
